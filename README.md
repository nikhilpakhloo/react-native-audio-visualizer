# react-native-nitro-audio 🎙️✨

**react-native-nitro-audio** is a high-performance, real-time audio visualization library for React Native, built using the next-generation **Nitro Modules** architecture. It provides ultra-low latency audio processing and smooth native-rendered visualizations.

<p align="center">
  <img src="https://raw.githubusercontent.com/mrousavy/nitro/main/docs/static/img/nitro-logo.png" width="100" />
</p>

## 🚀 Why Nitro?

Unlike traditional React Native modules that use the asynchronous bridge, this library utilizes **Nitro Modules**. This means:
- **Synchronous Execution**: Audio data is processed and shared with JavaScript with zero bridge-latency.
- **Sub-millisecond Performance**: Built on JSI (JavaScript Interface) for maximum speed.
- **Native Rendering**: Visualizations are drawn directly using native Canvas (Android) and CoreGraphics (iOS) at 60+ FPS.

## ✨ Features

- 🎤 **Real-time Microphone Capture**: High-quality mono audio sampling.
- 🌊 **Multiple Visualization Types**:
  - `wave`: Dynamic, layered sine wave animations.
  - `bars`: 32-band frequency spectrum analyzer with peak-holding.
  - `strings`: Scrolling "voice-print" history visualization.
- 🎨 **Fully Customizable**: Control colors, types, and recording states via standard props.
- 🔋 **Optimized**: Heavy-lifting (FFT, RMS calculations) is handled on native threads.

## 📦 Installation

```sh
yarn add react-native-nitro-audio react-native-nitro-modules
# or
npm install react-native-nitro-audio react-native-nitro-modules
```

> **Note:** `react-native-nitro-modules` is a required peer dependency.

### iOS Setup
Don't forget to add microphone permissions to your `Info.plist`:
```xml
<key>NSMicrophoneUsageDescription</key>
<string>This app needs access to the microphone for audio visualization.</string>
```
Then run:
```sh
cd ios && pod install
```

### Android Setup
Ensure you have the microphone permission in `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
```

## 🛠️ Usage

```tsx
import React, { useState } from 'react';
import { StyleSheet, View, TouchableOpacity, Text } from 'react-native';
import { NativeAudioVisualizerView, AudioVisualizerModule } from 'react-native-nitro-audio';

export default function App() {
  const [isRecording, setIsRecording] = useState(false);

  const toggleRecording = () => {
    if (isRecording) {
      AudioVisualizerModule.stop();
    } else {
      AudioVisualizerModule.start();
    }
    setIsRecording(!isRecording);
  };

  return (
    <View style={styles.container}>
      <NativeAudioVisualizerView
        style={styles.visualizer}
        type="wave" // 'wave' | 'bars' | 'strings'
        color="#00FFCC"
        isRecording={isRecording}
      />
      
      <TouchableOpacity style={styles.button} onPress={toggleRecording}>
        <Text style={styles.buttonText}>{isRecording ? 'Stop' : 'Start'}</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#000' },
  visualizer: { flex: 1 },
  button: { /* ... your styles ... */ }
});
```

## 📖 API Reference

### `NativeAudioVisualizerView` Props

| Prop | Type | Description |
| :--- | :--- | :--- |
| `type` | `'wave' \| 'bars' \| 'strings'` | The architectural style of the visualization. |
| `color` | `string` | The hex or named color of the visualization (e.g. `#FF0000`). |
| `isRecording` | `boolean` | Controls whether the internal animation loop is active. |

### `AudioVisualizerModule` Methods

| Method | Returns | Description |
| :--- | :--- | :--- |
| `start()` | `void` | Starts the microphone capture thread. |
| `stop()` | `void` | Stops the microphone capture thread. |
| `getLoudness()` | `number` | Returns current RMS loudness (0.0 to 1.0). |
| `getFrequencies()` | `number[]` | Returns an array of frequency bins. |

## 🤝 Contributing

See the [contributing guide](CONTRIBUTING.md) to learn how to contribute to the repository and the development workflow.

## 📄 License

MIT

---

Made with [Nitro Modules](https://nitro.margelo.com/) 🚀
