import { useState } from 'react';
import { PermissionsAndroid, Platform, StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import { AudioVisualizerModule, NativeAudioVisualizerView, type VisType } from 'react-native-nitro-audio';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';

const COLORS = ['#075e54', '#0071E3', '#FF2D55', '#AF52DE', '#FF9500', '#34C759'];

function MainApp() {
  const [isRecording, setIsRecording] = useState(false);
  const [visStyle, setVisStyle] = useState<VisType>('wave');
  const [visColor, setVisColor] = useState(COLORS[0]);

  const toggleRecording = async () => {
    if (isRecording) {
      AudioVisualizerModule.stop();
      setIsRecording(false);
    } else {
      if (Platform.OS === 'android') {
        const granted = await PermissionsAndroid.request(PermissionsAndroid.PERMISSIONS.RECORD_AUDIO);
        if (granted !== PermissionsAndroid.RESULTS.GRANTED) return;
      }

      AudioVisualizerModule.start();
      setIsRecording(true);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>NATIVE VISUALIZER</Text>
      </View>

      <View style={styles.controls}>
        <Text style={styles.sectionTitle}>Visual Style</Text>
        <View style={styles.row}>
          {(['wave', 'strings', 'bars'] as VisType[]).map(style => (
            <TouchableOpacity
              key={style}
              style={[styles.chip, visStyle === style && { backgroundColor: visColor, borderColor: visColor }]}
              onPress={() => setVisStyle(style)}
            >
              <Text style={[styles.chipText, visStyle === style && styles.textWhite]}>
                {style.toUpperCase()}
              </Text>
            </TouchableOpacity>
          ))}
        </View>

        <Text style={styles.sectionTitle}>Theme Color</Text>
        <View style={styles.row}>
          {COLORS.map(c => (
            <TouchableOpacity
              key={c}
              style={[styles.colorCircle, { backgroundColor: c }, visColor === c && styles.colorActive]}
              onPress={() => setVisColor(c)}
            />
          ))}
        </View>
      </View>

      <View style={styles.main}>
        {/* NATIVE VIEW COMPONENT */}
        <NativeAudioVisualizerView
          style={styles.nativeVis}
          type={visStyle}
          color={visColor as string}
          isRecording={isRecording}
        />

        <TouchableOpacity
          style={[styles.recordBtn, { backgroundColor: visColor }, isRecording && styles.recordBtnActive]}
          onPress={toggleRecording}
        >
          <View style={styles.recordBtnInner}>
            <View style={isRecording ? styles.stopIcon : styles.playIcon} />
            <Text style={styles.recordBtnText}>
              {isRecording ? 'STOP' : 'START'}
            </Text>
          </View>
        </TouchableOpacity>

        <Text style={styles.info}>
          0% JS CPU Usage • Native Canvas Rendering
        </Text>
      </View>
    </SafeAreaView>
  );
}

export default function App() {
  return (
    <SafeAreaProvider>
      <MainApp />
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000',
  },
  header: {
    padding: 20,
    alignItems: 'center',
    borderBottomWidth: 1,
    borderBottomColor: '#1a1a1a',
  },
  headerTitle: {
    fontSize: 16,
    fontWeight: '900',
    color: '#fff',
    letterSpacing: 2,
  },
  controls: {
    padding: 20,
    backgroundColor: '#0a0a0a',
  },
  sectionTitle: {
    fontSize: 9,
    fontWeight: '900',
    color: '#555',
    textTransform: 'uppercase',
    marginBottom: 10,
    letterSpacing: 1.5,
  },
  row: {
    flexDirection: 'row',
    gap: 10,
    marginBottom: 20,
  },
  chip: {
    paddingHorizontal: 15,
    paddingVertical: 8,
    borderRadius: 20,
    borderWidth: 1,
    borderColor: '#222',
    backgroundColor: '#111',
  },
  chipText: {
    fontSize: 10,
    fontWeight: '800',
    color: '#888',
  },
  textWhite: {
    color: '#fff',
  },
  colorCircle: {
    width: 28,
    height: 28,
    borderRadius: 14,
    borderWidth: 2,
    borderColor: 'transparent',
  },
  colorActive: {
    borderColor: '#fff',
    transform: [{ scale: 1.15 }],
  },
  main: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 20,
  },
  nativeVis: {
    width: '100%',
    height: 260,
    backgroundColor: '#050505',
    borderRadius: 30,
    borderWidth: 2,
    borderColor: '#111',
  },
  recordBtn: {
    marginTop: 50,
    paddingHorizontal: 40,
    paddingVertical: 20,
    borderRadius: 40,
  },
  recordBtnActive: {
    backgroundColor: '#ff3b30',
  },
  recordBtnInner: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  recordBtnText: {
    color: '#fff',
    fontSize: 13,
    fontWeight: '900',
    letterSpacing: 1.5,
  },
  playIcon: {
    width: 0,
    height: 0,
    borderStyle: 'solid',
    borderLeftWidth: 10,
    borderRightWidth: 0,
    borderBottomWidth: 7,
    borderTopWidth: 7,
    borderLeftColor: '#fff',
    borderRightColor: 'transparent',
    borderBottomColor: 'transparent',
    borderTopColor: 'transparent',
  },
  stopIcon: {
    width: 12,
    height: 12,
    backgroundColor: '#fff',
    borderRadius: 2,
  },
  info: {
    marginTop: 30,
    fontSize: 10,
    color: '#333',
    fontWeight: '700',
    letterSpacing: 1,
  }
});
