package ru.lekar.bozhiy.ability;

import net.minecraft.resources.ResourceLocation;
import ru.lekar.bozhiy.LekarMod;

public enum Ability {
    HEAL("heal", 160, 1),             // День 1
    HOLY_LIGHT("holy_light", 600, 2), // День 2
    BLESSING("blessing", 900, 3),     // День 3
    CLEANSE("cleanse", 800, 4),       // День 4
    FAITH_WARD("faith_ward", 1200, 5),// День 5
    LAST_PRAYER("last_prayer", 24000, 6); // День 6

    public final String id;
    public final int cooldown;
    public final int minLevel;
    public final int unlockDay;

    Ability(String id, int cooldown, int unlockDay) {
        this.id = id;
        this.cooldown = cooldown;
        this.minLevel = unlockDay;
        this.unlockDay = unlockDay;
    }

    public String langKey() { return "ability.lekar_bozhiy." + id; }

    public ResourceLocation icon() {
        return new ResourceLocation(LekarMod.MODID, "textures/gui/ability/" + id + ".png");
    }
}
