package com.paiagent.adapter.tool.tts;

import com.paiagent.adapter.tool.ToolProvider;
import com.paiagent.engine.context.ExecutionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Map;

/**
 * Mock TTS provider for development. Generates a simple audio tone as WAV.
 * Replace with real TTS service (CosyVoice, Azure, ElevenLabs) in production.
 */
@Slf4j
@Component
public class MockTTSProvider implements ToolProvider {

    @Override
    public Map<String, Object> execute(Map<String, Object> params, ExecutionContext context) {
        String text = params.containsKey("text") ? params.get("text").toString() : "";
        if (text.isEmpty()) {
            text = params.containsKey("input") ? params.get("input").toString() : "Hello World";
        }

        log.info("Mock TTS: synthesizing text ({} chars)", text.length());

        try {
            // Simulate processing delay
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Generate a simple WAV audio (sine wave tone)
        byte[] audioBytes = generateWavTone(440, 2.0, 16000);
        String audioBase64 = Base64.getEncoder().encodeToString(audioBytes);

        return Map.of(
                "audioBase64", audioBase64,
                "audioFormat", "wav",
                "durationMs", 2000,
                "text", text
        );
    }

    @Override
    public String toolName() {
        return "tts";
    }

    @Override
    public String description() {
        return "Mock TTS provider for development. Generates a sine wave audio tone.";
    }

    /**
     * Generate a simple WAV file with a sine wave tone.
     */
    private byte[] generateWavTone(double frequency, double durationSeconds, int sampleRate) {
        int numSamples = (int) (durationSeconds * sampleRate);
        byte[] samples = new byte[numSamples * 2]; // 16-bit mono

        for (int i = 0; i < numSamples; i++) {
            double t = (double) i / sampleRate;
            // Apply fade-in and fade-out envelope
            double envelope = 1.0;
            if (t < 0.05) envelope = t / 0.05;
            if (t > durationSeconds - 0.05) envelope = (durationSeconds - t) / 0.05;

            double value = envelope * Math.sin(2 * Math.PI * frequency * t) * 0.5;
            short sample = (short) (value * Short.MAX_VALUE);
            samples[i * 2] = (byte) (sample & 0xFF);
            samples[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }

        // Build WAV header + data
        int dataSize = samples.length;
        int totalSize = 44 + dataSize;
        byte[] wav = new byte[totalSize];

        // RIFF header
        writeString(wav, 0, "RIFF");
        writeInt(wav, 4, totalSize - 8);
        writeString(wav, 8, "WAVE");

        // fmt chunk
        writeString(wav, 12, "fmt ");
        writeInt(wav, 16, 16); // chunk size
        writeShort(wav, 20, (short) 1); // PCM
        writeShort(wav, 22, (short) 1); // mono
        writeInt(wav, 24, sampleRate);
        writeInt(wav, 28, sampleRate * 2); // byte rate
        writeShort(wav, 32, (short) 2); // block align
        writeShort(wav, 34, (short) 16); // bits per sample

        // data chunk
        writeString(wav, 36, "data");
        writeInt(wav, 40, dataSize);
        System.arraycopy(samples, 0, wav, 44, dataSize);

        return wav;
    }

    private void writeString(byte[] buf, int offset, String s) {
        for (int i = 0; i < s.length(); i++) {
            buf[offset + i] = (byte) s.charAt(i);
        }
    }

    private void writeInt(byte[] buf, int offset, int value) {
        buf[offset] = (byte) (value & 0xFF);
        buf[offset + 1] = (byte) ((value >> 8) & 0xFF);
        buf[offset + 2] = (byte) ((value >> 16) & 0xFF);
        buf[offset + 3] = (byte) ((value >> 24) & 0xFF);
    }

    private void writeShort(byte[] buf, int offset, short value) {
        buf[offset] = (byte) (value & 0xFF);
        buf[offset + 1] = (byte) ((value >> 8) & 0xFF);
    }
}
