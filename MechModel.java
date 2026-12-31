package com.example.mechmod.client;

import com.example.mechmod.MechEntity;
import com.example.mechmod.MechMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class MechModel extends EntityModel<MechEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(MechMod.MODID, "mech"), "main");

    private final ModelPart root, head, leftArm, rightArm, leftLeg, rightLeg;

    public MechModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        leftArm = root.getChild("left_arm");
        rightArm = root.getChild("right_arm");
        leftLeg = root.getChild("left_leg");
        rightLeg = root.getChild("right_leg");
    }

    // 16 пикселей = 1 блок, земля находится на y = 24
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-16, -104, -10, 32, 64, 20), PartPose.ZERO);
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-12, -136, -12, 24, 32, 24)
                .texOffs(120, 96).addBox(-8, -126, -13, 16, 6, 1), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(72, 96).addBox(-8, -4, -4, 8, 64, 8), PartPose.offset(-16, -100, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(72, 96).mirror().addBox(0, -4, -4, 8, 64, 8), PartPose.offset(16, -100, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-8, 0, -8, 16, 64, 16), PartPose.offset(-10, -40, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 96).mirror().addBox(-8, 0, -8, 16, 64, 16), PartPose.offset(10, -40, 0));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(MechEntity mech, float swing, float amount, float age, float yaw, float pitch) {
        float step = Mth.cos(swing * 0.3F) * 0.7F * amount;
        rightLeg.xRot = step;
        leftLeg.xRot = -step;
        rightArm.xRot = -step * 0.6F;
        leftArm.xRot = step * 0.6F;

        if (mech.punchTicks > 0) {
            float punch = Mth.sin(mech.punchTicks / 10.0F * Mth.PI);
            rightArm.xRot = leftArm.xRot = -1.8F * punch;
        }

        // от первого лица голова не должна закрывать обзор пилоту
        Minecraft mc = Minecraft.getInstance();
        head.visible = !(mc.player != null && mc.player.getVehicle() == mech
                && mc.options.getCameraType().isFirstPerson());
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float r, float g, float b, float a) {
        root.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
