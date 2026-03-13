package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.TeleportBack;
import base.client.feature.impl.movement.glides.MatrixDamageGlide;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.LatePacket;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import java.util.ArrayDeque;
import net.minecraft.block.Block;
import net.minecraft.network.packet.Packet;

public class Glide extends Module {
    public TimerHelper flyTimer = new TimerHelper();
    public static ArrayDeque<Packet> BlinkPackets = new ArrayDeque<>();
    ArrayDeque<LatePacket> SavedFlagPackets = new ArrayDeque<>();
    boolean shouddelay = false;
    ArrayDeque<Packet> ServerPackets = new ArrayDeque<>();
    public static ModeSetting Mode;
    public static ModeSetting MMode;
    public static int groundstate = 0;
    public static int index1 = 0;
    public static int index2 = 0;
    public static int index3 = 0;
    public static int index4 = 0;
    public static int index5 = 0;
    public static int index6 = 0;
    public static int index7 = 0;
    public static boolean jumping;
    double indexd6 = 0.0;
    double indexd7 = 0.0;
    int flydelay = 0;
    int flytype = 0;
    double lasttpposX = 0.0;
    double lasttpposY = 0.0;
    double lasttpposZ = 0.0;
    int boostTick;
    int flagskip;
    int stage;
    double startposY = 0.0;
    public static BooleanSetting Ver188MM;

    public Glide() {
        super(
            "Glide",
            "\u041c\u0435\u0434\u043b\u0435\u043d\u043d\u043e\u0435 \u0437\u0430\u043c\u0435\u0434\u043b\u0435\u043d\u0438\u0435 \u043f\u0440\u0438 \u043f\u0430\u0434\u0435\u043d\u0438\u0438",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix");
        MMode = new ModeSetting("Matrix Mode", "Damage", () -> Mode.getCurrentMode().equals("Matrix"), "Damage");
        Ver188MM = new BooleanSetting("1.8.8", false, () -> MMode.isVisible() && MMode.getCurrentMode().equals("Damage"));
        this.addSettings(new Setting[]{Mode, MMode, Ver188MM});
    }

    @Override
    public void onEnable() {
        jumping = true;
        this.boostTick = 0;
        groundstate = 0;
        this.flagskip = 0;
        this.stage = 0;
        this.shouddelay = false;
        this.ServerPackets.clear();
        this.SavedFlagPackets.clear();
        BlinkPackets.clear();
        this.flyTimer.reset();
        Block prevblock = null;
        index1 = 0;
        index2 = 0;
        index3 = 0;
        index4 = 0;
        index5 = 0;
        index6 = 0;
        index7 = 0;
        this.indexd6 = 0.0;
        this.indexd7 = 0.0;
        this.flydelay = 0;
        this.flytype = 0;
        this.lasttpposX = 0.0;
        this.lasttpposY = 0.0;
        this.lasttpposZ = 0.0;
        this.startposY = mc.player.getY();
        String var2 = Mode.getCurrentMode();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case -1997372447:
                if (var2.equals("Matrix")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                        String var4 = MMode.getCurrentMode();
                        byte var5 = -1;
                        switch (var4.hashCode()) {
                            case -1652746917:
                                if (var4.equals("BasicHop")) {
                                    var5 = 0;
                                }
                            default:
                                switch (var5) {
                                    case 0:
                                }
                        }
                    default:
                        super.onEnable();
                }
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            TimerUtil.setTimerspeed(1.0F);
        }

        PacketHelper.Values pc = Client.instance.packet;

        while (BlinkPackets.size() > 0) {
            PacketHelper.Values.sendPacket(BlinkPackets.pollFirst(), 10, true);
        }

        BlinkPackets.clear();
        super.onDisable();
    }

    @EventTarget
    public void onTick(EventTick e) {
        if (groundstate == 1) {
            mc.player.setOnGround(false);
            groundstate = 0;
        } else if (groundstate == 2) {
            mc.player.setOnGround(true);
            groundstate = 0;
        }
    }

    @EventTarget
    public void onPostUpdate(EventPostMotion e) {
        if (!MoveUtil.isFreezing) {
            ;
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            xt = 0.0;
            zt = 0.0;
        }

        PacketHelper.Values pc = Client.instance.packet;
        if (!MoveUtil.isFreezing) {
            String var9 = Mode.getCurrentMode();
            byte var10 = -1;
            switch (var9.hashCode()) {
                case -1997372447:
                    if (var9.equals("Matrix")) {
                        var10 = 0;
                    }
                default:
                    switch (var10) {
                        case 0:
                            if (Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState()) {
                                return;
                            } else {
                                String var11 = MMode.getCurrentMode();
                                byte var12 = -1;
                                switch (var11.hashCode()) {
                                    case 2039707535:
                                        if (var11.equals("Damage")) {
                                            var12 = 0;
                                        }
                                    default:
                                        switch (var12) {
                                            case 0:
                                                e = MatrixDamageGlide.onEventPreMotion(e);
                                        }
                                }
                            }
                    }
            }
        }
    }

    @EventTarget
    public void eom(EventOnMovePost e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (!MoveUtil.isFreezing) {
            double yawt = Math.toRadians((double)mc.player.getYaw());
            yawt = Math.toRadians((double)MoveUtil.getdir());
            double xt = -Math.sin(yawt);
            double zt = Math.cos(yawt);
            if (MoveUtil.getdir() == -1.0F) {
                xt = 0.0;
                zt = 0.0;
            }

            String var9 = Mode.getCurrentMode();
            byte var10 = -1;
            switch (var9.hashCode()) {
                case -1997372447:
                    if (var9.equals("Matrix")) {
                        var10 = 0;
                    }
                default:
                    switch (var10) {
                        case 0:
                            if (Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState()) {
                                return;
                            } else {
                                String var11 = MMode.getCurrentMode();
                                byte var12 = -1;
                                switch (var11.hashCode()) {
                                    case 2039707535:
                                        if (var11.equals("Damage")) {
                                            var12 = 0;
                                        }
                                    default:
                                        switch (var12) {
                                            case 0:
                                                MatrixDamageGlide.onEventOnMovePost(xt, zt);
                                        }
                                }
                            }
                    }
            }
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketBlink e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost e) {
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPre e) {
        String var2 = Mode.getCurrentMode();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case -1997372447:
                if (var2.equals("Matrix")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                        String var4 = MMode.getCurrentMode();
                        byte var5 = -1;
                        switch (var4.hashCode()) {
                            case -1501367738:
                                if (var4.equals("OldFastHop")) {
                                    var5 = 0;
                                }
                            default:
                                switch (var5) {
                                    case 0:
                                }
                        }
                }
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketCancel e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        String var4 = Mode.getCurrentMode();
        byte var5 = -1;
        switch (var4.hashCode()) {
            case -1997372447:
                if (var4.equals("Matrix")) {
                    var5 = 0;
                }
            default:
                switch (var5) {
                    case 0:
                        String var6 = MMode.getCurrentMode();
                        byte var7 = -1;
                        switch (var6.hashCode()) {
                            case -1022087505:
                                if (var6.equals("TravelHop")) {
                                    var7 = 0;
                                }
                            default:
                                switch (var7) {
                                    case 0:
                                }
                        }
                }
        }
    }

    public static void sjump() {
        jumping = true;
        mc.player.jump();
        jumping = false;
        index1 = 0;
    }
}
