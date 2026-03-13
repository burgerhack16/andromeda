package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventCollideEntity;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.motion.EventPushOutOfBlocks;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.movement.flights.grim.GrimFlightGlide;
import base.client.feature.impl.movement.flights.matrix.MatrixRiksFlight;
import base.client.feature.impl.movement.flights.matrix.MatrixTimerlessFlight;
import base.client.feature.impl.movement.flights.vanilla.MotionFlight;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.LatePacket;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import java.util.ArrayDeque;
import java.util.Objects;
import net.minecraft.util.Formatting;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class Flight extends Module {
    public static TimerHelper flyTimer = new TimerHelper();
    ArrayDeque<LatePacket> SavedFlagPackets = new ArrayDeque<>();
    boolean shouddelay = false;
    static boolean canjump = false;
    ArrayDeque<Packet> ServerPackets = new ArrayDeque<>();
    public static ArrayDeque<Packet> CombatPackets = new ArrayDeque<>();
    public static ModeSetting Mode;
    public static ModeSetting PMode;
    public static ModeSetting MMode;
    public static ModeSetting VMode;
    public static ModeSetting GMode;
    public static BooleanSetting MMDFOD;
    public static BooleanSetting InfiniteDF;
    public static BooleanSetting AutoDamage;
    public static BooleanSetting NoFallDamage;
    public static BooleanSetting JumpWait;
    public static BooleanSetting DamageFloatJumpControl;
    public static BooleanSetting Ver188MM;
    public static BooleanSetting MFRotFix;
    public static BooleanSetting MRVNOKICK;
    public static BooleanSetting SpoofGround;
    public static BooleanSetting NoCliping;
    public static BooleanSetting MotionReset;
    public static NumberSetting RFHorSpeed;
    public static NumberSetting RFHorSpeedBoost;
    public static NumberSetting MDFDuration;
    public static NumberSetting DamageTimer;
    public static NumberSetting FlyTimer;
    public static NumberSetting TimerlessPackets;
    public static NumberSetting MFPacketCount;
    public static NumberSetting MVPacketCount;
    public static NumberSetting LowTimer;
    public static NumberSetting HorSpeed;
    public static NumberSetting SHorSpeed;
    public static NumberSetting VerSpeed;
    public static int index1 = 0;
    public static int index2 = 0;
    public static int index3 = 0;
    public static int index4 = 0;
    public static int index5 = 0;
    public static int index6 = 0;
    public static int index7 = 0;
    double indexd6 = 0.0;
    double indexd7 = 0.0;
    int flydelay = 0;
    int flytype = 0;
    double lasttpposX = 0.0;
    double lasttpposY = 0.0;
    double lasttpposZ = 0.0;
    float fixedyaw;
    float fixedpitch;
    boolean startfly = false;
    private BlockPos bp = null;
    public Block prevblock = null;
    double startposY = 0.0;
    public static int groundstate = 0;
    public static boolean vmo = false;

    public Flight() {
        super(
            "Flight",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0432\u0430\u043c \u043b\u0435\u0442\u0430\u0442\u044c \u0431\u0435\u0437 \u043a\u0440\u0435\u0430\u0442\u0438\u0432 \u0440\u0435\u0436\u0438\u043c\u0430",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "Polar", () -> true, "Polar", "Matrix", "Vanilla", "Grim");
        VMode = new ModeSetting("Vanilla Mode", "Motion", () -> Mode.getCurrentMode().equals("Vanilla"), "Motion");
        vmo = VMode.isVisible() && VMode.getCurrentMode().equals("Motion");
        SpoofGround = new BooleanSetting("SpoofGround", VMode.isVisible() && VMode.getCurrentMode().equals("Motion"), () -> vmo);
        HorSpeed = new NumberSetting("Horizontal Speed", 0.6F, 0.1F, 15.0F, 0.1F, () -> VMode.isVisible() && VMode.getCurrentMode().equals("Motion"));
        SHorSpeed = new NumberSetting("Sprint Horizontal Speed", 2.0F, 0.1F, 15.0F, 0.1F, () -> VMode.isVisible() && VMode.getCurrentMode().equals("Motion"));
        VerSpeed = new NumberSetting("Vertical Speed", 0.5F, 0.1F, 15.0F, 0.1F, () -> VMode.isVisible() && VMode.getCurrentMode().equals("Motion"));
        NoCliping = new BooleanSetting("No Cliping", false, () -> VMode.isVisible() && VMode.getCurrentMode().equals("Motion"));
        MotionReset = new BooleanSetting("MotionReset", false, () -> VMode.isVisible() && VMode.getCurrentMode().equals("Motion"));
        PMode = new ModeSetting("Polar Mode", "FlagBoost", () -> Mode.getCurrentMode().equals("Polar"), "FlagBoost");
        GMode = new ModeSetting("Grim Mode", "Glide", () -> Mode.getCurrentMode().equals("Grim"), "Glide");
        MMode = new ModeSetting(
            "Matrix Mode",
            "Vanilla",
            () -> Mode.getCurrentMode().equals("Matrix"),
            "Vanilla",
            "Vanilla2",
            "Jump7.16.0",
            "OldJump",
            "DamageFloat",
            "Timerless7.16.2",
            "BBGS",
            "Duel"
        );
        AutoDamage = new BooleanSetting("Auto Damage", true, () -> MMode.isVisible() && MMode.getCurrentMode().equals("DamageFloat"));
        InfiniteDF = new BooleanSetting(
            "Matrix Infinite Damage", false, () -> AutoDamage.isEnabled() && MMode.isVisible() && MMode.getCurrentMode().equals("DamageFloat")
        );
        MDFDuration = new NumberSetting(
            "Matrix DamageFloat Duration", 1400.0F, 100.0F, 3000.0F, 10.0F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("DamageFloat")
        );
        MMDFOD = new BooleanSetting(
            "Matrix DamageFloat OldDamage", false, () -> AutoDamage.isEnabled() && MMode.isVisible() && MMode.getCurrentMode().equals("DamageFloat")
        );
        DamageFloatJumpControl = new BooleanSetting("JumpControl", false, () -> MMode.isVisible() && MMode.getCurrentMode().equals("DamageFloat"));
        DamageTimer = new NumberSetting("Damage Timer", 1.0F, 1.0F, 15.0F, 0.01F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("DamageFloat"));
        Ver188MM = new BooleanSetting("1.8.8", false, () -> MMode.isVisible() && MMode.getCurrentMode().equals("Jump7.16.0"));
        NoFallDamage = new BooleanSetting("No Fall Bypass", true, () -> MMode.isVisible() && MMode.getCurrentMode().equals("Jump7.16.0"));
        JumpWait = new BooleanSetting(
            "Matrix Jump Wait",
            false,
            () -> MMode.isVisible() && MMode.getCurrentMode().equals("Jump7.16.0") || MMode.isVisible() && MMode.getCurrentMode().equals("OldJump")
        );
        FlyTimer = new NumberSetting(
            "Timer",
            1.0F,
            1.0F,
            25.0F,
            0.01F,
            () -> MMode.isVisible() && (MMode.getCurrentMode().equals("DamageFloat") || MMode.getCurrentMode().equals("BBGS"))
        );
        TimerlessPackets = new NumberSetting(
            "Timerless Packets", 7.0F, 1.0F, 10.0F, 1.0F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("Timerless7.16.2")
        );
        RFHorSpeed = new NumberSetting(
            "Riks speed", 0.45F, 0.01F, 5.99F, 0.01F, () -> MMode.getCurrentMode().equals("Duel") && Mode.getCurrentMode().equals("Matrix")
        );
        RFHorSpeedBoost = new NumberSetting(
            "Riks boost speed", 2.0F, 0.01F, 9.99F, 0.01F, () -> MMode.getCurrentMode().equals("Duel") && Mode.getCurrentMode().equals("Matrix")
        );
        MRVNOKICK = new BooleanSetting(
            "Matrix Riks Vanilla NoKick", "\u041d\u0415 \u041a\u0418\u041a\u0410\u0415\u041c\u0421\u042f \u0414\u0410", true, () -> MMode.isVisible()
        );
        MFRotFix = new BooleanSetting(
            "Matrix Float Rot Fix",
            "\u042d\u0442\u043e \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0432\u0435\u0437\u0443\u0430\u043b \u043b\u043e\u043b",
            true,
            () -> MMode.isVisible()
        );
        MFPacketCount = new NumberSetting("Matrix Vanilla Packet Count", 20.0F, 1.0F, 50.0F, 1.0F, () -> MMode.isVisible());
        LowTimer = new NumberSetting("Low Timer", 0.3F, 0.01F, 1.0F, 0.01F, () -> MMode.isVisible());
        MVPacketCount = new NumberSetting("Matrix Vanilla2 Packet Count", 7.0F, 1.0F, 50.0F, 1.0F, () -> MMode.isVisible());
        this.addSettings(
            new Setting[]{
                Mode,
                PMode,
                MMode,
                VMode,
                GMode,
                TimerlessPackets,
                SpoofGround,
                HorSpeed,
                SHorSpeed,
                VerSpeed,
                NoCliping,
                MotionReset,
                RFHorSpeed,
                RFHorSpeedBoost,
                MRVNOKICK,
                JumpWait,
                NoFallDamage,
                AutoDamage,
                InfiniteDF,
                MMDFOD,
                DamageFloatJumpControl,
                MDFDuration,
                MFRotFix,
                MFPacketCount,
                MVPacketCount,
                LowTimer,
                DamageTimer,
                FlyTimer
            }
        );
    }

    @Override
    public void onEnable() {
        PacketHelper.Values pc;
        pc = Client.instance.packet;
        this.shouddelay = false;
        canjump = false;
        this.ServerPackets.clear();
        this.SavedFlagPackets.clear();
        flyTimer.reset();
        this.startfly = false;
        this.bp = null;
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
        groundstate = 0;
        String var3 = Mode.getCurrentMode();
        label58:
        switch (var3) {
            case "Matrix":
                String var7 = MMode.getCurrentMode();
                switch (var7) {
                    case "Duel":
                        MatrixRiksFlight.onenable();
                        break label58;
                    case "Timerless7.16.2":
                        if (!Disabler.notimerbalance()) {
                            ChatHelper.addChatMessage(
                                "\u0422\u0432\u043e\u0439 \u0442\u0430\u0439\u043c\u0435\u0440 \u0431\u0430\u043b\u0430\u043d\u0441 \u0434\u043e\u043b\u0436\u0435\u043d \u0431\u044b\u0442\u044c \u043e\u043a\u043e\u043b\u043e 0"
                            );
                            NotificationManager.publicity(
                                "\u041e\u0448\u0438\u0431\u043a\u0430",
                                Formatting.RED
                                    + "\u0422\u0432\u043e\u0439 \u0442\u0430\u0439\u043c\u0435\u0440 \u0431\u0430\u043b\u0430\u043d\u0441 \u0434\u043e\u043b\u0436\u0435\u043d \u0431\u044b\u0442\u044c \u043e\u043a\u043e\u043b\u043e 0",
                                4,
                                NotificationType.ERROR
                            );
                            Client.instance.featureManager.getModuleByClass(Flight.class).toggle();
                            return;
                        }

                        MatrixTimerlessFlight.onenable();
                    default:
                        break label58;
                }
            case "Grim":
                String var5 = GMode.getCurrentMode();
                byte var6 = -1;
                switch (var5.hashCode()) {
                    case 68891525:
                        if (var5.equals("Glide")) {
                            var6 = 0;
                        }
                    default:
                        switch (var6) {
                            case 0:
                                GrimFlightGlide.onenable();
                        }
                }
        }

        if (MMode.isVisible()) {
            if (MMode.getCurrentMode().equals("DamageFloat")) {
                this.startposY = 0.0;
                index1 = 13;
            } else if (MMode.getCurrentMode().equals("Vanilla")) {
                this.fixedyaw = pc.LastYaw;
                this.fixedpitch = pc.LastPitch;
            } else if (MMode.getCurrentMode().equals("Vanilla2")) {
                this.fixedyaw = pc.LastYaw;
                this.fixedpitch = pc.LastPitch;
                PacketHelper.Values.sendPacket(new OnGroundOnly(false, false), 10, true);
                PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                ACUtil.send117DuplPacket();
            } else if (MMode.getCurrentMode().equals("Jump7.16.0")) {
                index1 = 15;
            } else if (MMode.getCurrentMode().equals("OldJump")) {
                index1 = 15;
            }
        }

        CombatPackets.clear();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        PacketHelper.Values pc = Client.instance.packet;
        if (mc.player != null) {
            if (MotionReset.isVisible() && MotionReset.isEnabled()) {
                MoveUtil.stop3();
            }

            String szzz = Mode.getCurrentMode();
            byte i = -1;
            switch (szzz.hashCode()) {
                case 2228079:
                    if (szzz.equals("Grim")) {
                        i = 0;
                    }
                default:
                    switch (i) {
                        case 0:
                            String var4 = GMode.getCurrentMode();
                            byte var5 = -1;
                            switch (var4.hashCode()) {
                                case 68891525:
                                    if (var4.equals("Glide")) {
                                        var5 = 0;
                                    }
                                default:
                                    switch (var5) {
                                        case 0:
                                    }
                            }
                    }

                    if (MMode.isVisible() && MMode.getCurrentMode().equals("Vanilla")) {
                        mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                    }

                    if (MMode.isVisible() && MMode.getCurrentMode().equals("Vanilla2")) {
                    }

                    if (MMode.isVisible() && MMode.getCurrentMode().equals("Timerless7.16.2")) {
                        int szzzx = Client.instance.flagsch.getFlags().size();

                        for (int ix = 0; ix < szzzx; ix++) {
                            Client.instance.flagsch.getFlags().removeLast();
                        }
                    }

                    TimerUtil.setTimerspeed(1.0F);
            }
        }

        super.onDisable();
    }

    @EventTarget
    public void onJump(EventOnJump e) {
        if (canjump) {
            canjump = false;
        } else {
            e.cancel();
        }
    }

    @EventTarget
    public void onCollide(EventCollideEntity e) {
        if (NoCliping.isVisible() && NoCliping.isEnabled()) {
            e.cancel();
        }
    }

    @EventTarget
    public void onPush(EventPushOutOfBlocks e) {
        if (NoCliping.isVisible() && NoCliping.isEnabled()) {
            e.cancel();
        }
    }

    @EventTarget
    public void eom(EventOnMovePost e) {
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            xt = 0.0;
            zt = 0.0;
        }

        if (!MoveUtil.isFreezing) {
            String var9 = Mode.getCurrentMode();
            switch (var9) {
                case "Grim":
                    String var35 = GMode.getCurrentMode();
                    byte var38 = -1;
                    switch (var35.hashCode()) {
                        case 68891525:
                            if (var35.equals("Glide")) {
                                var38 = 0;
                            }
                        default:
                            switch (var38) {
                                case 0:
                                    GrimFlightGlide.onEventOnMovePost();
                                    return;
                                default:
                                    return;
                            }
                    }
                case "Vanilla":
                    String var34 = VMode.getCurrentMode();
                    byte var37 = -1;
                    switch (var34.hashCode()) {
                        case -1984451626:
                            if (var34.equals("Motion")) {
                                var37 = 0;
                            }
                        default:
                            switch (var37) {
                                case 0:
                                    MotionFlight.onEventOnMovePost();
                                    return;
                                default:
                                    return;
                            }
                    }
                case "Polar":
                    String var33 = PMode.getCurrentMode();
                    byte var36 = -1;
                    switch (var33.hashCode()) {
                        case 478877559:
                            if (var33.equals("FlagBoost")) {
                                var36 = 0;
                            }
                        default:
                            switch (var36) {
                                case 0:
                                    if (!mc.player.verticalCollision && index1 == 0) {
                                        index1 = 2;
                                    }

                                    if (index1 == 0) {
                                        jump();
                                    }

                                    if (index3 > 0) {
                                        index3--;
                                        if (index3 == 0) {
                                            TimerUtil.setTimerspeed(1.0F);
                                        }
                                    }

                                    if (index1 == 2) {
                                        jump();
                                    }

                                    int i = 17;
                                    if (MoveUtil.motYstate() < 0) {
                                        i = 25;
                                    } else if (MoveUtil.motYstate() > 0) {
                                        i = 12;
                                    }

                                    if (index2 == 1) {
                                        MoveUtil.setmotY(1.0);
                                        MoveUtil.strafe(1.0);
                                        index2 = 0;
                                        index3 = 3;
                                    }

                                    if (index1 >= i) {
                                        index1 = -1;
                                    }

                                    index1++;
                                    return;
                                default:
                                    return;
                            }
                    }
                case "Matrix":
                    boolean needJump = false;
                    double deffval = 0.0624;
                    double mothor = 0.0;
                    double motver = 0.0;
                    double divval = 1.001;
                    double nx = pc.LastPosX + 1000.0 + Math.random() * 10000.0;
                    double nz = pc.LastPosZ + 1000.0 + Math.random() * 10000.0;
                    String var24 = MMode.getCurrentMode();
                    switch (var24) {
                        case "Timerless7.16.2":
                            MatrixTimerlessFlight.onEventOnMovePost(e, xt, zt);
                            break;
                        case "Vanilla":
                            if (MoveUtil.motYstate() == 0) {
                                if (MoveUtil.getdir() != -1.0F) {
                                    mothor = deffval;
                                }
                            } else if (MoveUtil.motYstate() > 0) {
                                mothor = 0.0;
                                motver = deffval;
                                if (MoveUtil.getdir() != -1.0F) {
                                    motver = deffval / Math.sqrt(2.0) / divval;
                                    mothor = deffval / Math.sqrt(2.0) / divval;
                                }
                            } else if (MoveUtil.motYstate() < 0) {
                                mothor = 0.0;
                                motver = -deffval;
                                if (MoveUtil.getdir() != -1.0F) {
                                    motver = -deffval / Math.sqrt(2.0) / divval;
                                    mothor = deffval / Math.sqrt(2.0) / divval;
                                }
                            }

                            int tries = (int)MFPacketCount.getValue();
                            if (pc.lastTptimer.hasTimeElapsed(4000L, false)) {
                                this.flydelay = 3;
                            }

                            if (this.flydelay > 0) {
                                tries = 1;
                                mothor = 0.0;
                                motver = 0.0;
                            } else {
                                tries = (int)MFPacketCount.getValue();
                            }

                            if ((mothor != 0.0 || motver != 0.0 || this.flydelay > 0) && Client.instance.flagsch.getFlags().size() <= 0) {
                                if (MFRotFix.isEnabled()) {
                                    PacketHelper.Values.sendPacket(new PositionAndOnGround(nx, pc.LastPosY, nz, false, false), 10, true);
                                    pc.LastTpNum++;
                                    PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                                    Client.instance
                                        .flagsch
                                        .getFlags()
                                        .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, false));
                                }

                                pc.lastTptimer.reset();

                                for (int ix = 0; ix < tries; ix++) {
                                    nx = pc.LastPosX + 90.0 + Math.random() * 90.0;
                                    nz = pc.LastPosZ + 90.0 + Math.random() * 90.0;
                                    if (index1 > 0) {
                                        PacketHelper.Values.sendPacket(
                                            new PositionAndOnGround(pc.LastPosX + xt * mothor, pc.LastPosY + motver, pc.LastPosZ + zt * mothor, false, false), 10, true
                                        );
                                    }

                                    PacketHelper.Values.sendPacket(new Full(nx, pc.LastPosY, nz, pc.LastYaw, pc.LastPitch, false, false), 10, true);
                                    pc.LastTpNum++;
                                    PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                                    Client.instance
                                        .flagsch
                                        .getFlags()
                                        .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, false));
                                    if (index1 > 0) {
                                        mc.player.setPosition(pc.LastPosX + xt * mothor, pc.LastPosY + motver, pc.LastPosZ + zt * mothor);
                                        pc.LastPosX = mc.player.getX();
                                        pc.LastPosY = mc.player.getY();
                                        pc.LastPosZ = mc.player.getZ();
                                    }

                                    Disabler.savedabusepacket--;
                                }

                                if (MFRotFix.isEnabled()) {
                                    pc.LastYaw = this.fixedyaw;
                                    pc.LastPitch = this.fixedpitch;
                                    this.flytype = 0;
                                    Disabler.savedabusepacket--;
                                    PacketHelper.Values.sendPacket(
                                        new Full(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, false), 10, true
                                    );
                                }

                                index1++;
                            }

                            MoveUtil.stop3();
                            TimerUtil.setTimerspeed(LowTimer.getValue());
                            if (this.flydelay > 0) {
                                this.flydelay--;
                            }
                            break;
                        case "Vanilla2":
                            if (MoveUtil.motYstate() == 0) {
                                if (MoveUtil.getdir() != -1.0F) {
                                    mothor = deffval;
                                }
                            } else if (MoveUtil.motYstate() > 0) {
                                mothor = 0.0;
                                motver = deffval;
                                if (MoveUtil.getdir() != -1.0F) {
                                    motver = deffval / Math.sqrt(2.0) / divval;
                                    mothor = deffval / Math.sqrt(2.0) / divval;
                                }
                            } else if (MoveUtil.motYstate() < 0) {
                                mothor = 0.0;
                                motver = -deffval;
                                if (MoveUtil.getdir() != -1.0F) {
                                    motver = -deffval / Math.sqrt(2.0) / divval;
                                    mothor = deffval / Math.sqrt(2.0) / divval;
                                }
                            }

                            int tries2 = (int)MVPacketCount.getValue();
                            if (mothor != 0.0 || motver != 0.0) {
                                if (MFRotFix.isEnabled() && index5 == 1) {
                                    index5 = 0;
                                }

                                nx = pc.LastPosX + 90.0 + Math.random() * 90.0;
                                nz = pc.LastPosZ + 90.0 + Math.random() * 90.0;
                                PacketHelper.Values.sendPacket(
                                    new Full(
                                        mc.player.getX(),
                                        mc.player.getY(),
                                        mc.player.getZ(),
                                        pc.LastYaw,
                                        pc.LastPitch,
                                        false,
                                        false
                                    ),
                                    10,
                                    true
                                );
                                PacketHelper.Values.sendPacket(
                                    new VehicleMoveC2SPacket(
                                        new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()),
                                        pc.LastYaw,
                                        pc.LastPitch,
                                        false
                                    ),
                                    10
                                );
                                PacketHelper.Values.sendPacket(
                                    new Full(
                                        mc.player.getX(),
                                        mc.player.getY(),
                                        mc.player.getZ(),
                                        pc.LastYaw,
                                        pc.LastPitch,
                                        false,
                                        false
                                    ),
                                    10,
                                    true
                                );

                                for (int ix = 0; ix < tries2; ix++) {
                                    EntityUtil.dtp(xt * mothor, motver, zt * mothor);
                                    PacketHelper.Values.sendPacket(
                                        new VehicleMoveC2SPacket(
                                            new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()),
                                            pc.LastYaw,
                                            pc.LastPitch,
                                            false
                                        ),
                                        10
                                    );
                                    Disabler.savedabusepacket--;
                                    PacketHelper.Values.sendPacket(
                                        new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, false),
                                        10,
                                        true
                                    );
                                    pc.LastPosX = mc.player.getX();
                                    pc.LastPosY = mc.player.getY();
                                    pc.LastPosZ = mc.player.getZ();
                                }

                                if (MFRotFix.isEnabled()) {
                                    index5 = 1;
                                }

                                index1++;
                            }

                            MoveUtil.stop3();
                            TimerUtil.setTimerspeed(LowTimer.getValue());
                            break;
                        case "Duel":
                            MatrixRiksFlight.onEventOnMovePost(e, xt, zt);
                            break;
                        case "Jump7.16.0":
                            needJump = index1 >= 5 && MoveUtil.motYstate() == 1
                                || index1 >= 11 && MoveUtil.motYstate() == 0
                                || index1 >= 14 && MoveUtil.motYstate() == -1;
                            if (Client.instance.flagsch.getFlags().size() > 0 && JumpWait.isEnabled()) {
                                if (Client.instance.flagsch.getFlags().size() > 0 && needJump) {
                                    MoveUtil.stop3();
                                }
                            } else if (needJump) {
                                index1 = 0;
                                MoveUtil.setmotY(0.42);
                                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                pc.LastTpNum++;
                                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, true));
                                if (NoFallDamage.isEnabled()) {
                                    CombatUtil.fallDistance = 0.0F;
                                    PacketHelper.Values.sendPacket(
                                        new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, true, mc.player.horizontalCollision), 10, true
                                    );
                                }

                                PacketHelper.Values.sendPacket(new OnGroundOnly(false, mc.player.horizontalCollision), 10, true);
                                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                pc.LastTpNum++;
                                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, true));
                                if (Disabler.notimerbalance()) {
                                    MoveUtil.smartstrafe(0.195);
                                    if (MoveUtil.motYstate() == 1) {
                                        MoveUtil.smartstrafe(0.1);
                                    } else if (MoveUtil.motYstate() < 0) {
                                        MoveUtil.smartstrafe(0.1);
                                    }
                                } else {
                                    MoveUtil.smartstrafe(0.3565);
                                }
                            }

                            if (MoveUtil.motYstate() >= 0 && index1 > 1) {
                                MoveUtil.minsmartstrafe(0.199);
                            }

                            pc.LastPosX = mc.player.getX();
                            pc.LastPosY = mc.player.getY();
                            pc.LastPosZ = mc.player.getZ();
                            index1++;
                            break;
                        case "OldJump":
                            needJump = index1 >= 3 && MoveUtil.motYstate() == 1
                                || index1 >= 11 && MoveUtil.motYstate() == 0
                                || index1 >= 15 && MoveUtil.motYstate() == -1;
                            if (Client.instance.flagsch.getFlags().size() > 0 && JumpWait.isEnabled()) {
                                if (Client.instance.flagsch.getFlags().size() > 0 && needJump) {
                                    MoveUtil.stop3();
                                }
                            } else if (needJump) {
                                index1 = 0;
                                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                pc.LastTpNum++;
                                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, true));
                                mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                                PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, true, mc.player.horizontalCollision), 10, true);
                                PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true);
                                MoveUtil.setmotY(0.42);
                                MoveUtil.minsmartstrafe(0.199);
                            }

                            pc.LastPosX = mc.player.getX();
                            pc.LastPosY = mc.player.getY();
                            pc.LastPosZ = mc.player.getZ();
                            index1++;
                            break;
                        case "DamageFloat":
                            if (!AutoDamage.isEnabled()) {
                                this.flydelay = 4;
                                this.flytype = 1;
                            } else {
                                groundstate = 1;
                                mc.player.setOnGround(false);
                            }

                            boolean bjump = DamageFloatJumpControl.isEnabled() && mc.options.jumpKey.isPressed();
                            if (this.flydelay < 3 && ((double)CombatUtil.ofallDistance < 3.3 || bjump) && index2 == 0) {
                                if (bjump) {
                                    if (index1 >= 7) {
                                        TimerUtil.setTimerspeed(1.0F);
                                        this.flydelay = 0;
                                        index1 = 0;
                                        this.startposY = 0.0;
                                        CombatUtil.resetfd();
                                        PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                        pc.LastTpNum++;
                                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                        Client.instance
                                            .flagsch
                                            .getFlags()
                                            .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, true));
                                        PacketHelper.Values.sendPacket(
                                            new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, true, mc.player.horizontalCollision), 10, true
                                        );
                                        PacketHelper.Values.sendPacket(new OnGroundOnly(false, mc.player.horizontalCollision), 10, true);
                                        PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                        pc.LastTpNum++;
                                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                        Client.instance
                                            .flagsch
                                            .getFlags()
                                            .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, true));
                                        mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                                        MoveUtil.setmotY(0.42);
                                        if (Disabler.notimerbalance()) {
                                            MoveUtil.limit2speed(0.199);
                                        }
                                    }
                                } else if (mc.player.verticalCollision && mc.player.isOnGround() || index1 >= 12) {
                                    TimerUtil.setTimerspeed(DamageTimer.getValue());
                                    if (InfiniteDF.isEnabled()) {
                                    }

                                    PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                    pc.LastTpNum++;
                                    PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                    Client.instance
                                        .flagsch
                                        .getFlags()
                                        .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, true, true));
                                    PacketHelper.Values.sendPacket(
                                        new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true
                                    );
                                    Disabler.savedabusepacket--;
                                    PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                    pc.LastTpNum++;
                                    PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                    Client.instance
                                        .flagsch
                                        .getFlags()
                                        .addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, false));
                                    MoveUtil.stop3();
                                    MoveUtil.setmotY(0.42);
                                    this.flydelay++;
                                    index1 = 0;
                                    if (InfiniteDF.isEnabled()) {
                                    }
                                }
                            } else if (this.flydelay != 3 && (!((double)CombatUtil.ofallDistance >= 3.3) || index2 != 0)) {
                                if (index2 == 1) {
                                    if (!pc.lastVeltimer.hasTimeElapsed((long)MDFDuration.getValue(), false)) {
                                        this.flytype = 1;
                                        MoveUtil.setmotY(-1.0E-5 - Math.random() * 1.0E-6);
                                        TimerUtil.setTimerspeed(FlyTimer.getValue());
                                        if (MoveUtil.getmf() != 0.0F && MoveUtil.getms() != 0.0F) {
                                            boolean var46 = true;
                                        } else {
                                            boolean var10000 = false;
                                        }

                                        if (!mc.player.isUsingItem() && !mc.player.isSneaking() && MoveUtil.getspeed2() < 0.2) {
                                            MoveUtil.minsmartstrafe(0.1999);
                                        }

                                        MoveUtil.minstrafe(0.063 + Math.random() * 1.0E-5);
                                    } else if (this.flytype == 1 || index1 >= 11) {
                                        if (InfiniteDF.isEnabled()) {
                                            index1 = 15;
                                            this.flydelay = 0;
                                            this.flytype = 0;
                                            index2 = 0;
                                        } else {
                                            this.state = false;
                                            this.onDisable();
                                        }
                                    }
                                }
                            } else {
                                this.startposY = this.startposY + (double)CombatUtil.ofallDistance;
                                CombatUtil.resetfd();
                                if (this.startposY >= 0.5 || (double)CombatUtil.ofallDistance >= 3.3) {
                                    if (MMDFOD.isEnabled()) {
                                        PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                        pc.LastTpNum++;
                                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                        Client.instance
                                            .flagsch
                                            .getFlags()
                                            .addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, true));
                                        mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                                        PacketHelper.Values.sendPacket(
                                            new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, true, mc.player.horizontalCollision), 10, true
                                        );
                                    } else {
                                        PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                        pc.LastTpNum++;
                                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                        Client.instance
                                            .flagsch
                                            .getFlags()
                                            .addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, false));
                                        PacketHelper.Values.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision), 10, true);
                                    }

                                    TimerUtil.setTimerspeed(1.0F);
                                    this.flydelay++;
                                    index2 = 1;
                                    index1 = 0;
                                }
                            }

                            if (this.flytype == 0) {
                                if (!DamageFloatJumpControl.isEnabled() || !mc.options.jumpKey.isPressed() || this.flydelay >= 3) {
                                    MoveUtil.stop2();
                                }

                                if (this.flydelay == 4) {
                                    MoveUtil.stop3();
                                }
                            }

                            index1++;
                    }
            }
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        PacketHelper.Values pc = Client.instance.packet;
        String var3 = Mode.getCurrentMode();
        switch (var3) {
            case "Grim":
                String var12 = GMode.getCurrentMode();
                byte var14 = -1;
                switch (var12.hashCode()) {
                    case 68891525:
                        if (var12.equals("Glide")) {
                            var14 = 0;
                        }
                    default:
                        switch (var14) {
                            case 0:
                                e = GrimFlightGlide.onEventPreMotion(e);
                                return;
                            default:
                                return;
                        }
                }
            case "Vanilla":
                String var11 = VMode.getCurrentMode();
                byte var13 = -1;
                switch (var11.hashCode()) {
                    case -1984451626:
                        if (var11.equals("Motion")) {
                            var13 = 0;
                        }
                    default:
                        switch (var13) {
                            case 0:
                                e = MotionFlight.onEventPreMotion(e);
                                return;
                            default:
                                return;
                        }
                }
            case "Matrix":
                boolean needJump = false;
                String var6 = MMode.getCurrentMode();
                switch (var6) {
                    case "DamageFloat":
                        if (this.flydelay < 4) {
                            e.setOnGround(false);
                        }
                        break;
                    case "Duel":
                        e = MatrixRiksFlight.onEventPreMotion(e);
                }
        }
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPre e) {
        String var2 = Mode.getCurrentMode();
        switch (var2) {
            case "Grim":
                String var10 = GMode.getCurrentMode();
                byte var12 = -1;
                switch (var10.hashCode()) {
                    case 68891525:
                        if (var10.equals("Glide")) {
                            var12 = 0;
                        }
                    default:
                        switch (var12) {
                            case 0:
                                e = GrimFlightGlide.onEventReceivePacketPre(e);
                                return;
                            default:
                                return;
                        }
                }
            case "Polar":
                String var9 = PMode.getCurrentMode();
                byte var11 = -1;
                switch (var9.hashCode()) {
                    case 478877559:
                        if (var9.equals("FlagBoost")) {
                            var11 = 0;
                        }
                    default:
                        switch (var11) {
                            case 0:
                                if (e.getPacket() instanceof PlayerPositionLookS2CPacket) {
                                    PlayerPositionLookS2CPacket s08 = (PlayerPositionLookS2CPacket)e.getPacket();
                                    PacketHelper.Values pc = Client.instance.packet;
                                    index2 = 1;
                                }

                                return;
                            default:
                                return;
                        }
                }
            case "Matrix":
                String var4 = MMode.getCurrentMode();
                switch (var4) {
                    case "Jump7.16.0":
                    case "OldJump":
                    case "DamageFloat":
                    case "Duel":
                    case "Vanilla":
                    case "Vanilla2":
                    case "Timerless7.16.2":
                        if (e.getPacket() instanceof ExplosionS2CPacket
                            || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == mc.player.getId()) {
                            e.cancel();
                        }
                }
        }
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost e) {
        Objects.requireNonNull(Mode.getCurrentMode());
    }

    @EventTarget
    public void onblink(EventSendPacketBlink e) {
        Packet<?> packetp = e.getPacket();
        String var3 = Mode.getCurrentMode();
        byte var4 = -1;
        switch (var3.hashCode()) {
            case -1997372447:
                if (var3.equals("Matrix")) {
                    var4 = 0;
                }
            default:
                switch (var4) {
                    case 0:
                        String var5 = MMode.getCurrentMode();
                        byte var6 = -1;
                        switch (var5.hashCode()) {
                            case 1622626750:
                                if (var5.equals("Timerless7.16.2")) {
                                    var6 = 0;
                                }
                            default:
                                switch (var6) {
                                    case 0:
                                        e = MatrixTimerlessFlight.onEventSendPacketBlink(e);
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
        switch (var4) {
            case "Grim":
                String var10 = GMode.getCurrentMode();
                byte var11 = -1;
                switch (var10.hashCode()) {
                    case 68891525:
                        if (var10.equals("Glide")) {
                            var11 = 0;
                        }
                    default:
                        switch (var11) {
                            case 0:
                                e = GrimFlightGlide.onEventSendPacketCancel(e);
                                return;
                            default:
                                return;
                        }
                }
            case "Matrix":
                String var6 = MMode.getCurrentMode();
                switch (var6) {
                    case "Vanilla":
                    case "Vanilla2":
                        if (packetp instanceof PlayerMoveC2SPacket c03) {
                            if (c03.changesLook()) {
                                this.flytype = 1;
                                this.fixedyaw = c03.getYaw(pc.LastYaw);
                                this.fixedpitch = c03.getPitch(pc.LastPitch);
                            } else {
                                this.flytype = 0;
                            }

                            e.setCancelled(true);
                        }

                        if (packetp instanceof ClientCommandC2SPacket) {
                            e.setCancelled(true);
                        }

                        if (packetp instanceof PlayerInteractItemC2SPacket c082) {
                            e.setPacket(new PlayerInteractItemC2SPacket(c082.getHand(), c082.getSequence(), pc.LastYaw, pc.LastPitch));
                        }
                }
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
    }

    public static void jump() {
        canjump = true;
        mc.player.jump();
    }
}
