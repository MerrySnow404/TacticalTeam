package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.server.ReconDrone;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

final class DroneRenderer extends EntityRenderer<ReconDrone> {
    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("tacticalteam", "textures/entity/recon_drone.png");
    private final ModelPart body;
    private final ModelPart[] blades = new ModelPart[4];

    DroneRenderer(EntityRendererProvider.Context context) {
        super(context);
        body = buildModel();
        for (int i = 0; i < 4; i++) blades[i] = body.getChild("arm" + i).getChild("rotor");
    }

    static ModelPart buildModel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -1, -3, 4, 2, 6)
                .texOffs(0, 8).addBox(-1.5F, 1, -2, 3, 1, 4)
                .texOffs(16, 8).addBox(-1, -2, 2, 2, 2, 2)
                .texOffs(24, 8).addBox(-0.5F, -1.5F, 4, 1, 1, 0.2F), PartPose.ZERO);
        for (int i = 0; i < 4; i++) {
            PartDefinition arm = root.addOrReplaceChild("arm" + i, CubeListBuilder.create()
                    .texOffs(0, 16).addBox(-0.5F, 0, 0, 1, 1, 6)
                    .texOffs(16, 16).addBox(-1, -0.5F, 4.5F, 2, 2, 2)
                    .texOffs(i == 0 || i == 3 ? 24 : 28, 16).addBox(-0.5F, -1, 5, 1, 1, 1),
                    PartPose.rotation(0, (float) ((i + 0.5) * Math.PI / 2), 0));
            arm.addOrReplaceChild("rotor", CubeListBuilder.create().texOffs(0, 24)
                    .addBox(-3, 0, -0.5F, 6, 0.3F, 1), PartPose.offset(0, 1.6F, 5.5F));
        }
        return LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    @Override public void render(ReconDrone drone, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (DroneView.camera() == drone) return;
        pose.pushPose();
        pose.translate(0, drone.getEyeHeight(), 0);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        for (int i = 0; i < 4; i++) blades[i].yRot = (drone.tickCount + partial) * (i % 2 == 0 ? 1.4F : -1.4F);
        body.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(drone, yaw, partial, pose, buffers, light);
    }

    @Override public ResourceLocation getTextureLocation(ReconDrone drone) { return TEXTURE; }
}
