package ru.lekar.bozhiy.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import ru.lekar.bozhiy.ability.Ability;

public class HealerData {
    public static final Capability<HealerData> CAP = CapabilityManager.get(new CapabilityToken<>() {});
    public static final int MAX_LEVEL = 10;

    private boolean healer;
    private boolean markVisible = true;
    private int level = 1;
    private int xp;
    private int madness;
    private int madnessKills;
    private long joinedDay;
    private boolean progressionInitialized;
    private boolean prayerActive;
    private long prayerBlockPos;
    private long prayerStartTick;
    private long prayerLastTick;
    private boolean lastPrayerActive;
    private long lastPrayerStartTick;
    private int lastPrayerStage;
    private long lastSyncedDay = Long.MIN_VALUE;
    private final long[] cooldownEnd = new long[Ability.values().length];
    private long madnessBladeCooldownEnd;

    public static HealerData get(Player p) {
        return p.getCapability(CAP).orElseThrow(() -> new IllegalStateException(
                "HealerData capability is missing for player " + p.getGameProfile().getName()
                        + ". Check AttachCapabilitiesEvent and RegisterCapabilitiesEvent."));
    }

    public boolean isHealer() { return healer; }
    public void setHealer(boolean v) { healer = v; }
    public long getJoinedDay() { return joinedDay; }
    public void setJoinedDay(long day) { joinedDay = Math.max(0L, day); progressionInitialized = true; }
    public void initializeProgressionIfNeeded(long day) { if (healer && !progressionInitialized) setJoinedDay(day); }
    public int getUnlockedCount(long worldDay) { return healer ? Math.max(1, Math.min(Ability.values().length, (int)(worldDay - joinedDay + 1))) : 0; }
    public boolean markDaySynced(long day) { if (lastSyncedDay == day) return false; lastSyncedDay = day; return true; }
    public boolean isMarkVisible() { return markVisible; }
    public void setMarkVisible(boolean v) { markVisible = v; }
    public int getLevel() { return level; }
    public void setLevel(int l) { level = Math.max(1, Math.min(MAX_LEVEL, l)); xp = 0; }
    public int getXp() { return xp; }
    public int xpForNext() { return 100 * level; }
    public int getMadness() { return madness; }
    public int getMadnessKills() { return madnessKills; }
    public boolean isMadnessActive() { return madness >= 100; }
    /** Альтернативные способности и призыв меча открываются с половины шкалы. */
    public boolean isMadnessModeActive() { return madness >= 50; }
    public void addMadness(int amount) { madness = Math.max(0, Math.min(100, madness + amount)); }
    public void addMadnessKill() { if (isMadnessActive()) madnessKills = Math.min(10, madnessKills + 1); }
    public boolean clearMadnessByKills() {
        if (madnessKills < 10) return false;
        madness = 0; madnessKills = 0; return true;
    }
    public void clearMadness() { madness = 0; madnessKills = 0; }

    /** @return true, если уровень повысился */
    public boolean addXp(int amount) {
        if (amount <= 0 || level >= MAX_LEVEL) return false;
        xp += amount;
        boolean up = false;
        while (level < MAX_LEVEL && xp >= xpForNext()) {
            xp -= xpForNext();
            level++;
            up = true;
        }
        return up;
    }

    public boolean isPrayerActive() { return prayerActive; }
    public long getPrayerBlockPos() { return prayerBlockPos; }
    public long getPrayerStartTick() { return prayerStartTick; }
    public long getPrayerLastTick() { return prayerLastTick; }
    public void startPrayer(long pos, long tick) { prayerActive = true; prayerBlockPos = pos; prayerStartTick = tick; prayerLastTick = tick; }
    public void stopPrayer() { prayerActive = false; prayerBlockPos = 0L; prayerStartTick = 0L; prayerLastTick = 0L; }
    public void setPrayerLastTick(long tick) { prayerLastTick = tick; }

    public boolean isLastPrayerActive() { return lastPrayerActive; }
    public long getLastPrayerStartTick() { return lastPrayerStartTick; }
    public int getLastPrayerStage() { return lastPrayerStage; }
    public void startLastPrayer(long tick) { lastPrayerActive = true; lastPrayerStartTick = tick; lastPrayerStage = 0; }
    public void setLastPrayerStage(int stage) { lastPrayerStage = Math.max(0, Math.min(3, stage)); }
    public void stopLastPrayer() { lastPrayerActive = false; lastPrayerStartTick = 0L; lastPrayerStage = 0; }

    public long getCooldownEnd(Ability a) { return cooldownEnd[a.ordinal()]; }
    public void setCooldownEnd(Ability a, long t) { cooldownEnd[a.ordinal()] = t; }
    public long[] cooldownCopy() { return cooldownEnd.clone(); }
    public long getMadnessBladeCooldownEnd() { return madnessBladeCooldownEnd; }
    public void setMadnessBladeCooldownEnd(long tick) { madnessBladeCooldownEnd = Math.max(0L, tick); }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putBoolean("healer", healer);
        t.putBoolean("markVisible", markVisible);
        t.putInt("level", level);
        t.putInt("xp", xp);
        t.putInt("madness", madness);
        t.putInt("madnessKills", madnessKills);
        t.putLong("joinedDay", joinedDay);
        t.putBoolean("progressionInitialized", progressionInitialized);
        t.putBoolean("prayerActive", prayerActive);
        t.putLong("prayerBlockPos", prayerBlockPos);
        t.putLong("prayerStartTick", prayerStartTick);
        t.putLong("prayerLastTick", prayerLastTick);
        t.putBoolean("lastPrayerActive", lastPrayerActive);
        t.putLong("lastPrayerStartTick", lastPrayerStartTick);
        t.putInt("lastPrayerStage", lastPrayerStage);
        t.putLongArray("cd", cooldownEnd);
        t.putLong("madnessBladeCooldownEnd", madnessBladeCooldownEnd);
        return t;
    }

    public void load(CompoundTag t) {
        healer = t.getBoolean("healer");
        markVisible = !t.contains("markVisible") || t.getBoolean("markVisible");
        level = Math.max(1, t.getInt("level"));
        xp = Math.max(0, t.getInt("xp"));
        madness = Math.max(0, Math.min(100, t.getInt("madness")));
        madnessKills = Math.max(0, Math.min(10, t.getInt("madnessKills")));
        joinedDay = Math.max(0L, t.getLong("joinedDay"));
        progressionInitialized = t.getBoolean("progressionInitialized") || t.contains("joinedDay");
        prayerActive = t.getBoolean("prayerActive");
        prayerBlockPos = t.getLong("prayerBlockPos");
        prayerStartTick = t.getLong("prayerStartTick");
        prayerLastTick = t.getLong("prayerLastTick");
        lastPrayerActive = t.getBoolean("lastPrayerActive");
        lastPrayerStartTick = t.getLong("lastPrayerStartTick");
        lastPrayerStage = Math.max(0, Math.min(3, t.getInt("lastPrayerStage")));
        lastSyncedDay = Long.MIN_VALUE;
        madnessBladeCooldownEnd = Math.max(0L, t.getLong("madnessBladeCooldownEnd"));
        long[] a = t.getLongArray("cd");
        System.arraycopy(a, 0, cooldownEnd, 0, Math.min(a.length, cooldownEnd.length));
    }

    public void copyFrom(HealerData o) { load(o.save()); }
}
