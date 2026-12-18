package ru.lekar.bozhiy;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import ru.lekar.bozhiy.config.ClientConfig;
import ru.lekar.bozhiy.network.ModNetwork;
import ru.lekar.bozhiy.item.ModItems;
import ru.lekar.bozhiy.entity.ModEntities;
import ru.lekar.bozhiy.block.ModBlocks;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(LekarMod.MODID)
public class LekarMod {
    public static final String MODID = "lekar_bozhiy";

    public LekarMod() {
        ModNetwork.register();
        ModBlocks.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModItems.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModEntities.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }
}
