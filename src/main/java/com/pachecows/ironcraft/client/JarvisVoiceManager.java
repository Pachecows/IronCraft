package com.pachecows.ironcraft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Plays spoken J.A.R.V.I.S. AI helmet voice lines directly from bundled WAV assets.
 */
public class JarvisVoiceManager {
    private static final ExecutorService AUDIO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "IronCraft-JARVIS-Voice");
        t.setDaemon(true);
        return t;
    });
    private static final Map<String, Long> COOLDOWNS = new ConcurrentHashMap<>();
    private static volatile Clip activeClip = null;

    public static void play(String clipId) {
        long now = System.currentTimeMillis();
        long minCooldown = clipId.equals("target_locked") ? 8000L : 1400L;
        Long last = COOLDOWNS.get(clipId);
        if (last != null && now - last < minCooldown) return;
        COOLDOWNS.put(clipId, now);

        MinecraftClient client = MinecraftClient.getInstance();
        float masterVol = client != null && client.options != null
            ? client.options.getSoundVolume(SoundCategory.MASTER) * client.options.getSoundVolume(SoundCategory.VOICE)
            : 1.0f;
        if (masterVol <= 0.01f) return;

        final float vol = Math.min(1.0f, Math.max(0.05f, masterVol));
        AUDIO_EXEC.submit(() -> {
            try {
                if (activeClip != null && activeClip.isRunning()) {
                    activeClip.stop();
                    activeClip.close();
                }
                String resPath = "/assets/ironcraft/sounds/jarvis/" + clipId + ".wav";
                InputStream raw = JarvisVoiceManager.class.getResourceAsStream(resPath);
                if (raw == null) return;
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                        float dB = (float) (Math.log10(vol) * 20.0);
                        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));
                    }
                    activeClip = clip;
                    clip.start();
                }
            } catch (Exception ignored) {}
        });
    }
}
