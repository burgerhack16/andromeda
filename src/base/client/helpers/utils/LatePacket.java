package base.client.helpers.utils;

import net.minecraft.network.packet.Packet;

public class LatePacket {
    public long RequiredMs = 0L;
    public Packet<?> packet = null;

    public long getRequiredMs() {
        return this.RequiredMs;
    }

    public void setRequiredMs(long requiredMs) {
        this.RequiredMs = requiredMs;
    }

    public Packet<?> getPacket() {
        return this.packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public LatePacket(Packet<?> packet2, long requiredMs2) {
        this.packet = packet2;
        this.RequiredMs = requiredMs2;
    }
}
