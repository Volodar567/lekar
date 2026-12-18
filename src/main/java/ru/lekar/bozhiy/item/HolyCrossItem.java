package ru.lekar.bozhiy.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.lekar.bozhiy.ability.HealerService;
import ru.lekar.bozhiy.data.HealerData;

/** Реликвия однократного принятия силы. Поглощается только после успешной активации. */
public class HolyCrossItem extends Item {
    public HolyCrossItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player,
                                                   InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.fail(stack);

        if (HealerData.get(sp).isHealer()) {
            sp.displayClientMessage(Component.literal("Сила лекаря уже принята. Эта реликвия больше не нужна."), true);
            return InteractionResultHolder.fail(stack);
        }

        HealerService.join(sp);
        if (!HealerData.get(sp).isHealer()) {
            sp.displayClientMessage(Component.literal("Не удалось принять силу. Реликвия сохранена."), true);
            return InteractionResultHolder.fail(stack);
        }

        stack.shrink(1);
        sp.getCooldowns().addCooldown(this, 40);
        sp.displayClientMessage(Component.literal("Реликвия поглощена. Сила лекаря теперь принадлежит вам."), false);
        return InteractionResultHolder.success(stack);
    }
}
