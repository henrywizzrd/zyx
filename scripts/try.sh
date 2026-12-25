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
adb logcat -c
shot() { adb exec-out screencap -p > "/tmp/$1.png"; convert "/tmp/$1.png" -resize 360x -quality 60 "/tmp/$1.jpg" && echo "PICTURE $1 $(base64 -w0 "/tmp/$1.jpg")"; }
command -v convert > /dev/null || { sudo apt-get install -y -qq imagemagick > /dev/null 2>&1; }
adb shell am start -n $PKG/.MainActivity
sleep 25; shot search
SIZE=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+'); W=${SIZE%x*}; H=${SIZE#*x}
adb shell input tap $((W / 2)) $((H * 32 / 100))
sleep 30; shot playing
adb shell input tap $((W * 35 / 100)) $((H * 86 / 100))
sleep 6; shot player
sleep 8; shot later
adb shell dumpsys media_session | grep -A6 "$PKG" | grep -E "state=PlaybackState|description=" | head -3
adb shell input swipe $((W / 2)) $((H * 30 / 100)) $((W / 2)) $((H * 90 / 100)) 250
sleep 3; shot closed
# and a search, typed
adb shell input tap $((W / 2)) $((H * 16 / 100)); sleep 2; adb shell input text "lofi%schill"; sleep 1; adb shell input keyevent 66
sleep 12; shot found
echo "== log"; adb logcat -d -s zyx:I AndroidRuntime:E
echo "== playback"; adb shell dumpsys media_session | grep -A12 "package=$PKG" | head -16
adb shell pidof $PKG && echo "== still running"
