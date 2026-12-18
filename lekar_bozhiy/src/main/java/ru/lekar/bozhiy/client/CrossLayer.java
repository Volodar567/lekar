package ru.lekar.bozhiy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import ru.lekar.bozhiy.LekarMod;

/** Светящийся крест на лбу: отдельный слой модели игрока. */
public class CrossLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation CROSS = new ResourceLocation(LekarMod.MODID, "textures/entity/cross.png");
    private static final ResourceLocation HALO = new ResourceLocation(LekarMod.MODID, "textures/entity/halo.png");
    private static final ResourceLocation EYES = new ResourceLocation(LekarMod.MODID, "textures/entity/eyes.png");
    private static final ResourceLocation SHIELD = new ResourceLocation(LekarMod.MODID, "textures/entity/shield.png");
    private static final float PX = 1f / 16f;

    public CrossLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p,
                       float limbSwing, float limbSwingAmount, float partial, float age,
                       float netHeadYaw, float headPitch) {
        if (p.isInvisible() || !ClientState.isHealer(p.getId())) return;

        float markAlpha = ClientState.markAlpha(p.getId(), p.level().getGameTime(), partial);
        if (markAlpha > 0.005f) {
            float scale = 0.78f;
            boolean helmet = !p.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
            float z = (helmet ? -5.4f : -4.75f) * PX;
            float cy = -6.3f * PX;

            ps.pushPose();
            getParentModel().head.translateAndRotate(ps);
            quadRect(ps, buf.getBuffer(RenderType.entityTranslucentEmissive(CROSS)),
                    0f, cy, z, 2.25f * PX * scale, 2.95f * PX * scale, 1f, markAlpha);
            quadRect(ps, buf.getBuffer(RenderType.entityTranslucentEmissive(EYES)),
                    0f, -2.05f * PX, z, 4.05f * PX, 1.58f * PX, 1f, markAlpha);
            ps.popPose();
        }

        // Шесть отдельных парящих щитов. Серверные эффекты сопротивления и
        // поглощения задают реальную защиту, а этот слой отвечает только за 3D-вид.
        MobEffectInstance resistance = p.getEffect(MobEffects.DAMAGE_RESISTANCE);
        MobEffectInstance absorption = p.getEffect(MobEffects.ABSORPTION);
        if (resistance != null && absorption != null) {
            int remaining = Math.min(resistance.getDuration(), absorption.getDuration());
            float fadeIn = Mth.clamp((400f - remaining) / 18f, 0f, 1f);
            float fadeOut = Mth.clamp(remaining / 28f, 0f, 1f);
            float shieldAlpha = Math.min(fadeIn, fadeOut);
            if (shieldAlpha > 0.01f) {
                ps.pushPose();
                getParentModel().body.translateAndRotate(ps);
                float orbit = age * 2.0f;
                VertexConsumer shieldBuffer = buf.getBuffer(RenderType.entityTranslucentEmissive(SHIELD));
                for (int i = 0; i < 6; i++) {
                    float angle = orbit + i * 60f;
                    float bob = Mth.sin(age * 0.12f + i * 1.7f) * 0.045f;
                    ps.pushPose();
                    ps.mulPose(Axis.YP.rotationDegrees(angle));
                    ps.translate(0f, -0.12f + bob, -0.78f);
                    // Передняя и задняя стороны не дают щиту пропадать при вращении камеры.
                    quadRect(ps, shieldBuffer, 0f, 0f, 0f, 0.19f, 0.27f, 1f, shieldAlpha);
                    ps.mulPose(Axis.YP.rotationDegrees(180f));
                    quadRect(ps, shieldBuffer, 0f, 0f, 0.001f, 0.19f, 0.27f, 1f, shieldAlpha);
                    ps.popPose();
                }
                ps.popPose();
            }
        }
    }

    private static void quadRect(PoseStack ps, VertexConsumer vc, float cx, float cy, float z,
                                 float halfW, float halfH, float brightness, float alpha) {
        PoseStack.Pose pose = ps.last();
        Matrix4f m = pose.pose();
        Matrix3f n = pose.normal();
        v(vc, m, n, cx - halfW, cy - halfH, z, 0f, 0f, brightness, brightness, brightness, alpha);
        v(vc, m, n, cx - halfW, cy + halfH, z, 0f, 1f, brightness, brightness, brightness, alpha);
        v(vc, m, n, cx + halfW, cy + halfH, z, 1f, 1f, brightness, brightness, brightness, alpha);
        v(vc, m, n, cx + halfW, cy - halfH, z, 1f, 0f, brightness, brightness, brightness, alpha);
    }

    private static void quad(PoseStack ps, VertexConsumer vc, float cx, float cy, float z, float h,
                             float r, float g, float b, float a) {
        PoseStack.Pose pose = ps.last();
        Matrix4f m = pose.pose();
        Matrix3f n = pose.normal();
        v(vc, m, n, cx - h, cy - h, z, 0f, 0f, r, g, b, a);
        v(vc, m, n, cx - h, cy + h, z, 0f, 1f, r, g, b, a);
        v(vc, m, n, cx + h, cy + h, z, 1f, 1f, r, g, b, a);
        v(vc, m, n, cx + h, cy - h, z, 1f, 0f, r, g, b, a);
    }

    private static void v(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float z,
                          float u, float v, float r, float g, float b, float a) {
        vc.vertex(m, x, y, z).color(r, g, b, a).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(n, 0f, 0f, -1f).endVertex();
    }
}
