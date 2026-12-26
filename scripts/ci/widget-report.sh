#!/bin/bash
# CI (macOS): is the widget part of the finished iPhone app complete? Prints what iOS looks at before it offers the widgets.
# Usage: widget-report.sh path/to/App.app      It only reports, it never stops the build.
APP="$1"; EXT="$APP/PlugIns/ExpoWidgetsTarget.appex"; BIN="$EXT/ExpoWidgetsTarget"; BAD=""
[ -d "$EXT" ] || { echo "::warning title=Widgets::no widget part in this app"; exit 0; }
key() { /usr/libexec/PlistBuddy -c "Print :$1" "$2/Info.plist" 2>/dev/null; }
for K in CFBundleIdentifier CFBundleVersion CFBundleShortVersionString MinimumOSVersion CFBundlePackageType CFBundleExecutable; do
  echo "$K: app $(key $K "$APP") | widgets $(key $K "$EXT")"
done
echo "extension point: $(key NSExtension:NSExtensionPointIdentifier "$EXT")"
case "$(key CFBundleIdentifier "$EXT")" in "$(key CFBundleIdentifier "$APP")".*) ;; *) BAD="$BAD id;";; esac
[ "$(key CFBundlePackageType "$EXT")" = "XPC!" ] || BAD="$BAD package type;"
echo "--- files"; ls -la "$EXT"
echo "--- where it looks for frameworks"; RP=$(otool -l "$BIN" | grep -A2 LC_RPATH | awk '/path /{print $2}'); echo "$RP"
echo "$RP" | grep -q '@executable_path/../../Frameworks' || BAD="$BAD no path to the app's frameworks;"
echo "--- frameworks it needs"
for L in $(otool -L "$BIN" | awk '/@rpath/{print $1}' | sort -u); do
  if [ -e "$APP/Frameworks/${L#@rpath/}" ] || [ -e "$EXT/Frameworks/${L#@rpath/}" ]; then echo "found   $L"; else echo "MISSING $L"; BAD="$BAD missing ${L##*/};"; fi
done
echo "--- style picker (App Intents)"
if [ -d "$EXT/Metadata.appintents" ]; then grep -o 'Zyx[A-Za-z]*ConfigurationAppIntent' "$EXT/Metadata.appintents/extract.actionsdata" | sort | uniq -c; else BAD="$BAD no App Intents metadata;"; fi
codesign --verify --deep --strict "$APP" 2>&1 && echo "signature OK"
if [ -n "$BAD" ]; then echo "::warning title=Widgets::$BAD"; else echo "::notice title=Widgets::the widget part is complete"; fi
exit 0
