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
# account, sign-in and the pages of batches 3 and 4
swipe() { adb shell input swipe $((W / 2)) $((H * $1 / 100)) $((W / 2)) $((H * $2 / 100)) 400; sleep 3; }
back() { adb shell input keyevent 4; sleep 3; }
swipe 75 30; shot home2; swipe 75 30; shot home3; swipe 75 30; shot home4; swipe 30 85; swipe 30 85; swipe 30 85
at 91 7; sleep 4; shot account; at 55 32; sleep 4; shot signin
at 40 50; sleep 2; adb shell input text nobody_here_zz; at 40 57; sleep 2; adb shell input text wrongpass1; adb shell input keyevent 66; sleep 8; shot signin_wrong; back; back
at 91 7; sleep 3; at 75 57; sleep 4; shot import
adb shell am start -a android.intent.action.VIEW -d "zyx://yt/album/MPREb_4pL8gzRtw1p" $PKG; sleep 14; shot album; back
adb shell am start -a android.intent.action.VIEW -d "zyx-android://auth-callback?error=access_denied" $PKG; sleep 4; shot google_back; back
at 87 94; sleep 5; shot search_hot; at 62 27; sleep 1; at 85 27; sleep 8; shot genres; at 25 38; sleep 10; shot genre; at 25 50; sleep 12; shot from_genre; back; back
at 50 17; sleep 2; adb shell input text "adele%shello"; adb shell input keyevent 66; sleep 14; shot results; swipe 75 30; shot results2; swipe 30 85
at 66 27; sleep 10; shot artists; at 40 36; sleep 12; shot artist; swipe 75 30; swipe 75 30; shot artist2; back
adb shell am start -a android.intent.action.VIEW -d "zyx://yt/playlist/PLFgquLnL59alCl_2TQvOiD5Vgm1hCaGSI" $PKG; sleep 14; shot playlist_yt
at 50 60; sleep 4; back; at 50 87; sleep 5; shot player; back; at 41 94; sleep 3; shot library; at 17 94; sleep 4; shot home_after
adb shell cmd uimode night yes; sleep 5; shot dark_home; at 91 7; sleep 4; shot dark_account; back
echo "== files"; adb shell run-as $PKG ls -la files/downloads 2>&1 | head
echo "== log"; adb logcat -d -s zyx:I AndroidRuntime:E
echo "== playback"; adb shell dumpsys media_session | grep -A12 "package=$PKG" | head -16
adb shell pidof $PKG && echo "== still running"
