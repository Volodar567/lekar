package ru.lekar.bozhiy.data;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import ru.lekar.bozhiy.LekarMod;
import ru.lekar.bozhiy.ability.HealerService;
import ru.lekar.bozhiy.network.ModNetwork;

@Mod.EventBusSubscriber(modid = LekarMod.MODID)
public class CommonEvents {
    private static final ResourceLocation KEY = new ResourceLocation(LekarMod.MODID, "healer");

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> e) {
        if (e.getObject() instanceof Player) {
            HealerDataProvider prov = new HealerDataProvider();
            e.addCapability(KEY, prov);
            e.addListener(prov::invalidate);
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        e.getOriginal().reviveCaps();
        HealerData.get(e.getEntity()).copyFrom(HealerData.get(e.getOriginal()));
        e.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer sp)) return;
        HealerData d = HealerData.get(sp);
        HealerService.tickLastPrayer(sp);
        if (d.isPrayerActive()) {
            net.minecraft.core.BlockPos altar = net.minecraft.core.BlockPos.of(d.getPrayerBlockPos());
            boolean valid = sp.serverLevel().isLoaded(altar) && sp.blockPosition().distSqr(altar) <= 16.0D
                    && sp.serverLevel().getBlockState(altar).is(ru.lekar.bozhiy.block.ModBlocks.GOD_STATUE.get());
            if (!valid) { d.stopPrayer(); sp.displayClientMessage(Component.literal("§cМолитва прервана: вы отошли от статуи."), true); }
            else if (sp.serverLevel().getGameTime() - d.getPrayerLastTick() >= 20L) {
                d.setPrayerLastTick(sp.serverLevel().getGameTime());
                if (!d.isHealer()) {
                    long elapsed = sp.serverLevel().getGameTime() - d.getPrayerStartTick();
                    if (elapsed >= 3600L) {
                        d.stopPrayer();
                        net.minecraft.world.item.ItemStack relic = new net.minecraft.world.item.ItemStack(ru.lekar.bozhiy.item.ModItems.HOLY_CROSS.get());
                        if (!sp.getInventory().add(relic)) sp.drop(relic, false);
                        sp.serverLevel().playSound(null, altar, net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
                        sp.displayClientMessage(Component.literal("§6Молитва завершена. Статуя даровала вам крест-реликвию."), false);
                    } else if (elapsed % 200L == 0L) {
                        sp.displayClientMessage(Component.literal("§6Молитва: " + (elapsed / 20L) + "/180 секунд"), true);
                        sp.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, altar.getX()+0.5, altar.getY()+1.2, altar.getZ()+0.5, 8, 0.35, 0.5, 0.35, 0.02);
                    }
                } else if (d.getMadness() > 0) {
                    d.addMadness(-1);
                    sp.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, altar.getX()+0.5, altar.getY()+1.0, altar.getZ()+0.5, 5, 0.4, 0.5, 0.4, 0.01);
                    if (d.getMadness() == 0) {
                        d.clearMadness(); d.stopPrayer(); sp.removeEffect(MobEffects.POISON); sp.removeEffect(MobEffects.CONFUSION);
                        sp.displayClientMessage(Component.literal("§aСтатуя поглотила безумие креста."), false);
                    }
                    ModNetwork.syncSelf(sp);
                } else d.stopPrayer();
            }
        }
        if (d.isHealer()) {
            long day = sp.serverLevel().getDayTime() / 24000L;
            if (d.markDaySynced(day)) {
                ModNetwork.syncSelf(sp);
                int count = d.getUnlockedCount(day);
                if (count > 0 && count <= 6 && day > d.getJoinedDay()) {
                    sp.displayClientMessage(Component.translatable("msg.lekar_bozhiy.new_day", count,
                            Component.translatable("ability.lekar_bozhiy." + ru.lekar.bozhiy.ability.Ability.values()[count-1].id)), false);
                    sp.serverLevel().playSound(null, sp.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                            net.minecraft.sounds.SoundSource.PLAYERS, 0.7f, 1.35f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void madnessKill(net.minecraftforge.event.entity.living.LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Monster)) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer player)) return;
        HealerData data = HealerData.get(player);
        if (!data.isMadnessActive()) return;
        data.addMadnessKill();
        if (data.clearMadnessByKills()) {
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.CONFUSION);
            player.displayClientMessage(Component.literal("§aБезумие креста отступило. Вы победили 10 существ."), false);
            ModNetwork.syncSelf(player);
        } else {
            player.displayClientMessage(Component.literal("§cОчищение: " + data.getMadnessKills() + "/10 существ."), true);
        }
    }

    // Игровые недуги: заражение после укусов монстров. Лекарства снимают соответствующие эффекты.
    @SubscribeEvent
    public static void monsterInjury(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Player player) || player.level().isClientSide) return;
        if (e.getSource().getEntity() instanceof Monster && player.getRandom().nextFloat() < 0.12f) {
            if (player.getRandom().nextBoolean()) {
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 0));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 0));
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 500, 0));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 400, 0));
            }
            player.displayClientMessage(Component.translatable("msg.lekar_bozhiy.fever_warning"), true);
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            HealerData data = HealerData.get(sp);
            data.initializeProgressionIfNeeded(sp.serverLevel().getDayTime() / 24000L);
            ModNetwork.syncAll(sp, false);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) ModNetwork.syncAll(sp, false);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) ModNetwork.syncAll(sp, false);
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer target && e.getEntity() instanceof ServerPlayer viewer) {
            ModNetwork.CH.send(PacketDistributor.PLAYER.with(() -> viewer),
                    new ModNetwork.SyncPublic(target.getId(), HealerData.get(target).isHealer(),
                            HealerData.get(target).isMarkVisible(), false));
        }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        // Команды регистрируются на Forge event bus. Корневая команда и
        // справка доступны всем игрокам; изменение уровня — только операторам.
        e.getDispatcher().register(Commands.literal("lekar")
                .executes(c -> {
                    c.getSource().sendSuccess(() -> Component.literal(
                            "§6Лекарь Божий: §e/lekar join§7, §e/lekar leave§7, " +
                            "§e/lekar status§7, §e/lekar diagnose§7, §e/lekar level [1-10]"), false);
                    return 1;
                })
                .then(Commands.literal("help").executes(c -> {
                    c.getSource().sendSuccess(() -> Component.literal(
                            "§6Команды: /lekar join, /lekar leave, /lekar status, " +
                            "/lekar diagnose, /lekar level. Операторы могут задать уровень: /lekar level <1-10>."), false);
                    return 1;
                }))
                .then(Commands.literal("join").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    boolean wasHealer = HealerData.get(p).isHealer();
                    HealerService.join(p);
                    c.getSource().sendSuccess(() -> Component.literal(wasHealer
                            ? "§eСостояние не изменилось: вы уже Лекарь Божий."
                            : "§aСлужение активировано. Данные игрока обновлены."), false);
                    return wasHealer ? 0 : 1;
                }))
                .then(Commands.literal("leave").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    boolean wasHealer = HealerData.get(p).isHealer();
                    HealerService.leave(p);
                    c.getSource().sendSuccess(() -> Component.literal(wasHealer
                            ? "§eСлужение прекращено."
                            : "§eСостояние не изменилось: вы не были Лекарем Божьим."), false);
                    return wasHealer ? 1 : 0;
                }))
                .then(Commands.literal("status").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    HealerData d = HealerData.get(p);
                    Component message = Component.literal("§6Лекарь: §f" + (d.isHealer() ? "да" : "нет")
                            + " §8| §6Уровень: §f" + d.getLevel()
                            + " §8| §6Опыт: §f" + d.getXp() + "/" + d.xpForNext()
                            + " §8| §6Способностей: §f" + d.getUnlockedCount(p.serverLevel().getDayTime() / 24000L)
                            + " §8| §6Безумие: §f" + d.getMadness() + "% (" + d.getMadnessKills() + "/10)"
                            + " §8| §6Молитва: §f" + (d.isPrayerActive() ? "активна" : "нет"));
                    c.getSource().sendSuccess(() -> message, false);
                    return 1;
                }))
                .then(Commands.literal("diagnose").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    java.util.List<String> effects = p.getActiveEffects().stream()
                            .filter(effect -> effect.getEffect().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL)
                            .map(effect -> Component.translatable(effect.getDescriptionId()).getString()).toList();
                    Component result = effects.isEmpty()
                            ? Component.translatable("msg.lekar_bozhiy.diagnosis_clear")
                            : Component.translatable("msg.lekar_bozhiy.diagnosis", String.join(", ", effects));
                    c.getSource().sendSuccess(() -> result, false);
                    return 1;
                }))
                .then(Commands.literal("level")
                        .executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            HealerData d = HealerData.get(p);
                            c.getSource().sendSuccess(() -> Component.literal("§6Ваш уровень: §e" + d.getLevel()
                                    + " §8| §6Опыт: §e" + d.getXp() + "/" + d.xpForNext()), false);
                            return 1;
                        })
                        .then(Commands.argument("n", IntegerArgumentType.integer(1, HealerData.MAX_LEVEL))
                                .requires(source -> source.hasPermission(2))
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    int requestedLevel = IntegerArgumentType.getInteger(c, "n");
                                    int oldLevel = HealerData.get(p).getLevel();
                                    HealerService.setLevel(p, requestedLevel);
                                    int actualLevel = HealerData.get(p).getLevel();
                                    c.getSource().sendSuccess(() -> Component.literal(
                                            oldLevel == actualLevel
                                                    ? "§eУровень уже равен " + actualLevel + ". Опыт сброшен согласно команде."
                                                    : "§aУровень изменён: §e" + oldLevel + " §7→ §e" + actualLevel), true);
                                    return 1;
                                }))));
    }

}
