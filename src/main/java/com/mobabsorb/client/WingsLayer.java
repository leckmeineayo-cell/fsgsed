package com.mobabsorb.client;

import com.mobabsorb.WingsState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/** Слой с крыльями на обычной модели игрока (попадает в наклон тела при планировании). */
final class WingsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    WingsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partial, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (!WingsState.ACTIVE.contains(player.getUUID()) || player.isInvisible()) {
            return;
        }
        pose.pushPose();
        pose.translate(0.0F, 0.1F, 0.16F);
        WingsRenderer.draw(pose, buffers, light, player.tickCount + partial,
                WingsRenderer.isGliding(player), WingsRenderer.scale());
        pose.popPose();
    }
}
