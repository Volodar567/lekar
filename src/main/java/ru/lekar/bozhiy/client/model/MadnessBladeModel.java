package ru.lekar.bozhiy.client.model;

import net.minecraft.resources.ResourceLocation;
import ru.lekar.bozhiy.LekarMod;
import ru.lekar.bozhiy.entity.MadnessBladeEntity;
import software.bernie.geckolib.model.GeoModel;

public class MadnessBladeModel extends GeoModel<MadnessBladeEntity> {
    private static final ResourceLocation MODEL = new ResourceLocation(LekarMod.MODID, "geo/madness_blade.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(LekarMod.MODID, "textures/entity/madness_blade.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(LekarMod.MODID, "animations/madness_blade.animation.json");
    @Override public ResourceLocation getModelResource(MadnessBladeEntity entity) { return MODEL; }
    @Override public ResourceLocation getTextureResource(MadnessBladeEntity entity) { return TEXTURE; }
    @Override public ResourceLocation getAnimationResource(MadnessBladeEntity entity) { return ANIMATION; }
}
