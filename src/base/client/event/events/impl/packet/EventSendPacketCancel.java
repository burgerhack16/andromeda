package base.client.event.events.impl.packet;

import base.client.event.events.Cancellable;
import net.minecraft.network.packet.Packet;

public class EventSendPacketCancel extends Cancellable {
    public int permissionidstate = 0;
    public Packet<?> packet;

    public int getPermissionidstate() {
        return this.permissionidstate;
    }

    public void setPermissionidstate(int permissionidstate) {
        this.permissionidstate = permissionidstate;
    }

    public EventSendPacketCancel(Packet<?> packet, int permissionidstate) {
        this.packet = packet;
        this.permissionidstate = permissionidstate;
    }

    public Packet<?> getPacket() {
        return this.packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }
}
