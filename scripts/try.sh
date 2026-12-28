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
# nothing may hang the run: a call that gets no answer in a minute is given up
adb() { timeout 60 "$ANDROID_HOME/platform-tools/adb" "$@" || echo "GAVE UP: adb $1 ${2:-} ${3:-}"; }
shot() { adb exec-out screencap -p > "/tmp/$1.png"; convert "/tmp/$1.png" -resize 360x -quality 60 "/tmp/$1.jpg" && echo "PICTURE $1 $(base64 -w0 "/tmp/$1.jpg")"; }
command -v convert > /dev/null || { sudo apt-get install -y -qq imagemagick > /dev/null 2>&1; }
adb shell am start -n $PKG/.MainActivity
sleep 25; shot home
SIZE=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+'); W=${SIZE%x*}; H=${SIZE#*x}
at() { adb shell input tap $((W * $1 / 100)) $((H * $2 / 100)); }
# account, sign-in and the pages of batches 3 and 4. on "words": taps the first thing that says it (field 2: the last)
on() {
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb exec-out cat /sdcard/ui.xml > /tmp/ui.xml
  P=$(python3 - "$1" "${2:-first}" <<'P'
import re,sys
t=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
hits=[m for m in re.finditer(r'<node [^>]*?(?:text|content-desc)="([^"]*)"[^>]*>',t)]
out=[]
for n in re.findall(r'<node [^>]*>',t):
    if any(v==sys.argv[1] for v in re.findall(r'(?:text|content-desc)="([^"]*)"',n)):
        x1,y1,x2,y2=map(int,re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n).groups()); out.append(((x1+x2)//2,(y1+y2)//2))
if out: print(*out[0 if sys.argv[2]=='first' else -1])
P
)
  if [ -n "$P" ]; then adb shell input tap $P; else echo "NOT FOUND: $1"; fi; sleep 4
}
swipe() { adb shell input swipe $((W / 2)) $((H * $1 / 100)) $((W / 2)) $((H * $2 / 100)) 400; sleep 3; }
back() { adb shell input keyevent 4; sleep 3; }
link() { adb shell am start -a android.intent.action.VIEW -d "$1" $PKG > /dev/null; sleep ${2:-12}; }
swipe 80 30; shot dock_small; swipe 30 85; on Feed; sleep 8; shot feed; swipe 80 30; shot feed2; swipe 80 30; shot feed3; on Comments; sleep 3; shot talk; back; swipe 30 85; swipe 30 85; swipe 30 85; on Song
on Account; shot account; on "Sign in"; on "Username or email"; adb shell input text nobody_here_zz; on Password; adb shell input text wrongpass1; adb shell input keyevent 66; sleep 8; shot signin_wrong
back; swipe 30 80; on "Create a ZYX account"; shot create; back; back; shot after_signin
on Account; on "0-day streak"; shot streak; back; on Country; sleep 2; shot countries; back; back
on Search; on "What do you want to listen to?"; adb shell input text "coldplay"; adb shell input keyevent 66; sleep 14; shot results; swipe 75 30; shot results2; swipe 30 85; swipe 30 85
on Artists; sleep 8; shot artists; at 40 36; sleep 1; sleep 10; shot artist; on Follow; swipe 75 30; swipe 75 30; shot artist2; back
link "zyx://yt/playlist/PLFgquLnL59alCl_2TQvOiD5Vgm1hCaGSI"; on More; shot playlist_menu; on "Add to Your Library"; shot playlist_yt; on Play; sleep 4; back
swipe 30 85; on Home; adb shell am start -n $PKG/.MainActivity -a android.intent.action.VIEW -d "zyx-android://try-library" > /dev/null; sleep 6; on Library; shot library; on "From the account" last; shot restored; back; on Home; sleep 6; shot home_after; swipe 75 30; shot home2; swipe 75 30; shot home3
swipe 30 85; on Search; on Clear; on "For you"; sleep 14; shot for_you; swipe 30 85; on Account; shot account2; back
on "More about this song"; shot menu; on "Add to playlist"; shot add_to; on "New playlist"; shot input; back
adb shell cmd uimode night yes; sleep 5; on Home; sleep 5; shot home_dark; swipe 75 30; shot home_dark2; swipe 75 30; shot home_dark3; swipe 30 85; swipe 30 85; swipe 30 85
on Library; shot library_dark; on "Library view"; shot view_dark; on Rows; shot view_rows; on Big; back; on "New playlist" last; shot add_list; back; on "Liked Songs"; on More; shot list_menu; back; back; on Artists; shot library_artists; on Live; shot live; on Home; on Account; on Settings; shot settings; swipe 75 30; shot settings2; back; on Account; shot account_dark; on "Edit Home"; shot home_edit; back; on Feed; sleep 5; shot feed_dark; on Song
on "Open the player"; sleep 8; shot player; on Lyrics; shot player_words; on "Back to the cover"; on Next; sleep 6; shot player_next; on Queue; shot queue; back; back
echo "== files"; adb shell run-as $PKG ls -la files/downloads 2>&1 | head
echo "== log"; adb logcat -d -s zyx:I AndroidRuntime:E
echo "== playback"; adb shell dumpsys media_session | grep -A12 "package=$PKG" | head -16
# a build that crashed does not go on the public page (the job "publish" waits for this one)
if adb logcat -d -s AndroidRuntime:E | grep -A3 "FATAL EXCEPTION" | grep -q "$PKG"; then echo "== it crashed"; exit 1; fi
# the emulator itself can die half way: then nothing was proven, and nothing is published
if adb shell pidof $PKG | grep -qE "^[0-9]+"; then echo "== still running"; else echo "== the app or the emulator is gone"; exit 1; fi
