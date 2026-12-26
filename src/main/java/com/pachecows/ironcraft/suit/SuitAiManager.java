package com.pachecows.ironcraft.suit;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player selectable Suit AI Personality:
 * - JARVIS: -15% energy cost
 * - FRIDAY: +15% weapon combat damage
 * - EDITH: +50% Orbital Scan & Orbital Strike boost
 * - ULTRON: +30% Iron Legion Sentry swarm damage
 */
public class SuitAiManager {
    public enum AiType {
        JARVIS("J.A.R.V.I.S.", "ai_jarvis", "-15% Energy Cost"),
        FRIDAY("F.R.I.D.A.Y.", "ai_friday", "+15% Weapon Power"),
        EDITH("E.D.I.T.H.", "ai_edith", "+50% Orbital Range & Power"),
        ULTRON("ULTRON", "ai_ultron", "+30% Iron Legion Sentry Power");

        public final String displayName;
        public final String voiceClip;
        public final String bonus;

        AiType(String displayName, String voiceClip, String bonus) {
            this.displayName = displayName;
            this.voiceClip = voiceClip;
            this.bonus = bonus;
        }
    }

    private static final Map<UUID, AiType> PLAYER_AI = new ConcurrentHashMap<>();

    public static AiType get(UUID playerId) {
        return PLAYER_AI.getOrDefault(playerId, AiType.JARVIS);
    }

    public static void set(UUID playerId, AiType type) {
        PLAYER_AI.put(playerId, type);
    }

    public static float getEnergyMultiplier(UUID playerId) {
        return get(playerId) == AiType.JARVIS ? 0.85f : 1.0f;
    }

    public static float getDamageMultiplier(UUID playerId) {
        return get(playerId) == AiType.FRIDAY ? 1.15f : 1.0f;
    }

    public static float getOrbitalMultiplier(UUID playerId) {
        return get(playerId) == AiType.EDITH ? 1.50f : 1.0f;
    }

    public static float getSentryDamageMultiplier(UUID playerId) {
        return get(playerId) == AiType.ULTRON ? 1.30f : 1.0f;
    }
}
