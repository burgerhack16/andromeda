package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnJump;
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
import base.client.feature.impl.movement.speeds.grim.GrimExploitSpeed;
import base.client.feature.impl.movement.speeds.grim.GrimGroundSpeed;
import base.client.feature.impl.movement.speeds.grim.GrimLowHopSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixBasicHopSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixBasicSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixBoostHopSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixGroundSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixHighHopSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixLowHop2Speed;
import base.client.feature.impl.movement.speeds.matrix.MatrixLowHopSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixOldFastHopSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixSilentFlagSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixTravelHopSpeed;
import base.client.feature.impl.movement.speeds.matrix.MatrixYPortSpeed;
import base.client.feature.impl.movement.speeds.other.OtherGroundSpeed;
import base.client.feature.impl.movement.speeds.other.OtherSimpleHopSpeed;
import base.client.feature.impl.movement.speeds.polar.PolarBasicSpeed;
import base.client.feature.impl.movement.speeds.polar.PolarGroundStrafeSpeed;
import base.client.feature.impl.movement.speeds.polar.PolarLowHopSpeed;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.LatePacket;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import java.util.ArrayDeque;
import net.minecraft.block.Block;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;

public class Speed extends Module {
    public TimerHelper flyTimer = new TimerHelper();
    public static ArrayDeque<Packet> BlinkPackets = new ArrayDeque<>();
    ArrayDeque<LatePacket> SavedFlagPackets = new ArrayDeque<>();
    boolean shouddelay = false;
    ArrayDeque<Packet> ServerPackets = new ArrayDeque<>();
    public static ModeSetting Mode;
    public static ModeSetting PolarMode;
    public static ModeSetting GrimMode;
    public static ModeSetting MatrixMode;
    public static ModeSetting OMode;
    public static ModeSetting GrMode;
    public static ModeSetting HopHMode;
    public static ModeSetting HopVMode;
    public static NumberSetting THP;
    public static NumberSetting GrimMotY;
    public static NumberSetting mfhspeed = new NumberSetting(
        "Matrix OldFastHop Speed",
        1.32F,
        0.5F,
        2.047F,
        0.001F,
        () -> Mode.getCurrentMode().equals("Matrix") && MatrixMode.getCurrentMode().equals("OldFastHop")
    );
    public static BooleanSetting NGSpeedBypass = new BooleanSetting("OldFastHop speed bypass", false, () -> mfhspeed.isVisible());
    public static BooleanSetting Ver188MM;
    public static BooleanSetting GrimGroundNoAir;
    public static BooleanSetting VerGroundModify;
    public static BooleanSetting HorGroundModify;
    public static NumberSetting LowTimer = new NumberSetting(
        "LowTimer", 0.5F, 0.01F, 1.5F, 0.01F, () -> Mode.getCurrentMode().equals("Matrix") && Mode.getCurrentMode().equals("OldFastHop")
    );
    public static NumberSetting GroundStrafe;
    public static NumberSetting HopStrafe;
    public static NumberSetting GroundBst;
    public static NumberSetting HopBst;
    public static NumberSetting GroundMult;
    public static NumberSetting HopMult;
    public static NumberSetting HopVBst;
    public static NumberSetting HopVMult;
    public static BooleanSetting AutoDisable = new BooleanSetting("Server Join Auto Disable", true, () -> true);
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

