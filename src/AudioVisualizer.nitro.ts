import type { HybridObject, HybridView, HybridViewProps } from 'react-native-nitro-modules';

export type VisType = 'wave' | 'strings' | 'bars';

/**
 * The AudioVisualizer Hybrid Object.
 * Handles microphone capture and audio data processing.
 */
export interface AudioVisualizer extends HybridObject<{ ios: 'swift'; android: 'kotlin' }> {
    start(): void;
    stop(): void;
    getLoudness(): number;
    getFrequencies(): number[];
}

/**
 * Props for the AudioVisualizerView.
 */
export interface AudioVisualizerViewProps extends HybridViewProps {
    /**
     * The type of visualization to display.
     */
    type: VisType;

    /**
     * The color of the visualization.
     */
    color: string;

    /**
     * Whether the visualizer is currently active.
     */
    isRecording: boolean;
}

/**
 * The AudioVisualizer native view.
 */
export type AudioVisualizerView = HybridView<AudioVisualizerViewProps, {}, { ios: 'swift'; android: 'kotlin' }>;
