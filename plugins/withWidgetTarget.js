// The home-screen widgets let the user pick a style (an iOS 17 feature), so their own target needs iOS 17. The app itself
// stays at its lower version: an older iPhone runs ZYX and simply offers no widgets.
// Listed BEFORE expo-widgets in app.json: config plugins of the same kind run last to first.
const { withXcodeProject } = require('expo/config-plugins');

module.exports = (config) =>
  withXcodeProject(config, (c) => {
    let n = 0;
    for (const conf of Object.values(c.modResults.pbxXCBuildConfigurationSection())) {
      const s = conf && conf.buildSettings;
      if (s && String(s.PRODUCT_BUNDLE_IDENTIFIER || '').includes('.ExpoWidgetsTarget')) {
        s.IPHONEOS_DEPLOYMENT_TARGET = '17.0';
        n++;
      }
    }
    if (!n) throw new Error('withWidgetTarget: the widget target was not found');
    return c;
  });
