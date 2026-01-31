import {
    withInfoPlist,
    withAndroidManifest,
    ConfigPlugin,
    createRunOncePlugin,
} from '@expo/config-plugins';

const pkg = require('../../package.json');

const withMicrophonePermission: ConfigPlugin<{
    microphonePermission?: string;
} | void> = (config, { microphonePermission } = {}) => {
    config = withInfoPlist(config, (config) => {
        if (!config.modResults.NSMicrophoneUsageDescription) {
            config.modResults.NSMicrophoneUsageDescription =
                microphonePermission ||
                'Allow $(PRODUCT_NAME) to access your microphone for audio visualization.';
        }
        return config;
    });

    config = withAndroidManifest(config, (config) => {
        const androidManifest = config.modResults;
        if (!androidManifest.manifest['uses-permission']) {
            androidManifest.manifest['uses-permission'] = [];
        }
        // Add the permission if it hasn't been added already
        if (
            !androidManifest.manifest['uses-permission'].some(
                (item) => item.$['android:name'] === 'android.permission.RECORD_AUDIO'
            )
        ) {
            androidManifest.manifest['uses-permission'].push({
                $: {
                    'android:name': 'android.permission.RECORD_AUDIO',
                },
            });
        }
        return config;
    });

    return config;
};

export default createRunOncePlugin(withMicrophonePermission, pkg.name, pkg.version);
