package ru.lekar.bozhiy.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.lekar.bozhiy.LekarMod;
import ru.lekar.bozhiy.block.ModBlocks;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LekarMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LekarMod.MODID);

    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage",
            () -> new MedicineItem(MedicineItem.Kind.BANDAGE, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> HERBAL_TONIC = ITEMS.register("herbal_tonic",
            () -> new MedicineItem(MedicineItem.Kind.HERBAL_TONIC, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> HOLY_ANTISEPTIC = ITEMS.register("holy_antiseptic",
            () -> new MedicineItem(MedicineItem.Kind.HOLY_ANTISEPTIC, new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> GOD_STATUE_ITEM = ITEMS.register("god_statue", () -> new net.minecraft.world.item.BlockItem(ModBlocks.GOD_STATUE.get(), new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ANTIDOTE = ITEMS.register("antidote",
            () -> new MedicineItem(MedicineItem.Kind.ANTIDOTE, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> RESTORATIVE_TONIC = ITEMS.register("restorative_tonic",
            () -> new MedicineItem(MedicineItem.Kind.RESTORATIVE_TONIC, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> MADNESS_BLADE = ITEMS.register("madness_blade",
            () -> new MadnessBladeItem(new Item.Properties().stacksTo(1).fireResistant()));

    // Additional medical collection inspired by the supplied item reference sheet.
    public static final RegistryObject<Item> HEALING_POTION = ITEMS.register("healing_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> REGENERATION_POTION = ITEMS.register("regeneration_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> STRENGTH_POTION = ITEMS.register("strength_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> PROTECTION_POTION = ITEMS.register("protection_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SPEED_POTION = ITEMS.register("speed_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> INVISIBILITY_POTION = ITEMS.register("invisibility_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> POISON_POTION = ITEMS.register("poison_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> RESISTANCE_POTION = ITEMS.register("resistance_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> NIGHT_VISION_POTION = ITEMS.register("night_vision_potion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> MEDKIT = ITEMS.register("medkit", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> STERILE_BANDAGE = ITEMS.register("sterile_bandage", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> OINTMENT = ITEMS.register("ointment", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> PLASTER = ITEMS.register("plaster", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SYRINGE = ITEMS.register("syringe", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> HEMOSTATIC_POWDER = ITEMS.register("hemostatic_powder", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> MEDICAL_KIT = ITEMS.register("medical_kit", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> MEDICINAL_HERB = ITEMS.register("medicinal_herb", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> MINT = ITEMS.register("mint", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> CHAMOMILE = ITEMS.register("chamomile", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> YARROW = ITEMS.register("yarrow", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> SAGE = ITEMS.register("sage", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> ST_JOHNS_WORT = ITEMS.register("st_johns_wort", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> MOTHERWORT = ITEMS.register("motherwort", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> WORMWOOD = ITEMS.register("wormwood", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> ALOE = ITEMS.register("aloe", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> DRIED_HERBS = ITEMS.register("dried_herbs", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> HERBAL_TEA = ITEMS.register("herbal_tea", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> TINCTURE = ITEMS.register("tincture", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> HERBAL_INFUSION = ITEMS.register("herbal_infusion", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> HOLY_WATER = ITEMS.register("holy_water", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> RECIPE_BOOK = ITEMS.register("recipe_book", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> HEALING_ALTAR = ITEMS.register("healing_altar", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> POTION_BOWL = ITEMS.register("potion_bowl", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> HEALING_TORCH = ITEMS.register("healing_torch", () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> HOLY_CROSS = ITEMS.register("holy_cross",
            () -> new HolyCrossItem(new Item.Properties().stacksTo(1).fireResistant()));

    public static final RegistryObject<CreativeModeTab> MEDICAL_TAB = TABS.register("medical",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lekar_bozhiy.medical"))
                    .icon(() -> new ItemStack(HOLY_CROSS.get()))
                    .displayItems((params, output) -> {
                        output.accept(GOD_STATUE_ITEM.get());
                        output.accept(HOLY_CROSS.get());
                        output.accept(BANDAGE.get());
                        output.accept(HERBAL_TONIC.get());
                        output.accept(HOLY_ANTISEPTIC.get());
                        output.accept(ANTIDOTE.get());
                        output.accept(RESTORATIVE_TONIC.get());
                        output.accept(HEALING_POTION.get());
                        output.accept(REGENERATION_POTION.get());
                        output.accept(STRENGTH_POTION.get());
                        output.accept(PROTECTION_POTION.get());
                        output.accept(SPEED_POTION.get());
                        output.accept(INVISIBILITY_POTION.get());
                        output.accept(POISON_POTION.get());
                        output.accept(RESISTANCE_POTION.get());
                        output.accept(NIGHT_VISION_POTION.get());
                        output.accept(MEDKIT.get());
                        output.accept(STERILE_BANDAGE.get());
                        output.accept(OINTMENT.get());
                        output.accept(PLASTER.get());
                        output.accept(SYRINGE.get());
                        output.accept(HEMOSTATIC_POWDER.get());
                        output.accept(MEDICAL_KIT.get());
                        output.accept(MEDICINAL_HERB.get());
                        output.accept(MINT.get());
                        output.accept(CHAMOMILE.get());
                        output.accept(YARROW.get());
                        output.accept(SAGE.get());
                        output.accept(ST_JOHNS_WORT.get());
                        output.accept(MOTHERWORT.get());
                        output.accept(WORMWOOD.get());
                        output.accept(ALOE.get());
                        output.accept(DRIED_HERBS.get());
                        output.accept(HERBAL_TEA.get());
                        output.accept(TINCTURE.get());
                        output.accept(HERBAL_INFUSION.get());
                        output.accept(HOLY_WATER.get());
                        output.accept(RECIPE_BOOK.get());
                        output.accept(HEALING_ALTAR.get());
                        output.accept(POTION_BOWL.get());
                        output.accept(HEALING_TORCH.get());
                    }).build());

    private ModItems() {}
    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
