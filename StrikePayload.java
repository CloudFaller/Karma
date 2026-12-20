package com.strikecannon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StrikePayload(int mode, double x, double y, double z, int count, int radius, int height) implements CustomPayload {
    public static final Id<StrikePayload> ID = new Id<>(Identifier.of("strikecannon", "strike"));
    public static final PacketCodec<RegistryByteBuf, StrikePayload> CODEC = PacketCodec.of(
        (p, buf) -> {
            buf.writeVarInt(p.mode); buf.writeDouble(p.x); buf.writeDouble(p.y); buf.writeDouble(p.z);
            buf.writeVarInt(p.count); buf.writeVarInt(p.radius); buf.writeVarInt(p.height);
        },
        buf -> new StrikePayload(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt())
    );
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
