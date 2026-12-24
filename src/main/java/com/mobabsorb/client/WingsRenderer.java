package com.mobabsorb.client;

import com.mobabsorb.MobAbsorb;
import com.mobabsorb.WingsState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Крылья дракона Края (уменьшенные): модель собрана по модели дракона, текстура берётся у дракона. */
final class WingsRenderer {

    static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(MobAbsorb.MODID, "wings"), "main");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/enderdragon/dragon.png");

    /** Масштаб: настоящее крыло дракона в несколько раз больше. */
    private static final float SCALE = 0.15F;

    private static ModelPart root;

    private WingsRenderer() {
    }

    static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        PartDefinition left = rootDef.addOrReplaceChild("left_wing",
                CubeListBuilder.create().mirror()
                        .texOffs(112, 88).addBox(0.0F, -4.0F, -4.0F, 56.0F, 8.0F, 8.0F)
                        .texOffs(-56, 88).addBox(0.0F, 0.0F, 2.0F, 56.0F, 0.0F, 56.0F),
                PartPose.offset(4.0F, 0.0F, 0.0F));
        left.addOrReplaceChild("left_wing_tip",
                CubeListBuilder.create().mirror()
                        .texOffs(112, 136).addBox(0.0F, -2.0F, -2.0F, 56.0F, 4.0F, 4.0F)
                        .texOffs(-56, 144).addBox(0.0F, 0.0F, 2.0F, 56.0F, 0.0F, 56.0F),
                PartPose.offset(56.0F, 0.0F, 0.0F));

        PartDefinition right = rootDef.addOrReplaceChild("right_wing",
                CubeListBuilder.create()
                        .texOffs(112, 88).addBox(-56.0F, -4.0F, -4.0F, 56.0F, 8.0F, 8.0F)
                        .texOffs(-56, 88).addBox(-56.0F, 0.0F, 2.0F, 56.0F, 0.0F, 56.0F),
                PartPose.offset(-4.0F, 0.0F, 0.0F));
        right.addOrReplaceChild("right_wing_tip",
                CubeListBuilder.create()
                        .texOffs(112, 136).addBox(-56.0F, -2.0F, -2.0F, 56.0F, 4.0F, 4.0F)
                        .texOffs(-56, 144).addBox(-56.0F, 0.0F, 2.0F, 56.0F, 0.0F, 56.0F),
                PartPose.offset(-56.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    static boolean isGliding(Player p) {
        Minecraft mc = Minecraft.getInstance();
        if (p == mc.player) {
            return WingsClient.gliding;
        }
        return WingsState.GLIDING.contains(p.getUUID());
    }

    /**
     * Рисует крылья в пространстве модели (ось Y вниз, спина в сторону +Z), как слои одежды.
     * Начало координат: между лопатками.
     */
    static void draw(PoseStack pose, MultiBufferSource buffers, int light, float time, boolean gliding, float scale) {
        if (root == null) {
            root = Minecraft.getInstance().getEntityModels().bakeLayer(LAYER);
        }
        ModelPart lw = root.getChild("left_wing");
        ModelPart rw = root.getChild("right_wing");
        ModelPart lt = lw.getChild("left_wing_tip");
        ModelPart rt = rw.getChild("right_wing_tip");

        if (gliding) {
            float flap = Mth.sin(time * 0.3F) * 0.10F;
            lw.yRot = 0.0F;
            rw.yRot = 0.0F;
            lw.zRot = -0.05F - flap;
            rw.zRot = 0.05F + flap;
            lt.zRot = -flap * 1.5F;
            rt.zRot = flap * 1.5F;
        } else {
            // Сложены: подняты вверх и назад, кончики опущены
            float breathe = Mth.sin(time * 0.1F) * 0.06F;
            lw.yRot = -0.35F;
            rw.yRot = 0.35F;
            lw.zRot = -1.15F - breathe;
            rw.zRot = 1.15F + breathe;
            lt.zRot = 0.7F;
            rt.zRot = -0.7F;
        }

        pose.pushPose();
        pose.scale(scale, scale, scale);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        lw.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        rw.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Для превращённого игрока: рисуем в мировом пространстве объекта (Y вверх), спина по -Z от направления тела. */
    static void drawOnMorph(PoseStack pose, MultiBufferSource buffers, int light, Player p, float partial,
                            float height, float width) {
        float yaw = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot);
        float scale = SCALE * Mth.clamp(height / 1.8F, 0.5F, 2.5F);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.translate(0.0D, height * 0.7D, -(width * 0.5D + 0.05D));
        pose.scale(1.0F, -1.0F, -1.0F);
        draw(pose, buffers, light, p.tickCount + partial, isGliding(p), scale);
        pose.popPose();
    }

    static float scale() {
        return SCALE;
    }
}
