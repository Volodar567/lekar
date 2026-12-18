package ru.lekar.bozhiy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.lekar.bozhiy.LekarMod;
import ru.lekar.bozhiy.ability.Ability;
import ru.lekar.bozhiy.ability.HealerService;
import ru.lekar.bozhiy.client.ClientState;
import ru.lekar.bozhiy.data.HealerData;

import java.util.function.Supplier;

public class ModNetwork {
    private static final String PROTO = "1";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(LekarMod.MODID, "main"), () -> PROTO, PROTO::equals, PROTO::equals);

    public static void register() {
        int id = 0;
        CH.registerMessage(id++, UseAbility.class, UseAbility::encode, UseAbility::decode, UseAbility::handle);
        CH.registerMessage(id++, SyncSelf.class, SyncSelf::encode, SyncSelf::decode, SyncSelf::handle);
        CH.registerMessage(id++, SyncPublic.class, SyncPublic::encode, SyncPublic::decode, SyncPublic::handle);
        CH.registerMessage(id++, ToggleMark.class, ToggleMark::encode, ToggleMark::decode, ToggleMark::handle);
        CH.registerMessage(id++, SummonMadnessBlade.class, SummonMadnessBlade::encode, SummonMadnessBlade::decode, SummonMadnessBlade::handle);
    }

    public static void syncSelf(ServerPlayer p) {
        HealerData d = HealerData.get(p);
        CH.send(PacketDistributor.PLAYER.with(() -> p),
                new SyncSelf(d.isHealer(), d.isMarkVisible(), d.getLevel(), d.getXp(), d.getMadness(), d.getMadnessKills(), d.getUnlockedCount(p.serverLevel().getDayTime() / 24000L), d.cooldownCopy()));
    }

    public static void syncPublic(ServerPlayer p, boolean animate) {
        CH.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p),
                new SyncPublic(p.getId(), HealerData.get(p).isHealer(), HealerData.get(p).isMarkVisible(), animate));
    }

    public static void syncAll(ServerPlayer p, boolean animate) {
        syncSelf(p);
        syncPublic(p, animate);
    }

    // ---- клиент -> сервер: нажата способность ----
    public static class UseAbility {
        final int index;
        public UseAbility(int index) { this.index = index; }
        static void encode(UseAbility m, FriendlyByteBuf b) { b.writeVarInt(m.index); }
        static UseAbility decode(FriendlyByteBuf b) { return new UseAbility(b.readVarInt()); }
        static void handle(UseAbility m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> {
                ServerPlayer sp = c.getSender();
                Ability[] all = Ability.values();
                if (sp != null && m.index >= 0 && m.index < all.length) HealerService.use(sp, all[m.index]);
            });
            c.setPacketHandled(true);
        }
    }

    // ---- клиент -> сервер: показать/скрыть крест и глаза ----
    public static class ToggleMark {
        static void encode(ToggleMark m, FriendlyByteBuf b) {}
        static ToggleMark decode(FriendlyByteBuf b) { return new ToggleMark(); }
        static void handle(ToggleMark m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> {
                ServerPlayer p = c.getSender();
                if (p == null) return;
                HealerData d = HealerData.get(p);
                if (!d.isHealer()) return;
                d.setMarkVisible(!d.isMarkVisible());
                syncSelf(p);
                syncPublic(p, true);
                p.displayClientMessage(Component.translatable(
                        d.isMarkVisible() ? "msg.lekar_bozhiy.mark_shown" : "msg.lekar_bozhiy.mark_hidden"), true);
            });
            c.setPacketHandled(true);
        }
    }


    /** Клиентский запрос призыва меча; все проверки и создание предмета выполняет сервер. */
    public static class SummonMadnessBlade {
        static void encode(SummonMadnessBlade m, FriendlyByteBuf b) {}
        static SummonMadnessBlade decode(FriendlyByteBuf b) { return new SummonMadnessBlade(); }
        static void handle(SummonMadnessBlade m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> {
                ServerPlayer p = c.getSender();
                if (p != null) HealerService.summonMadnessBlade(p);
            });
            c.setPacketHandled(true);
        }
    }

    // ---- сервер -> игроку: его уровень, опыт, перезарядки ----
    public static class SyncSelf {
        final boolean healer; final boolean markVisible; final int level; final int xp;
        final int madness; final int madnessKills; final int unlocked; final long[] cd;
        public SyncSelf(boolean healer, boolean markVisible, int level, int xp, int madness, int madnessKills, int unlocked, long[] cd) {
            this.healer = healer; this.markVisible = markVisible; this.level = level; this.xp = xp;
            this.madness = madness; this.madnessKills = madnessKills; this.unlocked = unlocked; this.cd = cd;
        }
        static void encode(SyncSelf m, FriendlyByteBuf b) {
            b.writeBoolean(m.healer); b.writeBoolean(m.markVisible); b.writeVarInt(m.level); b.writeVarInt(m.xp);
            b.writeVarInt(m.madness); b.writeVarInt(m.madnessKills); b.writeVarInt(m.unlocked);
            b.writeVarInt(m.cd.length);
            for (long v : m.cd) b.writeLong(v);
        }
        static SyncSelf decode(FriendlyByteBuf b) {
            boolean h = b.readBoolean(); boolean v = b.readBoolean(); int l = b.readVarInt(); int x = b.readVarInt();
            int madness = b.readVarInt(); int kills = b.readVarInt(); int u = b.readVarInt();
            int size = b.readVarInt();
            if (size < 0 || size > Ability.values().length) throw new IllegalArgumentException("Invalid cooldown array size");
            long[] cd = new long[size];
            for (int i = 0; i < cd.length; i++) cd[i] = b.readLong();
            return new SyncSelf(h, v, l, x, madness, kills, u, cd);
        }
        static void handle(SyncSelf m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientState.applySelf(m.healer, m.markVisible, m.level, m.xp, m.madness, m.madnessKills, m.unlocked, m.cd)));
            c.setPacketHandled(true);
        }
    }

    // ---- сервер -> всем рядом: у игрока есть крест ----
    public static class SyncPublic {
        final int entityId; final boolean healer; final boolean markVisible; final boolean animate;
        public SyncPublic(int entityId, boolean healer, boolean markVisible, boolean animate) {
            this.entityId = entityId; this.healer = healer; this.markVisible = markVisible; this.animate = animate;
        }
        static void encode(SyncPublic m, FriendlyByteBuf b) {
            b.writeVarInt(m.entityId); b.writeBoolean(m.healer); b.writeBoolean(m.markVisible); b.writeBoolean(m.animate);
        }
        static SyncPublic decode(FriendlyByteBuf b) {
            return new SyncPublic(b.readVarInt(), b.readBoolean(), b.readBoolean(), b.readBoolean());
        }
        static void handle(SyncPublic m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context c = s.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientState.applyPublic(m.entityId, m.healer, m.markVisible, m.animate)));
            c.setPacketHandled(true);
        }
    }
}
