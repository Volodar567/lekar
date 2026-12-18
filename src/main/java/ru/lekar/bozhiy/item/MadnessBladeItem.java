package ru.lekar.bozhiy.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import ru.lekar.bozhiy.client.renderer.MadnessBladeItemRenderer;

import java.util.function.Consumer;

/** GeckoLib-rendered weapon item; retains vanilla sword combat and durability behaviour. */
public class MadnessBladeItem extends net.minecraft.world.item.SwordItem implements GeoItem {
    private static final RawAnimation HELD = RawAnimation.begin().thenLoop("animation.madness_blade.held");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MadnessBladeItem(Properties properties) {
        super(net.minecraft.world.item.Tiers.NETHERITE, 15, -2.4F, properties);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "blade_item_controller", 0,
                state -> state.setAndContinue(HELD)));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MadnessBladeItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new MadnessBladeItemRenderer();
                return renderer;
            }
        });
    }
}