    public Speed() {
        super(
            "Speed",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u043e\u043b\u0435\u0435 \u044d\u0444\u0444\u0435\u043a\u0442\u0438\u0432\u043d\u043e \u0434\u0432\u0438\u0433\u0430\u0442\u044c\u0441\u044f",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "Polar", () -> true, "Polar", "Grim", "Matrix", "Other");
        PolarMode = new ModeSetting("Polar Mode", "Basic", () -> Mode.getCurrentMode().equals("Polar"), "Basic", "LowHop", "GroundStrafe");
        GrimMode = new ModeSetting("Grim Mode", "LowHop", () -> Mode.getCurrentMode().equals("Grim"), "LowHop", "Ground", "FunnyPackets");
        MatrixMode = new ModeSetting(
            "Matrix Mode",
            "BasicHop",
            () -> Mode.getCurrentMode().equals("Matrix"),
            "OldFastHop",
            "Basic",
            "SilentFlag",
            "BasicHop",
            "HighHop",
            "LowHop",
            "LowHop2",
            "YPort",
            "Ground",
            "BoostHop",
            "TravelHop"
        );
        OMode = new ModeSetting("Other Mode", "Ground", () -> Mode.getCurrentMode().equals("Other"), "Ground", "Hop");
        GrMode = new ModeSetting(
            "Ground Mode", "Strafe", () -> OMode.isVisible() && OMode.getCurrentMode().equals("Ground"), "Strafe", "MotionBoost", "MotionMult"
        );
        HopHMode = new ModeSetting(
            "Hop Hor Mode", "Strafe", () -> OMode.isVisible() && OMode.getCurrentMode().equals("Hop"), "Strafe", "MotionBoost", "MotionMult"
        );
        HopVMode = new ModeSetting("Hop Ver Mode", "Boost", () -> OMode.isVisible() && OMode.getCurrentMode().equals("Hop"), "Boost", "Mult");
        GroundStrafe = new NumberSetting("Ground Strafe", 0.5F, 0.01F, 5.0F, 0.01F, () -> GrMode.isVisible() && GrMode.getCurrentMode().equals("Strafe"));
        HopStrafe = new NumberSetting("Hop Strafe", 0.5F, 0.01F, 5.0F, 0.01F, () -> HopHMode.isVisible() && HopHMode.getCurrentMode().equals("Strafe"));
        GroundBst = new NumberSetting("Ground Boost", 0.1F, 0.01F, 0.5F, 0.01F, () -> GrMode.isVisible() && GrMode.getCurrentMode().equals("MotionBoost"));
        HopBst = new NumberSetting("Hop Boost", 0.1F, 0.01F, 0.5F, 0.01F, () -> HopHMode.isVisible() && HopHMode.getCurrentMode().equals("MotionBoost"));
        GroundMult = new NumberSetting("Ground Mult", 1.1F, 1.01F, 4.0F, 0.01F, () -> GrMode.isVisible() && GrMode.getCurrentMode().equals("MotionMult"));
        HopMult = new NumberSetting("Hop Mult", 1.1F, 1.01F, 4.0F, 0.01F, () -> HopHMode.isVisible() && HopHMode.getCurrentMode().equals("MotionMult"));
        HopVBst = new NumberSetting("Hop Ver Boost", 0.0F, 1.0E-4F, 0.5F, 0.001F, () -> HopHMode.isVisible() && HopHMode.getCurrentMode().equals("MotionBoost"));
        HopVMult = new NumberSetting("Hop Ver Mult", 0.5F, 0.01F, 4.0F, 0.01F, () -> HopHMode.isVisible() && HopHMode.getCurrentMode().equals("MotionMult"));
        VerGroundModify = new BooleanSetting("Ver Ground Modify", false, () -> HopVMode.isVisible());
        HorGroundModify = new BooleanSetting("Hor Ground Modify", false, () -> HopHMode.isVisible());
        Ver188MM = new BooleanSetting("1.8.8", false, () -> mfhspeed.isVisible() || MatrixMode.getCurrentMode().equals("LowHop2"));
        GrimGroundNoAir = new BooleanSetting("GrimGroundNoAir", true, () -> GrimMode.isVisible() && GrimMode.getCurrentMode().equals("Ground"));
        THP = new NumberSetting(
            "TravelHop Packets", 8.0F, 1.0F, 30.0F, 1.0F, () -> MatrixMode.getCurrentMode().equals("TravelHop") && Mode.getCurrentMode().equals("Matrix")
        );
        GrimMotY = new NumberSetting(
            "Grim MotY", 0.0F, -0.03F, 0.03F, 0.001F, () -> GrimMode.getCurrentMode().equals("FunnyPackets") && Mode.getCurrentMode().equals("Grim")
        );
        this.addSettings(
            new Setting[]{
                Mode,
                PolarMode,
                OMode,
                GrMode,
                HopHMode,
                HopStrafe,
                HopBst,
                HopMult,
                HopVMode,
                HopVBst,
                HopVMult,
                GrimMode,
                GrimMotY,
                GrimGroundNoAir,
                MatrixMode,
                THP,
                mfhspeed,
                NGSpeedBypass,
                VerGroundModify,
                HorGroundModify,
                Ver188MM,
                LowTimer,
                AutoDisable
            }
        );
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
        label100:
        switch (var2) {
            case "Grim":
                String var7 = GrimMode.getCurrentMode();
                switch (var7) {
                    case "LowHop":
                        GrimLowHopSpeed.onenable();
                        break label100;
                    case "FunnyPackets":
                        GrimExploitSpeed.onenable();
                    default:
                        break label100;
                }
            case "Polar":
                String var6 = GrimMode.getCurrentMode();
                switch (var6) {
                    case "LowHop":
                        PolarLowHopSpeed.onenable();
                        break label100;
                    case "Basic":
                        PolarBasicSpeed.onenable();
                        break label100;
                    case "GroundStrafe":
                        PolarGroundStrafeSpeed.onenable();
                    default:
                        break label100;
                }
            case "Matrix":
                String var4 = MatrixMode.getCurrentMode();
                switch (var4) {
                    case "BasicHop":
                        MatrixBasicHopSpeed.onenable();
                        break;
                    case "YPort":
                        MatrixYPortSpeed.onenable();
                        break;
                    case "BoostHop":
                        MatrixBoostHopSpeed.onenable();
                        break;
                    case "Ground":
                        MatrixGroundSpeed.onenable();
                        break;
                    case "Basic":
                        MatrixBasicSpeed.onenable();
                        break;
                    case "OldFastHop":
                        MatrixOldFastHopSpeed.onenable();
                        break;
                    case "HighHop":
                        MatrixHighHopSpeed.onenable();
                        break;
                    case "LowHop":
                        MatrixLowHopSpeed.onenable();
                        break;
                    case "LowHop2":
                        MatrixLowHop2Speed.onenable();
                        break;
                    case "TravelHop":
                        MatrixTravelHopSpeed.onenable();
                        break;
                    case "SilentFlag":
                        MatrixSilentFlagSpeed.onenable();
                }
        }

        super.onEnable();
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
    public void onJump(EventOnJump e) {
        String var2 = Mode.getCurrentMode();
        label110:
        switch (var2) {
            case "Other":
                String var8 = OMode.getCurrentMode();
                switch (var8) {
                    case "Ground":
                        e = OtherGroundSpeed.onEventOnJump(e);
                        break label110;
                    case "Hop":
                        e = OtherSimpleHopSpeed.onEventOnJump(e);
                    default:
                        break label110;
                }
            case "Grim":
                String var7 = GrimMode.getCurrentMode();
                switch (var7) {
                    case "LowHop":
                        e = GrimLowHopSpeed.onEventOnJump(e);
                        break label110;
                    case "FunnyPackets":
                        e = GrimExploitSpeed.onEventOnJump(e);
                    default:
                        break label110;
                }
            case "Matrix":
                String var6 = MatrixMode.getCurrentMode();
                switch (var6) {
                    case "TravelHop":
                        e = MatrixTravelHopSpeed.onEventOnJump(e);
                        break label110;
                    case "LowHop2":
                        e = MatrixLowHop2Speed.onEventOnJump(e);
                        break label110;
                    case "LowHop":
                        e = MatrixLowHopSpeed.onEventOnJump(e);
                        break label110;
                    case "BasicHop":
                        e = MatrixBasicHopSpeed.onEventOnJump(e);
                        break label110;
                    case "YPort":
                        e = MatrixYPortSpeed.onEventOnJump(e);
                        break label110;
                    case "BoostHop":
                        e = MatrixBoostHopSpeed.onEventOnJump(e);
                        break label110;
                    case "Ground":
                        e = MatrixGroundSpeed.onEventOnJump(e);
                        break label110;
                    case "OldFastHop":
                        e = MatrixOldFastHopSpeed.onEventOnJump(e);
                        break label110;
                    case "HighHop":
                        e = MatrixHighHopSpeed.onEventOnJump(e);
                    default:
                        break label110;
                }
            case "Polar":
                String var4 = PolarMode.getCurrentMode();
                switch (var4) {
                    case "LowHop":
                        e = PolarLowHopSpeed.onEventOnJump(e);
                        break;
                    case "GroundStrafe":
                        e = PolarGroundStrafeSpeed.onEventOnJump(e);
                }
        }

        if (!jumping) {
            e.cancel();
        }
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
                        String var4 = MatrixMode.getCurrentMode();
                        switch (var4) {
                            case "OldFastHop":
                                MatrixOldFastHopSpeed.onEventTick();
                                break;
                            case "Ground":
                                MatrixGroundSpeed.onEventTick();
                                break;
                            case "SilentFlag":
                                MatrixSilentFlagSpeed.onEventTick();
                                break;
                            case "HighHop":
                                MatrixHighHopSpeed.onEventTick();
                        }
                }
        }
    }

