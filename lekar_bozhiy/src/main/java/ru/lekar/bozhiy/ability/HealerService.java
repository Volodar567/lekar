package ru.lekar.bozhiy.ability;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import ru.lekar.bozhiy.item.ModItems;
import ru.lekar.bozhiy.entity.ModEntities;
import ru.lekar.bozhiy.entity.MadnessBladeEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import ru.lekar.bozhiy.data.HealerData;
import ru.lekar.bozhiy.network.ModNetwork;

import java.util.List;

/** Серверная логика класса: вступление, способности, опыт. */
public final class HealerService {
    private HealerService() {}

    // ---------- класс ----------

    public static void join(ServerPlayer p) {
        HealerData d = HealerData.get(p);
        if (d.isHealer()) {
            p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.already"), true);
            return;
        }
        d.setHealer(true);
        d.setJoinedDay(p.serverLevel().getDayTime() / 24000L);
        ModNetwork.syncAll(p, true);
        ServerLevel lvl = p.serverLevel();
        lvl.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1f, 1.3f);
        lvl.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 0.8f);
        ring(lvl, p.position(), 1.2, ParticleTypes.END_ROD, 40);
        lvl.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getEyeY(), p.getZ(), 30, 0.4, 0.6, 0.4, 0.05);
        p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.joined"), false);
    }

    public static void leave(ServerPlayer p) {
        HealerData d = HealerData.get(p);
        if (!d.isHealer()) {
            p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.not_healer"), true);
            return;
        }
        d.setHealer(false);
        ModNetwork.syncAll(p, false);
        p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.left"), false);
    }

    public static void setLevel(ServerPlayer p, int level) {
        HealerData d = HealerData.get(p);
        d.setLevel(level);
        ModNetwork.syncSelf(p);
        p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.level_set", d.getLevel()), false);
    }

    /** Призыв меча безумия: меч материализуется перед игроком и подбирается как настоящий предмет. */
    public static void summonMadnessBlade(ServerPlayer p) {
        HealerData d = HealerData.get(p);
        if (!d.isHealer() || !d.isMadnessModeActive()) {
            p.displayClientMessage(Component.literal("§cМеч отвечает только на активное безумие креста."), true);
            return;
        }
        boolean alreadyHasBlade = p.getInventory().items.stream().anyMatch(s -> s.is(ModItems.MADNESS_BLADE.get()))
                || p.getInventory().offhand.stream().anyMatch(s -> s.is(ModItems.MADNESS_BLADE.get()));
        if (alreadyHasBlade) {
            p.displayClientMessage(Component.literal("§cМеч безумия уже находится у вас."), true);
            return;
        }
        long now = p.serverLevel().getGameTime();
        if (now < d.getMadnessBladeCooldownEnd()) {
            p.displayClientMessage(Component.literal("§cПризыв меча восстановится через "
                    + ((d.getMadnessBladeCooldownEnd() - now + 19L) / 20L) + " сек."), true);
            return;
        }
        Vec3 look = p.getLookAngle().normalize();
        Vec3 spawn = p.getEyePosition().add(look.scale(1.65D)).add(0.0D, -0.28D, 0.0D);
        MadnessBladeEntity blade = new MadnessBladeEntity(ModEntities.MADNESS_BLADE.get(), p.serverLevel());
        blade.setPos(spawn.x, spawn.y, spawn.z);
        blade.setOwner(p.getUUID());
        p.serverLevel().addFreshEntity(blade);
        // Red summoning sigil and runic sparks. The animated GeoEntity remains in the world
        // for three seconds before it can be collected by its summoner.
        ring(p.serverLevel(), spawn, 1.35D, new DustParticleOptions(new Vector3f(0.95F, 0.015F, 0.035F), 1.35F), 88);
        p.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.025F, 0.04F), 1.1F), spawn.x, spawn.y, spawn.z, 42, 0.28D, 0.42D, 0.28D, 0.025D);
        p.serverLevel().sendParticles(ParticleTypes.CRIMSON_SPORE, spawn.x, spawn.y, spawn.z, 24, 0.35D, 0.45D, 0.35D, 0.02D);
        p.serverLevel().sendParticles(ParticleTypes.CRIT, spawn.x, spawn.y, spawn.z, 36, 0.22D, 0.38D, 0.22D, 0.16D);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.0F, 0.65F);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 0.55F);
        d.setMadnessBladeCooldownEnd(now + 1200L);
        ModNetwork.syncSelf(p);
        p.displayClientMessage(Component.literal("§4Меч Божьего безумия призван. Дождитесь материализации и подойдите, чтобы взять его. (20 урона)"), false);
    }

    // ---------- способности ----------

    public static void use(ServerPlayer p, Ability ab) {
        HealerData d = HealerData.get(p);
        if (!d.isHealer()) {
            p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.not_healer"), true);
            return;
        }
        boolean madnessMode = d.isMadnessModeActive();
        if (!d.isMarkVisible() && !madnessMode) {
            p.displayClientMessage(Component.literal("Cloak of the Cross активен. Сначала верните проявление силы клавишей K."), true);
            return;
        }
        int unlocked = d.getUnlockedCount(lvlDay(p));
        if (ab.ordinal() >= unlocked) {
            p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.day_locked", ab.unlockDay), true);
            return;
        }
        ServerLevel lvl = p.serverLevel();
        long now = lvl.getGameTime();
        if (now < d.getCooldownEnd(ab)) {
            p.displayClientMessage(Component.literal("Способность перезаряжается: " +
                    ((d.getCooldownEnd(ab) - now + 19) / 20) + " сек."), true);
            return;
        }

        // При 50% безумия шесть привычных клавиш переходят на отдельный набор
        // проклятых навыков. Обычные способности и их реализация сохранены ниже.
        boolean ok = madnessMode ? useMadnessAbility(p, d, lvl, ab) : switch (ab) {
            case HEAL -> heal(p, d, lvl);
            case HOLY_LIGHT -> holyLight(p, d, lvl);
            case BLESSING -> blessing(p, d, lvl);
            case CLEANSE -> cleanse(p, d, lvl);
            case FAITH_WARD -> faithWard(p, d, lvl);
            case LAST_PRAYER -> lastPrayer(p, d, lvl);
        };
        if (ok) {
            d.setCooldownEnd(ab, now + ab.cooldown);
            if (!madnessMode) d.addMadness(12);
            else d.addMadness(3);
            if (d.isMadnessActive()) {
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                p.displayClientMessage(Component.literal("§4Безумие креста овладевает вами! Уничтожьте 10 существ, чтобы очиститься."), true);
            }
            giveXp(p, d, 2);
            ModNetwork.syncSelf(p);
        }
    }

    /** Шесть альтернативных способностей, доступных с 50% безумия креста. */
    private static boolean useMadnessAbility(ServerPlayer p, HealerData d, ServerLevel lvl, Ability ab) {
        double radius = 6.0D + d.getLevel() * 0.35D;
        switch (ab) {
            case HEAL -> { // Кровавый договор: крадёт жизненную силу выбранной цели.
                LivingEntity target = rayTarget(p, 16);
                if (target == null || target == p || isAlly(target)) {
                    p.displayClientMessage(Component.literal("§cКровавому договору нужна враждебная цель в прицеле."), true);
                    return false;
                }
                float damage = 5.0F + d.getLevel();
                boolean damaged = target.hurt(p.damageSources().magic(), damage);
                if (!damaged) {
                    p.displayClientMessage(Component.literal("§cЦель неуязвима к проклятию."), true);
                    return false;
                }
                p.heal(Math.min(damage * 0.65F, p.getMaxHealth() - p.getHealth()));
                lvl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + 1, target.getZ(), 12, .35, .5, .35, .1);
                lvl.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1, p.getZ(), 18, .35, .5, .35, .04);
                lvl.playSound(null, p.blockPosition(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, .8F, .75F);
                p.displayClientMessage(Component.literal("§4Кровавый договор: жизненная сила присвоена."), true);
            }
            case HOLY_LIGHT -> { // Багровая эпидемия: массовое отравление.
                int affected = 0;
                for (LivingEntity e : enemies(p, radius)) {
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 180 + d.getLevel() * 20, 1));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0));
                    lvl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, e.getX(), e.getY() + 1, e.getZ(), 14, .35, .5, .35, .02);
                    affected++;
                }
                if (affected == 0) { p.displayClientMessage(Component.literal("§cРядом нет врагов для заражения."), true); return false; }
                ring(lvl, p.position(), radius * .65D, ParticleTypes.CRIMSON_SPORE, 72);
                lvl.playSound(null, p.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 1F, .65F);
                p.displayClientMessage(Component.literal("§4Багровая эпидемия поразила " + affected + " противников."), true);
            }
            case BLESSING -> { // Гнев мученика: сила и скорость самому лекарю.
                int duration = 240 + d.getLevel() * 30;
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, 2));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 1));
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration, 0));
                lvl.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 55, .65, .8, .65, .035);
                ring(lvl, p.position(), 2.2D, ParticleTypes.SOUL_FIRE_FLAME, 64);
                lvl.playSound(null, p.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, .75F, .8F);
                p.displayClientMessage(Component.literal("§4Гнев мученика: сила III и скорость II."), true);
            }
            case CLEANSE -> { // Чёрная язва: направленный проклятый импульс.
                LivingEntity target = rayTarget(p, 18);
                if (target == null || target == p || isAlly(target)) {
                    p.displayClientMessage(Component.literal("§cЧёрной язве нужна враждебная цель в прицеле."), true);
                    return false;
                }
                target.hurt(p.damageSources().magic(), 7.0F + d.getLevel() * 1.2F);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100 + d.getLevel() * 10, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
                lvl.sendParticles(ParticleTypes.SQUID_INK, target.getX(), target.getY() + 1, target.getZ(), 35, .4, .6, .4, .03);
                lvl.playSound(null, target.blockPosition(), SoundEvents.WITHER_SKELETON_HURT, SoundSource.PLAYERS, 1F, .7F);
                p.displayClientMessage(Component.literal("§4Чёрная язва: цель поражена проклятием."), true);
            }
            case FAITH_WARD -> { // Терновая корона: защита и отражающее проклятие.
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 1));
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 2));
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 240, 0));
                ring(lvl, p.position(), 2.0D, ParticleTypes.CRIMSON_SPORE, 64);
                lvl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 45, .8, .8, .8, .025);
                lvl.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1F, .55F);
                p.displayClientMessage(Component.literal("§4Терновая корона: ваша защита усилена."), true);
            }
            case LAST_PRAYER -> { // Последний приговор: взрывная волна урона и увядания.
                int hit = 0;
                for (LivingEntity e : enemies(p, 9.0D + d.getLevel() * .3D)) {
                    e.hurt(p.damageSources().magic(), 10.0F + d.getLevel() * 1.5F);
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                    hit++;
                }
                if (hit == 0) { p.displayClientMessage(Component.literal("§cПриговору некого настичь."), true); return false; }
                ring(lvl, p.position(), 3.0D, ParticleTypes.SOUL_FIRE_FLAME, 100);
                ring(lvl, p.position(), 6.0D, ParticleTypes.CRIMSON_SPORE, 120);
                lvl.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 1, p.getZ(), 8, 1.4, .6, 1.4, .02);
                lvl.playSound(null, p.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, .8F, .85F);
                p.displayClientMessage(Component.literal("§4Последний приговор обрушился на " + hit + " противников."), true);
            }
        }
        return true;
    }

    private static List<LivingEntity> enemies(ServerPlayer p, double radius) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius),
                e -> e.isAlive() && !e.isSpectator() && e != p && !isAlly(e)
                        && e.distanceToSqr(p) <= radius * radius);
    }

    /** V — Божье исцеление: цель в прицеле (или сам). */
    private static boolean heal(ServerPlayer p, HealerData d, ServerLevel lvl) {
        LivingEntity target = rayTarget(p, 14);
        if (target == null) target = p;
        if (target.getHealth() >= target.getMaxHealth()) {
            p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.target_healthy"), true);
            return false;
        }
        target.heal(6f + 2f * d.getLevel());
        lvl.sendParticles(ParticleTypes.HEART, target.getX(), target.getY() + target.getBbHeight() + 0.2, target.getZ(), 6, 0.3, 0.2, 0.3, 0.02);
        lvl.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + 1, target.getZ(), 20, 0.3, 0.6, 0.3, 0.04);
        ring(lvl, target.position(), 1.0, ParticleTypes.END_ROD, 36);
        lvl.sendParticles(ParticleTypes.WAX_ON, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 30, 0.35, 0.7, 0.35, 0.08);
        lvl.playSound(null, target.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.5f);
        giveXp(p, d, target == p ? 3 : 10);
        return true;
    }

    /** B — Священный свет: лечебная зона вокруг. */
    private static boolean holyLight(ServerPlayer p, HealerData d, ServerLevel lvl) {
        int helped = 0;
        for (LivingEntity e : allies(p, 6 + d.getLevel() * 0.5)) {
            boolean hurt = e.getHealth() < e.getMaxHealth();
            e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160 + 20 * d.getLevel(), 1));
            e.heal(2f);
            lvl.sendParticles(ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getY() + 1, e.getZ(), 6, 0.4, 0.5, 0.4, 0);
            if (hurt && e != p) helped++;
        }
        ring(lvl, p.position(), 3, ParticleTypes.END_ROD, 72);
        ring(lvl, p.position(), 5, ParticleTypes.WAX_ON, 96);
        lvl.sendParticles(ParticleTypes.GLOW, p.getX(), p.getY() + 1.0, p.getZ(), 50, 2.0, 1.0, 2.0, 0.02);
        lvl.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9f, 1.2f);
        giveXp(p, d, helped * 4);
        return true;
    }

    /** N — Благословение: временные бафы союзникам. */
    private static boolean blessing(ServerPlayer p, HealerData d, ServerLevel lvl) {
        int dur = 1200 + 200 * d.getLevel();
        int helped = 0;
        for (LivingEntity e : allies(p, 8)) {
            e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 0));
            e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, 0));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 0));
            lvl.sendParticles(ParticleTypes.WAX_ON, e.getX(), e.getY() + 1, e.getZ(), 12, 0.4, 0.6, 0.4, 0.1);
            if (e != p) helped++;
        }
        ring(lvl, p.position(), 2, ParticleTypes.END_ROD, 64);
        lvl.sendParticles(ParticleTypes.FIREWORK, p.getX(), p.getY() + 1, p.getZ(), 24, 0.8, 0.8, 0.8, 0.03);
        lvl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.0f);
        giveXp(p, d, 5 + helped * 3);
        return true;
    }

    /** Очищение: снимает вредные эффекты. */
    private static boolean cleanse(ServerPlayer p, HealerData d, ServerLevel lvl) {
        int cleaned = 0;
        for (LivingEntity e : allies(p, 5)) {
            List<MobEffect> bad = e.getActiveEffects().stream()
                    .map(MobEffectInstance::getEffect)
                    .filter(m -> m.getCategory() == MobEffectCategory.HARMFUL)
                    .toList();
            if (bad.isEmpty()) continue;
            bad.forEach(e::removeEffect);
            cleaned++;
            lvl.sendParticles(ParticleTypes.SPLASH, e.getX(), e.getY() + 1, e.getZ(), 25, 0.4, 0.6, 0.4, 0.1);
        }
        if (cleaned == 0) {
            p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.nothing_to_cleanse"), true);
            return false;
        }
        ring(lvl, p.position(), 2.5, ParticleTypes.SPLASH, 30);
        lvl.playSound(null, p.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 1f, 1.4f);
        giveXp(p, d, cleaned * 8);
        return true;
    }

    /** Защита веры: защитная аура. */
    private static boolean faithWard(ServerPlayer p, HealerData d, ServerLevel lvl) {
        for (LivingEntity e : allies(p, 8)) {
            e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 1));
            e.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
            lvl.sendParticles(ParticleTypes.ENCHANT, e.getX(), e.getY() + 1, e.getZ(), 25, 0.4, 0.8, 0.4, 0.3);
        }
        ring(lvl, p.position(), 4, ParticleTypes.TOTEM_OF_UNDYING, 64);
        ring(lvl, p.position(), 6, ParticleTypes.END_ROD, 80);
        lvl.sendParticles(ParticleTypes.GLOW, p.getX(), p.getY() + 1, p.getZ(), 45, 1.5, 1.2, 1.5, 0.03);
        lvl.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1f, 0.8f);
        giveXp(p, d, 8);
        return true;
    }

    /** Последняя молитва запускает отдельную сцену; эффект выполняется по этапам серверного тика. */
    private static boolean lastPrayer(ServerPlayer p, HealerData d, ServerLevel lvl) {
        if (d.isLastPrayerActive()) {
            p.displayClientMessage(Component.literal("Последняя молитва уже проводится."), true);
            return false;
        }
        d.startLastPrayer(lvl.getGameTime());
        p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 1, false, false, false));
        lvl.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5f, 0.65f);
        lvl.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 45, 0.6, 1.0, 0.6, 0.035);
        p.displayClientMessage(Component.literal("§6Вы начинаете Последнюю молитву..."), true);
        return true;
    }

    /** Серверная постановка мини-сцены по этапам: подготовка, колонны, круги, финальное чудо. */
    public static void tickLastPrayer(ServerPlayer p) {
        HealerData d = HealerData.get(p);
        if (!d.isLastPrayerActive()) return;
        ServerLevel lvl = p.serverLevel();
        long elapsed = lvl.getGameTime() - d.getLastPrayerStartTick();
        if (elapsed >= 20 && d.getLastPrayerStage() < 1) {
            d.setLastPrayerStage(1);
            for (int i = 0; i < 8; i++) {
                double a = Mth.TWO_PI * i / 8.0;
                double x = p.getX() + Math.cos(a) * 3.5;
                double z = p.getZ() + Math.sin(a) * 3.5;
                lvl.sendParticles(ParticleTypes.END_ROD, x, p.getY() + 1.0, z, 38, 0.08, 1.9, 0.08, 0.025);
                lvl.sendParticles(ParticleTypes.WAX_ON, x, p.getY() + 1.0, z, 18, 0.12, 1.1, 0.12, 0.015);
            }
            lvl.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.2f, 0.8f);
            p.displayClientMessage(Component.literal("§eЗолотые колонны света нисходят вокруг вас."), true);
        }
        if (elapsed >= 45 && d.getLastPrayerStage() < 2) {
            d.setLastPrayerStage(2);
            ring(lvl, p.position(), 2.5, ParticleTypes.END_ROD, 100);
            ring(lvl, p.position(), 5.0, ParticleTypes.WAX_ON, 140);
            ring(lvl, p.position(), 8.0, ParticleTypes.END_ROD, 180);
            lvl.sendParticles(ParticleTypes.GLOW, p.getX(), p.getY() + 0.2, p.getZ(), 90, 4.0, 0.2, 4.0, 0.01);
            lvl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.4f, 0.7f);
            p.displayClientMessage(Component.literal("§6Световые круги расходятся по земле..."), true);
        }
        if (elapsed >= 75 && d.getLastPrayerStage() < 3) {
            d.setLastPrayerStage(3);
            int saved = 0;
            for (LivingEntity e : allies(p, 14)) {
                if (e.getHealth() < e.getMaxHealth() * 0.5f) saved++;
                e.setHealth(e.getMaxHealth());
                List<MobEffect> bad = e.getActiveEffects().stream()
                        .map(MobEffectInstance::getEffect)
                        .filter(m -> m.getCategory() == MobEffectCategory.HARMFUL).toList();
                bad.forEach(e::removeEffect);
                e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 2));
                e.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 2));
                lvl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, e.getX(), e.getY() + 1, e.getZ(), 40, 0.5, 0.9, 0.5, 0.4);
            }
            ring(lvl, p.position(), 1.5, ParticleTypes.END_ROD, 100);
            ring(lvl, p.position(), 4.5, ParticleTypes.WAX_ON, 140);
            ring(lvl, p.position(), 9.0, ParticleTypes.END_ROD, 200);
            lvl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.2, p.getZ(), 150, 1.8, 2.0, 1.8, 0.45);
            lvl.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.6f, 0.8f);
            lvl.playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 0.85f);
            giveXp(p, d, 25 + saved * 15);
            d.stopLastPrayer();
            p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            p.displayClientMessage(Component.literal("§aПоследняя молитва завершена. Свет исцелил всех поблизости."), false);
            ModNetwork.syncSelf(p);
        }
    }

    private static long lvlDay(ServerPlayer p) { return p.serverLevel().getDayTime() / 24000L; }

    // ---------- помощники ----------

    private static void giveXp(ServerPlayer p, HealerData d, int amount) {
        if (amount > 0) {
            boolean levelUp = d.addXp(amount);
            ModNetwork.syncSelf(p);
            if (levelUp) {
                p.displayClientMessage(Component.translatable("msg.lekar_bozhiy.level_up", d.getLevel()), false);
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 1f);
            } else {
                p.displayClientMessage(Component.literal("Опыт лекаря: " + d.getXp() + "/" + d.xpForNext()), true);
            }
        }
    }

    private static LivingEntity rayTarget(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getViewVector(1f);
        Vec3 end = eye.add(look.scale(range));
        AABB box = p.getBoundingBox().expandTowards(look.scale(range)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.serverLevel(), p, eye, end, box,
                e -> e instanceof LivingEntity && !e.isSpectator() && e.isPickable());
        return hit != null && hit.getEntity() instanceof LivingEntity le ? le : null;
    }

    private static List<LivingEntity> allies(ServerPlayer p, double r) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r),
                e -> e.isAlive() && !e.isSpectator() && isAlly(e) && e.distanceToSqr(p) <= r * r);
    }

    private static boolean isAlly(LivingEntity e) {
        return e instanceof Player || e instanceof AbstractVillager || e instanceof IronGolem
                || (e instanceof TamableAnimal t && t.isTame());
    }

    private static void ring(ServerLevel lvl, Vec3 c, double r, ParticleOptions type, int n) {
        for (int i = 0; i < n; i++) {
            double a = Mth.TWO_PI * i / n;
            lvl.sendParticles(type, c.x + Math.cos(a) * r, c.y + 0.1, c.z + Math.sin(a) * r, 1, 0, 0.08, 0, 0.01);
        }
    }
}
