package ru.lekar.bozhiy.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import ru.lekar.bozhiy.client.model.MadnessBladeModel;
import ru.lekar.bozhiy.entity.MadnessBladeEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MadnessBladeRenderer extends GeoEntityRenderer<MadnessBladeEntity> {
    public MadnessBladeRenderer(EntityRendererProvider.Context context) {
        super(context, new MadnessBladeModel());
        this.shadowRadius = 0.35F;
    }
}
