package ru.lekar.bozhiy.block;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.lekar.bozhiy.LekarMod;
public final class ModBlocks {
 public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, LekarMod.MODID);
 public static final RegistryObject<Block> GOD_STATUE = BLOCKS.register("god_statue", () -> new GodStatueBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.5F).sound(SoundType.STONE).lightLevel(s -> 7)));
 private ModBlocks() {}
 public static void register(IEventBus bus) { BLOCKS.register(bus); }
}
