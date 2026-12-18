package ru.lekar.bozhiy.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import ru.lekar.bozhiy.item.ModItems;

import java.util.UUID;

/** Floating, animated manifestation. The server converts it into the real sword on pickup. */
public class MadnessBladeEntity extends Entity implements GeoEntity {
    private static final RawAnimation SUMMON = RawAnimation.begin().thenPlay("animation.madness_blade.summon").thenLoop("animation.madness_blade.hover");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private UUID owner;
    private int age;
    private boolean materialized;

    public MadnessBladeEntity(EntityType<? extends MadnessBladeEntity> type, Level level) { super(type, level); }
    public void setOwner(UUID owner) { this.owner = owner; }
    public UUID getOwner() { return owner; }
    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
        age = tag.getInt("Age"); materialized = tag.getBoolean("Materialized");
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putInt("Age", age); tag.putBoolean("Materialized", materialized);
    }
    @Override public void tick() {
        super.tick();
        age++;
        if (level().isClientSide) return;
        // Keep the manifestation suspended and slowly rotating in place.
        setDeltaMovement(Vec3.ZERO);
        if (age >= 60) materialized = true;
        if (age > 20 && owner != null && materialized) {
            Player player = level().getPlayerByUUID(owner);
            if (player instanceof ServerPlayer serverPlayer && player.distanceToSqr(this) <= 2.25D) {
                ItemStack sword = new ItemStack(ModItems.MADNESS_BLADE.get());
                if (!serverPlayer.getInventory().add(sword)) serverPlayer.drop(sword, false);
                discard();
            }
        }
        if (age > 20 * 30) discard();
    }
    public boolean isMaterialized() { return materialized; }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "blade_controller", 0, state -> state.setAndContinue(SUMMON)));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
