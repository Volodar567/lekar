package ru.lekar.bozhiy.client;

import net.minecraft.client.Minecraft;
import ru.lekar.bozhiy.ability.Ability;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Клиентское состояние класса (только для HUD и рендера). */
public final class ClientState {
    private ClientState() {}

    public static boolean healer;
    public static boolean markVisible = true;
    public static int level = 1;
    public static int xp;
    public static int madness;
    public static int madnessKills;
    public static int unlockedCount = 1;
    public static final long[] cdEnd = new long[Ability.values().length];
    public static final long[] pressFlash = new long[Ability.values().length];
    public static String madnessPhrase = "";
    public static long madnessPhraseStart;
    public static long madnessPhraseEnd;
    public static long nextMadnessPhrase;
    public static int madnessPhraseX;
    public static int madnessPhraseY;

    private static final Map<Integer, Boolean> healers = new HashMap<>();
    private static final Map<Integer, Boolean> visibleMarks = new HashMap<>();
    private static final Map<Integer, Fade> fades = new HashMap<>();
    private static final long FADE_TICKS = 36L;

    private static final class Fade {
        final float from;
        final float to;
        final long start;
        Fade(float from, float to, long start) { this.from = from; this.to = to; this.start = start; }
    }

    static { Arrays.fill(pressFlash, Long.MIN_VALUE / 2); }

    public static void reset() {
        healer = false; markVisible = true; level = 1; xp = 0; madness = 0; madnessKills = 0; unlockedCount = 1;
        Arrays.fill(cdEnd, 0);
        madnessPhrase = ""; madnessPhraseStart = 0; madnessPhraseEnd = 0; nextMadnessPhrase = 0;
        Arrays.fill(pressFlash, Long.MIN_VALUE / 2);
        healers.clear();
        visibleMarks.clear();
        fades.clear();
    }

    public static void applySelf(boolean h, boolean visible, int l, int x, int madnessValue,
                                 int kills, int unlocked, long[] cd) {
        healer = h; markVisible = visible; level = l; xp = x;
        madness = madnessValue; madnessKills = kills; unlockedCount = unlocked;
        System.arraycopy(cd, 0, cdEnd, 0, Math.min(cd.length, cdEnd.length));
    }

    public static void applyPublic(int id, boolean h, boolean visible, boolean animate) {
        if (!h) {
            healers.remove(id);
            visibleMarks.remove(id);
            fades.remove(id);
            return;
        }
        healers.put(id, true);
        boolean wasKnown = visibleMarks.containsKey(id);
        float current = wasKnown ? markAlpha(id, Minecraft.getInstance().level == null ? 0L :
                Minecraft.getInstance().level.getGameTime(), 0f) : 0f;
        visibleMarks.put(id, visible);
        if (animate) {
            Minecraft mc = Minecraft.getInstance();
            long now = mc.level == null ? 0L : mc.level.getGameTime();
            float from = wasKnown ? current : (visible ? 0f : 1f);
            fades.put(id, new Fade(from, visible ? 1f : 0f, now));
        } else {
            fades.remove(id);
        }
    }

    /** Плавная прозрачность знака: 36 игровых тиков (около 1,8 секунды). */
    public static float markAlpha(int entityId, long gameTime, float partial) {
        boolean targetVisible = visibleMarks.getOrDefault(entityId, true);
        Fade f = fades.get(entityId);
        if (f == null) return targetVisible ? 1f : 0f;
        float t = Math.max(0f, Math.min(1f, (gameTime - f.start + partial) / (float) FADE_TICKS));
        // Smoothstep убирает резкий старт и остановку прозрачности.
        float smooth = t * t * (3f - 2f * t);
        float value = f.from + (f.to - f.from) * smooth;
        if (t >= 1f) fades.remove(entityId);
        return value;
    }

    public static void tickMadnessOverlay(long now, int screenWidth, int screenHeight) {
        if (madness < 100) { madnessPhrase = ""; nextMadnessPhrase = now + 60; return; }
        if (now >= nextMadnessPhrase) {
            String[] phrases = {"Убей", "Прикончи", "Они повсюду", "Ты сильнее"};
            int pick = (int)(Math.random() * phrases.length);
            madnessPhrase = phrases[pick];
            madnessPhraseStart = now;
            madnessPhraseEnd = now + 55;
            nextMadnessPhrase = now + 100 + (long)(Math.random() * 140);
            madnessPhraseX = 50 + (int)(Math.random() * Math.max(1, screenWidth - 100));
            madnessPhraseY = 35 + (int)(Math.random() * Math.max(1, screenHeight / 2 - 35));
        }
        if (now >= madnessPhraseEnd) madnessPhrase = "";
    }

    public static boolean isHealer(int entityId) { return healers.containsKey(entityId); }
    public static boolean isMarkVisible(int entityId) { return visibleMarks.getOrDefault(entityId, true); }

 }
