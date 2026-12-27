#!/bin/bash
# Used by the workflow: installs the app on an emulator, opens it, plays the first song of Search and prints its log.
set -u
PKG=com.henrywizzrd.zyx.android
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$PATH"
export ANDROID_AVD_HOME="$HOME/.android/avd"; mkdir -p "$ANDROID_AVD_HOME"
IMG="system-images;android-34;google_apis;x86_64"
echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm.rules > /dev/null
sudo udevadm control --reload-rules && sudo udevadm trigger --name-match=kvm
yes | sdkmanager --install "$IMG" emulator platform-tools > /dev/null 2>&1
echo no | avdmanager create avd -n zyx -k "$IMG" -d pixel_5 > /dev/null; ls "$ANDROID_AVD_HOME"
emulator -avd zyx -no-window -no-snapshot -no-boot-anim -gpu swiftshader_indirect -memory 3072 > /tmp/emulator.txt 2>&1 &
timeout 300 adb wait-for-device shell 'while [ "$(getprop sys.boot_completed)" != 1 ]; do sleep 2; done' || { tail -20 /tmp/emulator.txt; exit 1; }
sleep 15
adb install -r app/build/outputs/apk/release/app-x86_64-release.apk || exit 1
command -v ffmpeg > /dev/null || { sudo apt-get update -qq; sudo apt-get install -y -qq ffmpeg; } > /dev/null 2>&1
# picture and sound in one file, like the ones the app plays
mkdir -p /tmp/serve; ffmpeg -v error -y -f lavfi -i "sine=330:duration=263" -f lavfi -i "sine=440:duration=263" -f lavfi -i "testsrc=size=640x360:rate=25:duration=263" -filter_complex "[0][1]amerge=inputs=2,tremolo=f=2:d=0.8,volume=0.3[a]" -map "[a]" -map 2:v -c:v libx264 -preset ultrafast -pix_fmt yuv420p -ac 2 -c:a aac -b:a 128k -movflags +faststart /tmp/serve/sound.m4a
(cd /tmp/serve && python3 -m http.server 8123 > /dev/null 2>&1 &)
adb logcat -c
shot() { adb exec-out screencap -p > "/tmp/$1.png"; convert "/tmp/$1.png" -resize 360x -quality 60 "/tmp/$1.jpg" && echo "PICTURE $1 $(base64 -w0 "/tmp/$1.jpg")"; }
command -v convert > /dev/null || { sudo apt-get install -y -qq imagemagick > /dev/null 2>&1; }
adb shell am start -n $PKG/.MainActivity
sleep 25; shot home
SIZE=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+'); W=${SIZE%x*}; H=${SIZE#*x}
at() { adb shell input tap $((W * $1 / 100)) $((H * $2 / 100)); }
at 65 8; sleep 8; shot feed
adb shell input swipe $((W / 2)) $((H * 70 / 100)) $((W / 2)) $((H * 25 / 100)) 300; sleep 3; shot feed2
adb shell input swipe $((W / 2)) $((H * 25 / 100)) $((W / 2)) $((H * 90 / 100)) 200; sleep 2
at 87 94; sleep 8; shot search
at 50 32; sleep 12
at 35 86; sleep 5; shot player
at 33 93; sleep 12; shot lyrics
at 33 93; sleep 2; at 50 93; sleep 4; at 83 51; sleep 2; at 83 61; sleep 6; shot sound
at 50 10; sleep 3; at 67 93; sleep 5; shot queue
adb shell input swipe $((W / 2)) $((H * 75 / 100)) $((W / 2)) $((H * 30 / 100)) 200; sleep 3; shot queue2
adb shell input keyevent 4; sleep 2; at 82 63; sleep 2; at 93 63; sleep 3; shot menu
adb shell input keyevent 4; sleep 2; adb shell input keyevent 4; sleep 2; at 41 94; sleep 3; shot library
at 63 94; sleep 3; at 70 21; sleep 2; shot settings
at 35 86; sleep 5; shot minimal
at 17 93; sleep 1; shot minimal_move; sleep 12; shot minimal_lyrics
at 69 79; sleep 14; shot next_lyrics
at 50 55; sleep 3; shot timed; sleep 9; shot timed2
adb shell input swipe $((W / 2)) $((H * 55 / 100)) $((W / 2)) $((H * 35 / 100)) 300; sleep 4; shot next_lyrics2
adb shell cmd uimode night yes; sleep 6; shot dark_player
adb shell input keyevent 4; sleep 3; at 17 94; sleep 3; shot dark_home; at 65 8; sleep 5; shot dark_feed
# downloads, playlists, offline, and the queue after the app was ended
adb shell cmd uimode night no; sleep 4
at 87 94; sleep 4; at 90 27; sleep 3; shot song_menu; at 50 85; sleep 12; shot downloaded
at 41 94; sleep 3; at 90 13; sleep 4; shot new_playlist; at 72 59; sleep 4; shot empty_playlist
at 6 9; sleep 3; at 87 94; sleep 3; at 90 27; sleep 3; at 50 79; sleep 3; shot add_to; at 50 91; sleep 3
at 90 35; sleep 3; at 50 79; sleep 3; at 50 91; sleep 3
at 41 94; sleep 3; shot library2; adb shell input draganddrop $((W / 4)) $((H * 30 / 100)) $((W * 3 / 4)) $((H * 31 / 100)) 1500; sleep 3; shot moved; at 25 55; sleep 4; shot playlist
adb shell input draganddrop $((W / 2)) $((H * 66 / 100)) $((W / 2)) $((H * 76 / 100)) 1500; sleep 3; shot songs_moved
adb shell cmd connectivity airplane-mode enable; sleep 5; shot offline; at 25 51; sleep 6; shot offline_playing
adb shell cmd connectivity airplane-mode disable; sleep 5
adb shell input keyevent 3; sleep 3; adb shell am kill $PKG; adb shell am force-stop $PKG; sleep 2
adb shell am start -n $PKG/.MainActivity; sleep 12; shot again
echo "== files"; adb shell run-as $PKG ls -la files/downloads 2>&1 | head
echo "== log"; adb logcat -d -s zyx:I AndroidRuntime:E
echo "== playback"; adb shell dumpsys media_session | grep -A12 "package=$PKG" | head -16
adb shell pidof $PKG && echo "== still running"
