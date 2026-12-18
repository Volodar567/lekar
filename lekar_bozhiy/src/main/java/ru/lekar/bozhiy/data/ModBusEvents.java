package ru.lekar.bozhiy.data;

import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.lekar.bozhiy.LekarMod;

@Mod.EventBusSubscriber(modid = LekarMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModBusEvents {
    @SubscribeEvent
    public static void registerCaps(RegisterCapabilitiesEvent e) {
        e.register(HealerData.class);
    }
}
