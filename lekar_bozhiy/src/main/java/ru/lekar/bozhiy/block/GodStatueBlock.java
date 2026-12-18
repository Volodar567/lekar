package ru.lekar.bozhiy.block;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.lekar.bozhiy.data.HealerData;
public class GodStatueBlock extends Block {
 public GodStatueBlock(Properties properties) { super(properties); }
 @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
  if (level.isClientSide) return InteractionResult.SUCCESS;
  if (!(player instanceof ServerPlayer sp)) return InteractionResult.CONSUME;
  HealerData data = HealerData.get(sp);
  if (data.isPrayerActive() && data.getPrayerBlockPos() == pos.asLong()) { data.stopPrayer(); sp.displayClientMessage(Component.literal("Молитва прервана."), true); return InteractionResult.CONSUME; }
  if (data.isPrayerActive()) data.stopPrayer();
  if (!data.isHealer()) {
   boolean alreadyHasRelic = sp.getInventory().items.stream().anyMatch(stack -> stack.is(ru.lekar.bozhiy.item.ModItems.HOLY_CROSS.get()));
   if (alreadyHasRelic) { sp.displayClientMessage(Component.literal("У вас уже есть крест-реликвия."), true); return InteractionResult.CONSUME; }
   data.startPrayer(pos.asLong(), level.getGameTime()); sp.displayClientMessage(Component.literal("§6Вы начали молиться. Не отходите от статуи 3 минуты."), false); }
  else if (data.getMadness() > 0) { data.startPrayer(pos.asLong(), level.getGameTime()); sp.displayClientMessage(Component.literal("§dСтатуя принимает вашу злобу. Оставайтесь рядом для очищения."), false); }
  else sp.displayClientMessage(Component.literal("Статуя молчит. Вам нечего передать."), true);
  return InteractionResult.CONSUME;
 }
}
