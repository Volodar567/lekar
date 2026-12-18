package ru.lekar.bozhiy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class MadnessOverlay implements IGuiOverlay {
 @Override public void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
  Minecraft mc = Minecraft.getInstance();
  if (mc.player == null || mc.options.hideGui || ClientState.madness < 100 || ClientState.madnessPhrase.isEmpty()) return;
  long now = mc.level == null ? 0L : mc.level.getGameTime();
  float in = Mth.clamp((now - ClientState.madnessPhraseStart + partial) / 10.0F, 0F, 1F);
  float out = Mth.clamp((ClientState.madnessPhraseEnd - now - partial) / 12.0F, 0F, 1F);
  int alpha = (int)(210 * Math.min(in, out));
  if (alpha <= 0) return;
  int color = (alpha << 24) | 0x00FF5555;
  int x = Mth.clamp(ClientState.madnessPhraseX, 45, Math.max(45, width - 45));
  int y = Mth.clamp(ClientState.madnessPhraseY, 20, Math.max(20, height - 30));
  g.pose().pushPose();
  g.pose().translate(x, y, 0.0D);
  g.pose().scale(2.35F, 2.35F, 1.0F);
  g.drawCenteredString(mc.font, ClientState.madnessPhrase, 1, 1, (alpha << 24));
  g.drawCenteredString(mc.font, ClientState.madnessPhrase, 0, 0, color);
  g.pose().popPose();
 }
}
