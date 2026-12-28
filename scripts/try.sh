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
start() { emulator -avd zyx -no-window -no-snapshot -no-boot-anim -gpu "$1" -memory 3072 > /tmp/emulator.txt 2>&1 & }
start swangle_indirect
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
  raise "$1"
  # a screen that never stands still gives no answer, and the old one must not be read again: the song rests for a moment
  adb shell rm -f /sdcard/ui.xml; adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  if ! adb shell ls /sdcard/ui.xml 2> /dev/null | grep -q "^/sdcard/ui.xml"; then
    adb shell cmd media_session dispatch pause > /dev/null 2>&1; sleep 1; adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb shell cmd media_session dispatch play > /dev/null 2>&1
  fi
  adb exec-out cat /sdcard/ui.xml > /tmp/ui.xml
  P=$(python3 - "$1" "${2:-first}" <<'P'
import re,sys
t=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
hits=[m for m in re.finditer(r'<node [^>]*?(?:text|content-desc)="([^"]*)"[^>]*>',t)]
out=[]
for n in re.findall(r'<node [^>]*>',t):
    if any(v==sys.argv[1] for v in re.findall(r'(?:text|content-desc)="([^"]*)"',n)):
        x1,y1,x2,y2=map(int,re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n).groups()); out.append(((x1+x2)//2,(y1+y2)//2))
if sys.argv[2]=='middle': out=[o for o in out if 500<o[1]<1600] or out
if out: print(*out[-1 if sys.argv[2]=='last' else 0])
P
)
  if [ -n "$P" ]; then adb shell input tap $P; else echo "NOT FOUND: $1"; MISSED=$((MISSED + 1)); fi; sleep 4
}
swipe() { adb shell input swipe $((W / 2)) $((H * $1 / 100)) $((W / 2)) $((H * $2 / 100)) 400; sleep 3; }
back() { adb shell input keyevent 4; sleep 3; }
link() { adb shell am start -n $PKG/.MainActivity -a android.intent.action.VIEW -d "$1" > /dev/null; sleep ${2:-12}; }
# the emulator program itself falls over now and then: it is started again and the walk goes on
RAISED=0; MISSED=0
raise() {
  "$ANDROID_HOME/platform-tools/adb" get-state 2> /dev/null | grep -q device && return
  RAISED=$((RAISED + 1)); [ $RAISED -gt 3 ] && return
  echo "== the emulator fell over at: $1; started again"; tail -5 /tmp/emulator.txt
  pkill -f qemu-system; sleep 3; rm -f "$ANDROID_AVD_HOME"/zyx.avd/*.lock; start swangle_indirect
  timeout 240 "$ANDROID_HOME/platform-tools/adb" wait-for-device shell 'while [ "$(getprop sys.boot_completed)" != 1 ]; do sleep 2; done'; sleep 10
}
# the app went away: say why, and start it again
alive() { raise "$1"; adb shell pidof $PKG | grep -qE "^[0-9]+" && adb shell dumpsys activity activities | grep -m1 "ResumedActivity" | grep -q "$PKG" || { echo "== not in front after: $1"; adb logcat -d -b crash | tail -25; adb shell am start -n $PKG/.MainActivity > /dev/null; sleep 6; }; }
link "zyx-android://try-library" 8
# the screens worked on now; the walk through the whole app takes twenty minutes and runs only for a message with "full walk"
if ! git log -1 --format=%B | grep -q "full walk"; then
# the drawn styles move all the time, and this machine draws every frame on its processor: they stand still for the walk
quiet() { for K in animator_duration_scale transition_animation_scale window_animation_scale; do adb shell settings put global $K $1; done; }
quiet 0; adb shell am force-stop $PKG; adb shell am start -n $PKG/.MainActivity > /dev/null; sleep 8
on Library; on "From the account" last; on Play; sleep 5; back
on Home; on Account; on Theme; on Paper; sleep 2; shot theme_paper; on "Use Paper"; sleep 3; on Home; sleep 2; shot p_home; swipe 80 25; shot p_home2; swipe 80 25; shot p_home3; swipe 25 80; swipe 25 80; swipe 25 80
on Library; shot p_lib; on "From the account" last; sleep 2; shot p_list; swipe 80 30; shot p_list2; swipe 25 80; back; on Search last; shot p_search; on Live; shot p_live; on Home; on Feed; sleep 6; shot p_feed; on Song
on "Open the player"; sleep 6; shot p_play; on "Open the lyrics"; sleep 6; shot p_words; on "Back to the cover" last; on Queue; sleep 2; shot p_queue; back; on "More about this song" last; shot p_menu; back; back; alive paper
on Home; on Account; on Settings; shot p_set; on Theme; on Forest; on "Use these changes"; sleep 3; on Home; sleep 2; swipe 25 80; swipe 25 80; shot f_home; on Library; shot f_lib; on Live; shot f_live; on "Open the player"; sleep 6; shot f_play; back; alive forest
on Home; on Account; on Theme; on Code; sleep 2; shot theme_code; on "Use Code"; sleep 3; on Home; sleep 2; swipe 80 25; shot c_home2; swipe 25 80; swipe 25 80; swipe 25 80; shot c_home
on Library; shot c_lib; on "From the account" last; sleep 2; shot c_list; swipe 80 30; shot c_list2; swipe 25 80; back; on Search last; shot c_search; on Live; shot c_live; on Home; on Feed; sleep 6; shot c_feed; on Song
on "Open the player"; sleep 7; shot c_play; sleep 12; shot c_play2; on "Show or hide the terminal"; sleep 1; shot c_term; on QUEUE; shot c_queue; on AUDIO; shot c_audio; back; alive code
on Home; on Account; on Settings; shot c_set; back; adb logcat -d -s zyx:I | grep "code player\|frames" | tail -5
git log -1 --format=%B | grep -q "look only" && { echo "== log"; adb logcat -d -s zyx:I AndroidRuntime:E | tail -120; echo "== not found: $MISSED"; exit 1; }
else
on Library; shot library; on "Library view"; shot view; on Rows; shot view_rows; on Big; back; alive view
on "New playlist" last; shot add_list; on "New playlist" last; shot input; back; back; alive input
link "zyx://yt/playlist/PLFgquLnL59alCl_2TQvOiD5Vgm1hCaGSI" 16; on More; shot playlist_menu; on "Add to Your Library"; on Play; sleep 6; back; alive playlist
on "Open the player"; sleep 8; shot player; on "More about this song"; shot menu; on "Add to playlist"; shot add_to; back; alive menu
# the lyric tools, on the first song of the made-up library
back; on Library; on "From the account" last; on Play; sleep 5; on "Open the player"; sleep 6; on "More about this song" last; shot menu_lyr; on "Edit lyrics"; sleep 5; shot lyr_edit; at 50 66; sleep 1; shot lyr_pick; on Split; shot lyr_split; on "Edit text"; shot lyr_type; back; back; on "All lines"; shot lyr_all; on Done; on "Tap along"; shot lyr_rec; on Start; sleep 3; shot lyr_rec2; on Cancel; on Save; sleep 2
on "More about this song" last; shot menu_off; on "Lyrics timing"; sleep 9; shot lyr_time; on "Word by word"; on Later; on Later; sleep 2; shot lyr_time2; on Save; sleep 2; on "More about this song" last; shot menu_off2; back; on Lyrics; sleep 12; shot lyr_word; on "Back to the cover"; alive lyrics
on "Audio mode"; shot deck; on Reverb; shot deck_reverb; on Reverb; on "Concert hall"; shot deck_hall; on "Concert hall"; on Underwater; shot deck_sea; on Underwater; on Equalizer; shot deck_eq; on Advanced; shot deck_eq2; on Equalizer; on Epic; shot deck_epic; on "Grand hall"; shot deck_grand; on Epic; on 8D; shot deck_8d; on 8D; on Sleep; shot deck_sleep; on Crossfade; at 50 62; adb shell input swipe $((W * 70 / 100)) $((H * 64 / 100)) $((W * 25 / 100)) $((H * 64 / 100)) 500; sleep 2; shot deck_fade; back; alive deck
shot player2; on Lyrics; shot player_words; on "Back to the cover"; on Queue; shot queue; back; back
back; back; alive player
on Library; on "Liked Songs"; on More; shot list_menu; back; back; on "From the account" last; on More; shot list_menu2; on Rename; shot rename; back; on More; on "Delete playlist"; shot delete; back; back; alive list
on Home; on Account; on "2-day streak"; shot streak; back; on Country; sleep 2; shot countries; back; on "Support ZYX"; shot support; back; back; alive panel
on Feed; sleep 8; shot feed; on Comments middle; sleep 5; shot talk; back; alive talk; on Song
adb shell cmd uimode night yes; sleep 5; on Home; shot home_dark; on Library; on "Library view"; shot view_dark; back; on Settings; shot settings; back; alive dark
fi
# the end of a song with crossfade on
adb shell cmd media_session dispatch play > /dev/null 2>&1; adb logcat -d -s zyx:I | grep -i "crossfade\|sound" | tail -20
echo "== files"; adb shell run-as $PKG ls -la files/downloads 2>&1 | head
echo "== log"; adb logcat -d -s zyx:I AndroidRuntime:E
echo "== playback"; adb shell dumpsys media_session | grep -A12 "package=$PKG" | head -16
# a build that crashed does not go on the public page (the job "publish" waits for this one)
if adb logcat -d -s AndroidRuntime:E | grep -A3 "FATAL EXCEPTION" | grep -q "$PKG"; then echo "== it crashed"; exit 1; fi
# the emulator itself can die half way: then nothing was proven, and nothing is published
if adb shell pidof $PKG | grep -qE "^[0-9]+"; then echo "== still running"; else echo "== the app or the emulator is gone"; exit 1; fi
# most of the walk was not seen: nothing was proven
echo "== not found: $MISSED, emulator started again: $RAISED"; [ $MISSED -gt 6 ] && exit 1
exit 0
