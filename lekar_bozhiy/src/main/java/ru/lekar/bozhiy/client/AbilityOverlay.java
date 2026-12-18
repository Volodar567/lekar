package ru.lekar.bozhiy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import ru.lekar.bozhiy.ability.Ability;
import ru.lekar.bozhiy.config.ClientConfig;

/** Вертикальная панель способностей сбоку экрана. */
public class AbilityOverlay implements IGuiOverlay {
    private static final int SLOT = 26;
    private static final int GAP = 4;
    private static final int LABEL = 14;

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partial, int sw, int sh) {
        Minecraft mc = Minecraft.getInstance();
        if (!ClientState.healer || mc.options.hideGui || mc.player == null || mc.level == null) return;

        float scale = ClientConfig.PANEL_SCALE.get().floatValue();
        int w = Mth.floor(sw / scale), h = Mth.floor(sh / scale);
        Ability[] all = Ability.values();
        int total = all.length * SLOT + (all.length - 1) * GAP;
        boolean madnessMode = ClientState.madness >= 50;
        int madnessNameWidth = madnessMode ? 112 : 0;
        int panelW = LABEL + SLOT + (madnessMode ? madnessNameWidth + 6 : 0);
        int x0 = ClientConfig.PANEL_LEFT.get() ? 6 : w - panelW - 6;
        int y0 = (h - total) / 2;
        long now = mc.level.getGameTime();

        g.pose().pushPose();
        g.pose().scale(scale, scale, 1f);

        for (Ability ab : all) {
            int i = ab.ordinal();
            int sx = x0 + LABEL;
            int sy = y0 + i * (SLOT + GAP);
            boolean unlocked = ClientState.unlockedCount > ab.ordinal();
            long rem = ClientState.cdEnd[i] - now;
            boolean cooling = rem > 0;
            boolean ready = unlocked && !cooling;

            // плитка
            g.fill(sx - 2, sy - 2, sx + SLOT + 2, sy + SLOT + 2, 0xFF2A1D12);
            g.fill(sx, sy, sx + SLOT, sy + SLOT, 0xFFD9C29E);
            g.fill(sx, sy, sx + SLOT, sy + 1, 0xFFEBDAB8);
            g.fill(sx, sy + SLOT - 1, sx + SLOT, sy + SLOT, 0xFFB89F78);

            // иконка
            if (!ready) g.setColor(0.45f, 0.45f, 0.45f, 1f);
            g.blit(ab.icon(), sx + 3, sy + 3, 20, 20, 0f, 0f, 16, 16, 16, 16);
            g.setColor(1f, 1f, 1f, 1f);

            // подсветка доступной
            if (ready) {
                float pulse = 0.6f + 0.4f * Mth.sin((now + partial) * 0.2f + i);
                int a = (int) (255 * pulse);
                g.renderOutline(sx - 2, sy - 2, SLOT + 4, SLOT + 4, (a << 24) | 0xFFC23C);
            }

            // перезарядка
            if (cooling) {
                int hh = Mth.clamp((int) (SLOT * (rem / (float) ab.cooldown)), 0, SLOT);
                g.fill(sx, sy, sx + SLOT, sy + hh, 0xB0000000);
                long sec = (rem + 19) / 20;
                String t = sec >= 60 ? (sec / 60) + "м" : String.valueOf(sec);
                g.drawCenteredString(mc.font, t, sx + SLOT / 2, sy + SLOT / 2 - 4, 0xFFFFFF);
            } else if (!unlocked) {
                g.fill(sx, sy, sx + SLOT, sy + SLOT, 0xB0000000);
                g.drawCenteredString(mc.font, "день " + ab.unlockDay, sx + SLOT / 2, sy + SLOT / 2 - 4, 0xAAAAAA);
            }

            // анимация активации
            long since = now - ClientState.pressFlash[i];
            if (since >= 0 && since < 10) {
                float k = 1f - since / 10f;
                g.fill(sx, sy, sx + SLOT, sy + SLOT, ((int) (170 * k) << 24) | 0xFFF2C0);
                int grow = (int) ((1f - k) * 5);
                g.renderOutline(sx - 2 - grow, sy - 2 - grow, SLOT + 4 + 2 * grow, SLOT + 4 + 2 * grow,
                        ((int) (200 * k) << 24) | 0xFFD060);
            }

            // Клавиша слева; при безумии показываем новое имя навыка справа.
            String key = KeyBindings.KEYS[i].getTranslatedKeyMessage().getString();
            g.drawString(mc.font, key, sx - 4 - mc.font.width(key), sy + SLOT / 2 - 4,
                    ready ? 0xFFFFFFFF : 0xFF888888, true);
            if (madnessMode) {
                String name = Component.translatable("ability.lekar_bozhiy.madness." + ab.id).getString();
                g.drawString(mc.font, name, sx + SLOT + 5, sy + SLOT / 2 - 4, 0xFFFF7777, true);
            }
        }

        // уровень и опыт
        int by = y0 + total + 8;
        int bx = x0 + LABEL;
        int need = 100 * ClientState.level;
        g.fill(bx, by + 11, bx + SLOT, by + 14, 0xFF2A1D12);
        g.fill(bx, by + 11, bx + (int) (SLOT * Math.min(1f, ClientState.xp / (float) need)), by + 14, 0xFFFFC23C);
        g.drawString(mc.font, Component.translatable("hud.lekar_bozhiy.level", ClientState.level),
                bx - LABEL, by, 0xFFE9D8A8, true);
        int my = by + 18;
        g.drawString(mc.font, "Безумие " + ClientState.madness + "%", bx - LABEL, my, 0xFFFF7777, true);
        g.fill(bx, my + 11, bx + SLOT, my + 14, 0xFF351515);
        g.fill(bx, my + 11, bx + (int)(SLOT * Mth.clamp(ClientState.madness / 100f, 0f, 1f)),
                my + 14, 0xFFCC3434);
        if (ClientState.madness >= 50) {
            g.drawString(mc.font, "I — Призыв меча (20 урона)", bx - LABEL, my + 17, 0xFFFF7777, true);
        }
        if (ClientState.madness >= 100) {
            g.drawString(mc.font, "Убийства: " + ClientState.madnessKills + "/10",
                    bx - LABEL, my + 17, 0xFFFFAAAA, true);
        }

        g.pose().popPose();
    }
}
