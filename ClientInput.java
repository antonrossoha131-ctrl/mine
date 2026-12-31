package com.example.mechmod.client;

import com.example.mechmod.MechEntity;
import com.example.mechmod.MechMod;
import com.example.mechmod.PunchPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MechMod.MODID, value = Dist.CLIENT)
public class ClientInput {
    @SubscribeEvent
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.isAttack() && mc.player != null && mc.player.getVehicle() instanceof MechEntity) {
            event.setCanceled(true);
            event.setSwingHand(false);
            MechMod.NETWORK.sendToServer(new PunchPacket());
        }
    }
}
