package com.example.mechmod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class MechItem extends Item {
    public MechItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        MechEntity mech = MechMod.MECH.get().create(level);
        if (mech == null) return InteractionResult.FAIL;

        float yaw = context.getRotation();
        mech.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        mech.yBodyRot = mech.yHeadRot = yaw;

        if (!level.noCollision(mech)) {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                        Component.translatable("message.mechmod.no_space"), true);
            }
            return InteractionResult.FAIL;
        }
        level.addFreshEntity(mech);
        context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
