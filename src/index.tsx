import { NitroModules, getHostComponent } from 'react-native-nitro-modules';
import type { AudioVisualizer, AudioVisualizerViewProps } from './AudioVisualizer.nitro';

export const AudioVisualizerModule = NitroModules.createHybridObject<AudioVisualizer>('AudioVisualizer');

export const NativeAudioVisualizerView = getHostComponent<AudioVisualizerViewProps, {}>(
    'AudioVisualizerView',
    () => ({
        uiViewClassName: 'AudioVisualizerView',
        bubblingEventTypes: {},
        directEventTypes: {},
        validAttributes: {
            type: true as any,
            color: true as any,
            isRecording: true as any,
        },
    })
);

export * from './AudioVisualizer.nitro';