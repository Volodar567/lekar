package ru.lekar.bozhiy.client;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.lekar.bozhiy.LekarMod;
import ru.lekar.bozhiy.entity.ModEntities;
import ru.lekar.bozhiy.client.renderer.MadnessBladeRenderer;

@Mod.EventBusSubscriber(modid = LekarMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        for (var k : KeyBindings.KEYS) e.register(k);
        e.register(KeyBindings.TOGGLE_MARK);
        e.register(KeyBindings.SUMMON_MADNESS_BLADE);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "ability_panel", new AbilityOverlay());
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "madness_whispers", new MadnessOverlay());
    }

    @SubscribeEvent
    public static void entityRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.MADNESS_BLADE.get(), MadnessBladeRenderer::new);
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers e) {
        for (String skin : e.getSkins()) {
            PlayerRenderer pr = e.getSkin(skin);
            if (pr != null) pr.addLayer(new CrossLayer(pr));
        }
    }
}
