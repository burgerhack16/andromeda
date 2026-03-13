package base.client.helpers.impl.packet;

import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.helpers.Helper;
import java.util.ArrayDeque;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;

public class FlagHelper {
    public FlagHelper() {
    }

    public static class Flags implements Helper {
        ArrayDeque<FlagHelper.SkippedFlag> flags = new ArrayDeque<>();

        public Flags() {
        }

        public ArrayDeque<FlagHelper.SkippedFlag> getFlags() {
            return this.flags;
        }

        @EventTarget
        public void onReceivePacket(EventReceivePacketPre event) {
            if (event.getPacket() instanceof GameJoinS2CPacket) {
                GameJoinS2CPacket sjp = (GameJoinS2CPacket)event.getPacket();
                this.flags.clear();
            }
        }
    }

    public static class SkippedFlag implements Helper {
        double PosX = 0.0;
        double PosY = 0.0;
        double PosZ = 0.0;
        int tpid = 0;
        boolean breakifbadpos = true;
        boolean breakifbadteleport = true;

        public SkippedFlag(double posx, double posy, double posz, int tpid, boolean bibp, boolean bibt) {
            this.PosX = posx;
            this.PosY = posy;
            this.PosZ = posz;
            this.tpid = tpid;
            this.breakifbadpos = bibp;
            this.breakifbadteleport = bibt;
        }

        public SkippedFlag(double posx, double posy, double posz, int tpid) {
            this.PosX = posx;
            this.PosY = posy;
            this.PosZ = posz;
            this.tpid = tpid;
        }

        public boolean isBreakifbadpos() {
            return this.breakifbadpos;
        }

        public boolean isBreakifbadteleport() {
            return this.breakifbadteleport;
        }

        public double getPosX() {
            return this.PosX;
        }

        public double getPosY() {
            return this.PosY;
        }

        public double getPosZ() {
            return this.PosZ;
        }

        public int getTpid() {
            return this.tpid;
        }
    }
}
