package ru.lekar.bozhiy.client.model;

import net.minecraft.resources.ResourceLocation;
import ru.lekar.bozhiy.LekarMod;
import ru.lekar.bozhiy.item.MadnessBladeItem;
import software.bernie.geckolib.model.GeoModel;

public class MadnessBladeItemModel extends GeoModel<MadnessBladeItem> {
    @Override public ResourceLocation getModelResource(MadnessBladeItem item) { return new ResourceLocation(LekarMod.MODID, "geo/madness_blade.geo.json"); }
    @Override public ResourceLocation getTextureResource(MadnessBladeItem item) { return new ResourceLocation(LekarMod.MODID, "textures/entity/madness_blade.png"); }
    @Override public ResourceLocation getAnimationResource(MadnessBladeItem item) { return new ResourceLocation(LekarMod.MODID, "animations/madness_blade.animation.json"); }
}
