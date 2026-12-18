package ru.lekar.bozhiy.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.lekar.bozhiy.network.ModNetwork;

import java.util.List;
import java.util.function.Predicate;

public class MedicineItem extends Item {
    public enum Kind { BANDAGE, HERBAL_TONIC, HOLY_ANTISEPTIC, ANTIDOTE, RESTORATIVE_TONIC }
    private final Kind kind;
    public MedicineItem(Kind kind, Properties properties) { super(properties); this.kind = kind; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
        boolean changed = false;
        switch (kind) {
            case BANDAGE -> {
                if (player.getHealth() < player.getMaxHealth()) { player.heal(5.0F); changed = true; }
                changed |= remove(player, e -> e.getEffect().getDescriptionId().contains("wither"));
            }
            case HERBAL_TONIC -> changed = remove(player, e -> has(e, "poison", "weakness", "slowness", "hunger", "nausea"));
            case HOLY_ANTISEPTIC -> changed = remove(player, e -> e.getEffect().getCategory() == MobEffectCategory.HARMFUL);
            case ANTIDOTE -> changed = remove(player, e -> has(e, "poison"));
            case RESTORATIVE_TONIC -> changed = remove(player, e -> has(e, "weakness", "slowness", "hunger", "nausea"));
        }
        if (!changed) {
            player.displayClientMessage(Component.translatable("msg.lekar_bozhiy.medicine_no_effect"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
        level.playSound(null, player.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.8F, 1.2F);
        player.displayClientMessage(Component.translatable("msg.lekar_bozhiy.medicine_used"), true);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) ModNetwork.syncSelf(sp);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        String key = switch (kind) {
            case BANDAGE -> "tooltip.lekar_bozhiy.bandage";
            case HERBAL_TONIC -> "tooltip.lekar_bozhiy.herbal_tonic";
            case HOLY_ANTISEPTIC -> "tooltip.lekar_bozhiy.holy_antiseptic";
            case ANTIDOTE -> "tooltip.lekar_bozhiy.antidote";
            case RESTORATIVE_TONIC -> "tooltip.lekar_bozhiy.restorative_tonic";
        };
        tooltip.add(Component.translatable(key));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    private static boolean has(MobEffectInstance effect, String... parts) {
        String id = effect.getEffect().getDescriptionId();
        for (String part : parts) if (id.contains(part)) return true;
        return false;
    }
    private static boolean remove(LivingEntity entity, Predicate<MobEffectInstance> predicate) {
        List<MobEffect> effects = entity.getActiveEffects().stream().filter(predicate)
                .map(MobEffectInstance::getEffect).toList();
        effects.forEach(entity::removeEffect);
        return !effects.isEmpty();
    }
}
