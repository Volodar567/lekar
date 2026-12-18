package ru.lekar.bozhiy.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.lekar.bozhiy.LekarMod;
import ru.lekar.bozhiy.ability.Ability;
import ru.lekar.bozhiy.network.ModNetwork;

/** Клиентская обработка клавиш. Игровые действия подтверждает сервер. */
@Mod.EventBusSubscriber(modid = LekarMod.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {
    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        long now = mc.level.getGameTime();
        ClientState.tickMadnessOverlay(now, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());

        while (KeyBindings.SUMMON_MADNESS_BLADE.consumeClick()) {
            if (ClientState.healer && ClientState.madness >= 50)
                ModNetwork.CH.sendToServer(new ModNetwork.SummonMadnessBlade());
        }

        while (KeyBindings.TOGGLE_MARK.consumeClick()) {
            if (ClientState.healer) ModNetwork.CH.sendToServer(new ModNetwork.ToggleMark());
        }

        for (Ability ab : Ability.values()) {
            int i = ab.ordinal();
            while (KeyBindings.KEYS[i].consumeClick()) {
                if (!ClientState.healer) continue;
                ModNetwork.CH.sendToServer(new ModNetwork.UseAbility(i));
                if (ClientState.unlockedCount > i && now >= ClientState.cdEnd[i]) {
                    ClientState.pressFlash[i] = now;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) {
        ClientState.reset();
    }
}
