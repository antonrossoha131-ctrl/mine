package com.example.mechmod;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class PunchPacket {
    public static void encode(PunchPacket packet, FriendlyByteBuf buf) {}

    public static PunchPacket decode(FriendlyByteBuf buf) {
        return new PunchPacket();
    }

    public static void handle(PunchPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.getVehicle() instanceof MechEntity mech
                    && mech.getControllingPassenger() == player) {
                mech.punch(player);
            }
        });
        context.setPacketHandled(true);
    }
}
