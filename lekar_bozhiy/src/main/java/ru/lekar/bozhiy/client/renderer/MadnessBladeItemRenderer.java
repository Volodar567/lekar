package ru.lekar.bozhiy.client.renderer;

import ru.lekar.bozhiy.client.model.MadnessBladeItemModel;
import ru.lekar.bozhiy.item.MadnessBladeItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class MadnessBladeItemRenderer extends GeoItemRenderer<MadnessBladeItem> {
    public MadnessBladeItemRenderer() { super(new MadnessBladeItemModel()); }
}