    @EventTarget
    public void onPostUpdate(EventPostMotion e) {
        if (!MoveUtil.isFreezing) {
            String var2 = Mode.getCurrentMode();
            byte var3 = -1;
            switch (var2.hashCode()) {
                case 2228079:
                    if (var2.equals("Grim")) {
                        var3 = 0;
                    }
                default:
                    switch (var3) {
                        case 0:
                            String var4 = GrimMode.getCurrentMode();
                            switch (var4) {
                                case "FunnyPackets":
                                    e = GrimExploitSpeed.onEventPostMotion(e);
                                    break;
                                case "Ground":
                                    GrimGroundSpeed.onEventPostMotion(e);
                            }
                    }
            }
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
            switch (var9) {
                case "Grim":
                    String var17 = GrimMode.getCurrentMode();
                    byte var18 = -1;
                    switch (var17.hashCode()) {
                        case 547047969:
                            if (var17.equals("FunnyPackets")) {
                                var18 = 0;
                            }
                        default:
                            switch (var18) {
                                case 0:
                                    e = GrimExploitSpeed.onEventPreMotion(e);
                                    return;
                                default:
                                    return;
                            }
                    }
                case "Matrix":
                    if (Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState()) {
                        return;
                    }

                    String var11 = MatrixMode.getCurrentMode();
                    switch (var11) {
                        case "Ground":
                            e = MatrixGroundSpeed.onEventPreMotion(e);
                            break;
                        case "SilentFlag":
                            e = MatrixSilentFlagSpeed.onEventPreMotion(e);
                            break;
                        case "HighHop":
                            MatrixHighHopSpeed.onEventPreMotion(e, xt, zt);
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
            switch (var9) {
                case "Other":
                    String var21 = OMode.getCurrentMode();
                    switch (var21) {
                        case "Ground":
                            OtherGroundSpeed.onEventOnMovePost(xt, zt);
                            return;
                        case "Hop":
                            OtherSimpleHopSpeed.onEventOnMovePost(xt, zt);
                            return;
                        default:
                            return;
                    }
                case "Polar":
                    String var20 = PolarMode.getCurrentMode();
                    switch (var20) {
                        case "Basic":
                            PolarBasicSpeed.onEventOnMovePost(e, xt, zt);
                            return;
                        case "LowHop":
                            PolarLowHopSpeed.onEventOnMovePost(e, xt, zt);
                            return;
                        case "GroundStrafe":
                            PolarGroundStrafeSpeed.onEventOnMovePost(e, xt, zt);
                            return;
                        default:
                            return;
                    }
                case "Grim":
                    String var19 = GrimMode.getCurrentMode();
                    switch (var19) {
                        case "LowHop":
                            GrimLowHopSpeed.onEventOnMovePost(e, xt, zt);
                            return;
                        case "FunnyPackets":
                            e = GrimExploitSpeed.onEventOnMovePost(e, xt, zt);
                            return;
                        case "Ground":
                            e = GrimGroundSpeed.onEventOnMovePost(e, xt, zt);
                            return;
                        default:
                            return;
                    }
                case "Matrix":
                    if (Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState()) {
                        return;
                    }

                    String var11 = MatrixMode.getCurrentMode();
                    switch (var11) {
                        case "LowHop2":
                            MatrixLowHop2Speed.onEventOnMovePost(e, xt, zt);
                            break;
                        case "TravelHop":
                            MatrixTravelHopSpeed.onEventOnMovePost(e, xt, zt);
                            break;
                        case "Basic":
                            MatrixBasicSpeed.onEventOnMovePost(xt, zt);
                            break;
                        case "HighHop":
                            MatrixHighHopSpeed.onEventOnMovePost(e, xt, zt);
                            break;
                        case "Ground":
                            MatrixGroundSpeed.onEventOnMovePost(e, xt, zt);
                            break;
                        case "OldFastHop":
                            MatrixOldFastHopSpeed.onEventOnMovePost(xt, zt);
                            break;
                        case "YPort":
                            e = MatrixYPortSpeed.onEventOnMovePost(e, xt, zt);
                            break;
                        case "BasicHop":
                            e = MatrixBasicHopSpeed.onEventOnMovePost(e, xt, zt);
                            break;
                        case "LowHop":
                            MatrixLowHopSpeed.onEventOnMovePost(e, xt, zt);
                            break;
                        case "BoostHop":
                            e = MatrixBoostHopSpeed.onEventOnMovePost(e, xt, zt);
                    }
            }
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketBlink e) {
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
                        String var6 = MatrixMode.getCurrentMode();
                        switch (var6) {
                            case "SilentFlag":
                                e = MatrixSilentFlagSpeed.onEventSendPacketBlink(e);
                            case "TravelHop":
                        }
                }
        }
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost e) {
        String var2 = Mode.getCurrentMode();
        switch (var2) {
            case "Polar":
                String var10 = PolarMode.getCurrentMode();
                byte var11 = -1;
                switch (var10.hashCode()) {
                    case 2480534:
                        if (var10.equals("GroundStrafe")) {
                            var11 = 0;
                        }
                    default:
                        switch (var11) {
                            case 0:
                                e = PolarGroundStrafeSpeed.onEventReceivePacketPost(e);
                                return;
                            default:
                                return;
                        }
                }
            case "Grim":
                String var4 = GrimMode.getCurrentMode();
                switch (var4) {
                    case "LowHop":
                        e = GrimLowHopSpeed.onEventReceivePacketPost(e);
                        break;
                    case "FunnyPackets":
                        e = GrimExploitSpeed.onEventReceivePacketPost(e);
                        break;
                    case "Ground":
                        e = GrimGroundSpeed.onEventReceivePacketPost(e);
                }
        }
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPre e) {
        if (e.getPacket() instanceof GameJoinS2CPacket && AutoDisable.isEnabled()) {
            this.state = false;
            this.onDisable();
        }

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
                        String var4 = MatrixMode.getCurrentMode();
                        switch (var4) {
                            case "OldFastHop":
                                e = MatrixOldFastHopSpeed.onReceivePacketPost(e);
                                break;
                            case "TravelHop":
                                e = MatrixTravelHopSpeed.onReceivePacketPost(e);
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
                        String var6 = MatrixMode.getCurrentMode();
                        byte var7 = -1;
                        switch (var6.hashCode()) {
                            case -1022087505:
                                if (var6.equals("TravelHop")) {
                                    var7 = 0;
                                }
                            default:
                                switch (var7) {
                                    case 0:
                                        e = MatrixTravelHopSpeed.onEventSendPacketCancel(e);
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
