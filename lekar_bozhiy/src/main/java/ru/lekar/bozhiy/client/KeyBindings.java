package ru.lekar.bozhiy.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;
import ru.lekar.bozhiy.ability.Ability;

public final class KeyBindings {
    public static final String CATEGORY = "key.categories.lekar_bozhiy";
    public static final KeyMapping[] KEYS = new KeyMapping[Ability.values().length];
    public static final KeyMapping SUMMON_MADNESS_BLADE = new KeyMapping("key.lekar_bozhiy.summon_madness_blade",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, CATEGORY);
    public static final KeyMapping TOGGLE_MARK = new KeyMapping("key.lekar_bozhiy.toggle_mark",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY);

    static {
        int[] defaults = {GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N,
                GLFW.GLFW_KEY_G, GLFW.GLFW_KEY_H, GLFW.GLFW_KEY_J};
        for (Ability a : Ability.values()) {
            KEYS[a.ordinal()] = new KeyMapping("key.lekar_bozhiy." + a.id, KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM, defaults[a.ordinal()], CATEGORY);
        }
    }
    private KeyBindings() {}
}
