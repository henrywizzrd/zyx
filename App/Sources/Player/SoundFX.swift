import AVFoundation
import MediaToolbox

/// Speed stops of the Audio mode popup. Slower and faster change the pitch too, like the slowed / sped up versions
/// of songs (same rates as the Lab's fxEngine).
enum PlaybackSpeed: String, CaseIterable {
    case slowed, normal, spedUp, nightcore

    var rate: Float {
        switch self {
        case .slowed: return 0.85
        case .normal: return 1
        case .spedUp: return 1.15
        case .nightcore: return 1.25
        }
    }

    var label: String {
        switch self {
        case .slowed: return "Slowed"
        case .normal: return "Original"
        case .spedUp: return "Sped up"
        case .nightcore: return "Nightcore"
        }
    }
}

/// The sleep timer: off, stop at a time, or stop when the song playing ends.
enum SleepTimer: Equatable {
    case off
    case at(Date, minutes: Int)
    case endOfTrack
}

/// 8D: the sound goes round the head, one turn in about 9 seconds (the Lab's 8D chain, without its small room echo):
///  - left ↔ right: a stereo panner moved by a sine wave
///  - behind the head: the sound goes over to a duller, quieter copy (high notes filtered off), a quarter turn later
/// It works on the samples AVPlayer is about to play, through an audio tap on the item.
enum SpinTap {
    /// One tap's numbers. `on` is written from the main thread and read on the audio thread; everything else belongs
    /// to the audio thread.
    final class State: @unchecked Sendable {
        var on = true
        var depth: Float = 0          // 0 = untouched sound, 1 = full effect; glides so nothing clicks
        var phase: Double = 0
        var sampleRate: Double = 44_100
        var float = true
        var interleaved = false
        var lowL: Float = 0
        var lowR: Float = 0

        func render(_ buffers: UnsafeMutableAudioBufferListPointer, frames: Int) {
            guard float, frames > 0 else { return }
            let goal: Float = on ? 1 : 0
            if depth == 0, goal == 0 { return }
            let left: UnsafeMutablePointer<Float>
            let right: UnsafeMutablePointer<Float>
            let stride: Int
            if interleaved {
                guard buffers.count >= 1, buffers[0].mNumberChannels >= 2,
                      let data = buffers[0].mData?.assumingMemoryBound(to: Float.self) else { return }
                left = data
                right = data + 1
                stride = Int(buffers[0].mNumberChannels)
            } else {
                guard buffers.count >= 2,
                      let l = buffers[0].mData?.assumingMemoryBound(to: Float.self),
                      let r = buffers[1].mData?.assumingMemoryBound(to: Float.self) else { return }
                left = l
                right = r
                stride = 1
            }
            let turn = 2 * Double.pi
            let step = turn / 9 / sampleRate
            // in over 2.5 s (the Lab's spread), out over 0.5 s
            let up = Float(1 / (2.5 * sampleRate)), down = Float(1 / (0.5 * sampleRate))
            let low = Float(1 - exp(-turn * 3800 / sampleRate))   // one-pole low-pass at 3.8 kHz
            var d = depth, ph = phase, lpL = lowL, lpR = lowR
            for i in 0..<frames {
                if d < goal { d = min(goal, d + up) } else if d > goal { d = max(goal, d - down) }
                let l = left[i * stride], r = right[i * stride]
                let pan = Float(sin(ph)) * 0.9
                let c = Float(cos(ph))
                // Web Audio's StereoPanner for a stereo input
                let pl: Float, pr: Float
                if pan <= 0 {
                    let x = (pan + 1) * Float.pi / 2
                    pl = l + r * cos(x)
                    pr = r * sin(x)
                } else {
                    let x = pan * Float.pi / 2
                    pl = l * cos(x)
                    pr = r + l * sin(x)
                }
                lpL += low * (pl - lpL)
                lpR += low * (pr - lpR)
                let front = 0.42 + 0.4 * c, back = 0.32 - 0.3 * c
                let wl = pl * front + lpL * back, wr = pr * front + lpR * back
                left[i * stride] = l + (wl - l) * d
                right[i * stride] = r + (wr - r) * d
                ph += step
                if ph > turn { ph -= turn }
            }
            depth = d
            phase = ph
            lowL = lpL
            lowR = lpR
        }
    }

    /// An audio mix that runs `state` over the track's sound, or nil if the tap could not be made.
    static func mix(for track: AVAssetTrack, state: State) -> AVAudioMix? {
        var callbacks = MTAudioProcessingTapCallbacks(
            version: kMTAudioProcessingTapCallbacksVersion_0,
            clientInfo: Unmanaged.passRetained(state).toOpaque(),
            init: { _, clientInfo, storageOut in storageOut.pointee = clientInfo },
            finalize: { tap in
                Unmanaged<State>.fromOpaque(MTAudioProcessingTapGetStorage(tap)).release()
            },
            prepare: { tap, _, format in
                let state = Unmanaged<State>.fromOpaque(MTAudioProcessingTapGetStorage(tap)).takeUnretainedValue()
                let flags = format.pointee.mFormatFlags
                state.sampleRate = format.pointee.mSampleRate > 0 ? format.pointee.mSampleRate : 44_100
                state.float = flags & kAudioFormatFlagIsFloat != 0 && format.pointee.mBitsPerChannel == 32
                state.interleaved = flags & kAudioFormatFlagIsNonInterleaved == 0
            },
            unprepare: nil,
            process: { tap, frames, _, buffers, framesOut, flagsOut in
                guard MTAudioProcessingTapGetSourceAudio(tap, frames, buffers, flagsOut, nil, framesOut) == noErr else { return }
                let state = Unmanaged<State>.fromOpaque(MTAudioProcessingTapGetStorage(tap)).takeUnretainedValue()
                state.render(UnsafeMutableAudioBufferListPointer(buffers), frames: Int(framesOut.pointee))
            })
        guard let tap = make(MTAudioProcessingTapCreate, &callbacks) else {
            // the tap was not made, so nothing will ever release the state kept for it
            Unmanaged<State>.fromOpaque(callbacks.clientInfo!).release()
            return nil
        }
        let input = AVMutableAudioMixInputParameters(track: track)
        input.audioTapProcessor = tap
        let mix = AVMutableAudioMix()
        mix.inputParameters = [input]
        return mix
    }

    // MTAudioProcessingTapCreate hands the tap back as an unmanaged reference in older SDKs and as a plain optional in
    // newer ones. Whichever shape the SDK has, one of these two fits.
    private typealias Callbacks = UnsafePointer<MTAudioProcessingTapCallbacks>
    private typealias Flags = MTAudioProcessingTapCreationFlags

    private static func make(
        _ create: (CFAllocator?, Callbacks, Flags, UnsafeMutablePointer<Unmanaged<MTAudioProcessingTap>?>) -> OSStatus,
        _ callbacks: Callbacks
    ) -> MTAudioProcessingTap? {
        var tap: Unmanaged<MTAudioProcessingTap>?
        guard create(kCFAllocatorDefault, callbacks, kMTAudioProcessingTapCreationFlag_PostEffects, &tap) == noErr else { return nil }
        return tap?.takeRetainedValue()
    }

    private static func make(
        _ create: (CFAllocator?, Callbacks, Flags, UnsafeMutablePointer<MTAudioProcessingTap?>) -> OSStatus,
        _ callbacks: Callbacks
    ) -> MTAudioProcessingTap? {
        var tap: MTAudioProcessingTap?
        guard create(kCFAllocatorDefault, callbacks, kMTAudioProcessingTapCreationFlag_PostEffects, &tap) == noErr else { return nil }
        return tap
    }
}
