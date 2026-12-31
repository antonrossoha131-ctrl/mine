package com.example.mechmod.client;

import com.example.mechmod.MechEntity;
import com.example.mechmod.MechMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MechRenderer extends MobRenderer<MechEntity, MechModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(MechMod.MODID, "textures/entity/mech.png");

    public MechRenderer(EntityRendererProvider.Context context) {
        super(context, new MechModel(context.bakeLayer(MechModel.LAYER)), 1.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(MechEntity mech) {
        return TEXTURE;
    }
}
