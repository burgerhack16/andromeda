package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.render.EventCameraPosUpdate;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.math.MathematicHelper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import java.util.ArrayDeque;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class LongJump extends Module {
    int index1 = 0;
    int index2 = 0;
    int index4 = 0;
    int index8 = 0;
    int index5 = 0;
    int groundstate = 0;
    Vec3d startpos;
    Vec3d startposcamera;
    double lastMotX = 0.0;
    double lastMotY = 0.0;
    double lastMotZ = 0.0;
    float prevYaw;
    float prevPitch;
    ArrayDeque<Packet> LatePacketss = new ArrayDeque<>();
    public static TimerHelper timerfromlastflaglong = new TimerHelper();
    int OldFlagskip = 0;
    boolean blinkpackets = false;
    public ModeSetting Mode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix");
    public NumberSetting boostMultiplier = new NumberSetting("Boost Speed", 0.3F, 0.1F, 1.0F, 0.1F, () -> this.Mode.currentMode.equals("Matrix Pearle"));
    public NumberSetting FFLT;
    public NumberSetting BHT;
    public NumberSetting MatrixBowBoost;
    public NumberSetting DashTicks;
    public NumberSetting DashTimer;
    public NumberSetting DashPackets;
    public NumberSetting NewFlagMotion;
    public static ModeSetting MMode;
    public static BooleanSetting FUGB;
    public static BooleanSetting FUG;
    public static BooleanSetting LF;
    public static BooleanSetting Ver188MM;
    public static BooleanSetting SaveTpAngle;
    public static BooleanSetting cameraspoof;
    public static BooleanSetting onlyforward;
    public static BooleanSetting AutoDisable = new BooleanSetting("Server Join Auto Disable", true, () -> true);
    public static BooleanSetting MotionReset;
    public static NumberSetting BstTicks1;
    public static NumberSetting BstTicks2;

    public LongJump() {
        super(
            "LongJump",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u043f\u0440\u044b\u0433\u0430\u0442\u044c \u043d\u0430 \u0431\u043e\u043b\u044c\u0448\u0443\u044e \u0434\u043b\u0438\u043d\u043d\u0443",
            Type.Movement
        );
        MMode = new ModeSetting(
            "Matrix Mode", "NewFlag", () -> this.Mode.currentMode.equals("Matrix"), "OldFlag", "NewFlag", "OldHighJump", "Bow", "Dash", "NewBoost"
        );
        this.NewFlagMotion = new NumberSetting("NewFlagMotion", 3.0F, 1.0F, 10.0F, 0.1F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("NewFlag"));
        SaveTpAngle = new BooleanSetting("SaveTpAngle", true, () -> MMode.isVisible() && MMode.currentMode.equals("NewFlag"));
        cameraspoof = new BooleanSetting("CameraSpoof", true, () -> MMode.isVisible() && MMode.currentMode.equals("NewFlag"));
        onlyforward = new BooleanSetting(
            "Only Forward", true, () -> MMode.isVisible() && (MMode.currentMode.equals("NewFlag") || MMode.currentMode.equals("NewBoost"))
        );
        BstTicks1 = new NumberSetting("Boost Ticks 1", 10.0F, 1.0F, 20.0F, 1.0F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("NewBoost"));
        BstTicks2 = new NumberSetting("Boost Ticks 2", 4.0F, 1.0F, 20.0F, 1.0F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("NewBoost"));
        Ver188MM = new BooleanSetting(
            "1.8.8",
            false,
            () -> MMode.isVisible()
                    && (
                        MMode.getCurrentMode().equals("OldHighJump")
                            || MMode.currentMode.equals("OldFlag")
                            || MMode.currentMode.equals("NewFlag")
                            || MMode.currentMode.equals("NewBoost")
                    )
        );
        FUGB = new BooleanSetting("Ground Boost", true, () -> MMode.currentMode.equals("OldFlag") && this.Mode.currentMode.equals("Matrix"));
        FUG = new BooleanSetting("Glide", true, () -> MMode.currentMode.equals("OldFlag") && this.Mode.currentMode.equals("Matrix"));
        this.FFLT = new NumberSetting(
            "Low Timer",
            0.5F,
            0.01F,
            4.0F,
            0.01F,
            () -> MMode.currentMode.equals("NewBoost")
                    || (MMode.currentMode.equals("OldFlag") || MMode.currentMode.equals("NewFlag")) && this.Mode.currentMode.equals("Matrix")
        );
        this.BHT = new NumberSetting(
            "Boost Timer",
            2.0F,
            1.0F,
            8.0F,
            0.01F,
            () -> (MMode.currentMode.equals("NewBoost") || MMode.currentMode.equals("NewFlag")) && this.Mode.currentMode.equals("Matrix")
        );
        LF = new BooleanSetting("Less Flag", false, () -> MMode.currentMode.equals("OldFlag") && this.Mode.currentMode.equals("Matrix"));
        MotionReset = new BooleanSetting("Motion Reset", true, () -> this.Mode.equals("Matrix") && MMode.equals("Bow"));
        this.MatrixBowBoost = new NumberSetting("Matrix Bow Boost", 0.3F, 0.05F, 0.35F, 0.01F, () -> this.Mode.currentMode.equals("Matrix Pearle"));
        this.DashTimer = new NumberSetting("DashTimer", 0.333F, 0.01F, 1.0F, 0.01F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("Dash"));
        this.DashTicks = new NumberSetting("DashTicks", 10.0F, 1.0F, 150.0F, 1.0F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("Dash"));
        this.DashPackets = new NumberSetting("DashPackets", 30.0F, 1.0F, 200.0F, 1.0F, () -> MMode.isVisible() && MMode.getCurrentMode().equals("Dash"));
        this.addSettings(
            new Setting[]{
                this.Mode,
                MMode,
                BstTicks1,
                BstTicks2,
                onlyforward,
                Ver188MM,
                SaveTpAngle,
                this.NewFlagMotion,
                this.BHT,
                cameraspoof,
                FUGB,
                FUG,
                this.FFLT,
                LF,
                this.MatrixBowBoost,
                this.boostMultiplier,
                MotionReset,
                this.DashTimer,
                this.DashTicks,
                this.DashPackets,
                AutoDisable
            }
        );
    }

    @EventTarget
    public void onEMI(EventMoveInput e) {
        String var2 = this.Mode.getCurrentMode();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case -1997372447:
                if (var2.equals("Matrix")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                        if (onlyforward.isEnabled()) {
                            String var4 = MMode.getCurrentMode();
                            switch (var4) {
                                case "NewFlag":
                                    if (this.index2 == 5) {
                                        e.setForward(true);
                                        e.setBackward(false);
                                        e.setSneak(false);
                                        e.setLeft(false);
                                        e.setRight(false);
                                        e.setSprint(true);
                                        e.setJump(false);
                                    }
                                    break;
                                case "NewBoost":
                                    if (this.index2 == 3) {
                                        e.setForward(true);
                                        e.setBackward(false);
                                        e.setSneak(false);
                                        e.setLeft(false);
                                        e.setRight(false);
                                        e.setSprint(true);
                                        e.setJump(false);
                                    }
                            }
                        }
                }
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        String var2 = this.Mode.getCurrentMode();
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
                            case -785521396:
                                if (var4.equals("NewFlag")) {
                                    var5 = 0;
                                }
                            default:
                                switch (var5) {
                                    case 0:
                                        if (mc.player == null) {
                                            this.state = false;
                                            this.onDisable();
                                        }
                                }
                        }
                    default:
                        if (this.groundstate == 1) {
                            mc.player.setOnGround(false);
                            this.groundstate = 0;
                        } else if (this.groundstate == 2) {
                            mc.player.setOnGround(true);
                            this.groundstate = 0;
                        }
                }
        }
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.Mode.getCurrentMode().equals("Matrix")) {
            String var3 = MMode.getCurrentMode();
            switch (var3) {
                case "OldFlag":
                    boolean iss121 = event.getPacket() instanceof ExplosionS2CPacket
                        || event.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId();
                    if (iss121) {
                        event.setCancelled(true);
                    }

                    if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
                        PlayerPositionLookS2CPacket s08 = (PlayerPositionLookS2CPacket)event.getPacket();
                        if (mc.player == null) {
                            this.state = false;
                            this.onDisable();
                            return;
                        }

                        if (this.OldFlagskip == 1) {
                            event.cancel();
                            this.OldFlagskip = 2;
                            mc.player
                                .setPosition(
                                    s08.change().position().x, s08.change().position().y, s08.change().position().z
                                );
                            timerfromlastflaglong.reset();
                            PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(s08.teleportId()));
                            if (Ver188MM.isEnabled()) {
                                PacketHelper.Values.sendPacket(
                                    new Full(
                                        s08.change().position().x,
                                        s08.change().position().y,
                                        s08.change().position().z,
                                        s08.change().yaw(),
                                        s08.change().pitch(),
                                        false,
                                        false
                                    ),
                                    10,
                                    true
                                );
                            }

                            if (!LF.isEnabled() && FUGB.isEnabled()) {
                                MoveUtil.smartstrafe(2.02);
                                mc.player.setOnGround(false);
                                MoveUtil.setmotY(0.42349);
                            } else if (!LF.isEnabled() && !FUGB.isEnabled()) {
                                MoveUtil.smartstrafe(1.98);
                                MoveUtil.setmotY(0.42349);
                            } else if (LF.isEnabled() && !FUGB.isEnabled()) {
                                MoveUtil.ssmartstrafe(1.14);
                                mc.player.setOnGround(false);
                                MoveUtil.setmotY(0.42349);
                            } else if (LF.isEnabled() && FUGB.isEnabled()) {
                                MoveUtil.ssmartstrafe(1.2);
                                MoveUtil.setmotY(0.42349);
                            }

                            if (Ver188MM.isEnabled()) {
                                MoveUtil.mult2ds(0.98);
                            }

                            this.index1 = 5;
                        }
                    }
                    break;
                case "NewBoost":
                    boolean iss127 = event.getPacket() instanceof ExplosionS2CPacket
                        || event.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId();
                    if (iss127) {
                        event.setCancelled(true);
                    }

                    if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
                        PlayerPositionLookS2CPacket s08xx = (PlayerPositionLookS2CPacket)event.getPacket();
                        if (mc.player == null || this.index5 > 1) {
                            this.state = false;
                            this.onDisable();
                            return;
                        }

                        event.cancel();
                        this.index2 = 0;
                        timerfromlastflaglong.reset();
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(s08xx.teleportId()));
                        if (Ver188MM.isEnabled()) {
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    s08xx.change().position().x,
                                    s08xx.change().position().y,
                                    s08xx.change().position().z,
                                    s08xx.change().yaw(),
                                    s08xx.change().pitch(),
                                    false,
                                    false
                                ),
                                10,
                                true
                            );
                        }

                        MoveUtil.setmotY(0.42);
                        double speed = MathematicHelper.getVecDist(
                                s08xx.change().position(),
                                new Vec3d(this.startpos.x, s08xx.change().position().y, this.startpos.z)
                            )
                            * 0.95;
                        mc.player
                            .setPosition(
                                s08xx.change().position().x, s08xx.change().position().y, s08xx.change().position().z
                            );
                        if (speed > 7.0) {
                            speed *= 0.95;
                        }

                        speed = Math.min(speed, 9.8);
                        MoveUtil.strafe(Ver188MM.isEnabled() ? speed * 0.97 : speed);
                        if (!onlyforward.isEnabled()) {
                            MoveUtil.smartstrafe();
                        }

                        this.index1 = 0;
                        TimerUtil.setTimerspeed(this.FFLT.getValue());
                        this.index5++;
                        if (this.index5 > 1 || BstTicks2.getValue() <= 0.0F) {
                            this.index2 = 3;
                        }
                    }
                    break;
                case "NewFlag":
                    boolean iss122 = event.getPacket() instanceof ExplosionS2CPacket
                        || event.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId();
                    if (iss122) {
                        event.setCancelled(true);
                    }

                    if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
                        PlayerPositionLookS2CPacket s08x = (PlayerPositionLookS2CPacket)event.getPacket();
                        if (mc.player == null) {
                            this.state = false;
                            this.onDisable();
                            return;
                        }

                        if (this.index2 == 4) {
                            event.cancel();
                            this.index2 = 5;
                            mc.player
                                .setPosition(
                                    s08x.change().position().x, s08x.change().position().y, s08x.change().position().z
                                );
                            timerfromlastflaglong.reset();
                            PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(s08x.teleportId()));
                            if (Ver188MM.isEnabled()) {
                                PacketHelper.Values.sendPacket(
                                    new Full(
                                        s08x.change().position().x,
                                        s08x.change().position().y,
                                        s08x.change().position().z,
                                        s08x.change().yaw(),
                                        s08x.change().pitch(),
                                        false,
                                        false
                                    ),
                                    10,
                                    true
                                );
                            }

                            MoveUtil.setmotY(0.42);
                            if (SaveTpAngle.isEnabled()) {
                                mc.player.setYaw(this.prevYaw);
                                mc.player.setPitch(this.prevPitch);
                            }

                            double speed = (double)this.NewFlagMotion.getValue();
                            MoveUtil.strafe(Ver188MM.isEnabled() ? speed * 0.97 : speed);
                            if (!onlyforward.isEnabled()) {
                                MoveUtil.smartstrafe();
                            }

                            this.index1 = 0;
                            TimerUtil.setTimerspeed(this.FFLT.getValue());
                        } else if (this.index2 < 4) {
                            this.LatePacketss.clear();
                            this.state = false;
                            this.onDisable();
                        }
                    }
                    break;
                case "Bow":
                    boolean iss12 = event.getPacket() instanceof ExplosionS2CPacket
                        || event.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId();
                    if (iss12) {
                        event.cancel();
                    }
                    break;
                case "Dash":
                    boolean iss123 = event.getPacket() instanceof ExplosionS2CPacket
                        || event.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId();
                    if (iss123) {
                        event.cancel();
                    }
            }
        }
    }

    @EventTarget
    public void onPreUpdate(EventPreMotion event) {
        String longMode = this.Mode.getOptions();
        this.setSuffix(longMode);
        String var3 = this.Mode.getCurrentMode();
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
                        switch (var5) {
                            case "OldFlag":
                                if (this.index1 == 2 && FUGB.isEnabled()) {
                                    event.setOnGround(true);
                                }

                                if (this.index1 == 3 && !FUGB.isEnabled() && !LF.isEnabled()) {
                                    event.setOnGround(false);
                                }

                                if (this.index1 == 4 && !FUGB.isEnabled() && this.OldFlagskip == 2) {
                                    event.setOnGround(true);
                                }
                                break;
                            case "NewFlag":
                                if (this.index2 >= 1 && this.index2 <= 5 && this.index1 >= 0) {
                                    event.setOnGround(false);
                                    this.groundstate = 1;
                                }
                                break;
                            case "NewBoost":
                                if (this.index1 >= 0) {
                                    event.setOnGround(false);
                                    this.groundstate = 1;
                                }
                                break;
                            case "Bow":
                                event.setPitch(-89.9F);
                        }
                }
        }
    }

    @EventTarget
    public void onPrePacket(EventSendPacketCancel e) {
        Packet<?> packetp = e.getPacket();
        PacketHelper.Values pc = Client.instance.packet;
        String var4 = this.Mode.getCurrentMode();
        switch (var4) {
            case "Matrix":
                String var6 = MMode.getCurrentMode();
                switch (var6) {
                    case "NewBoost":
                        if (!e.isCancelled() && this.index2 == 1 && this.index1 >= 2 && packetp instanceof PlayerMoveC2SPacket) {
                            e.cancel();
                        }
                        break;
                    case "OldFlag":
                        if (!e.isCancelled() && this.OldFlagskip == 1 && this.index8 >= 2) {
                            e.cancel();
                        }
                        break;
                    case "NewFlag":
                        if (!(packetp instanceof KeepAliveC2SPacket)
                            && !e.isCancelled()
                            && (this.index2 == 4 && this.index8 <= 2 || this.index2 == 3)
                            && e.getPermissionidstate() < 5) {
                            e.cancel();
                        }
                        break;
                    case "Bow":
                        if (this.index4 == 0) {
                            if (packetp instanceof Full c06) {
                                e.setPacket(
                                    new Full(
                                        c06.getX(pc.LastPosX),
                                        c06.getY(pc.LastPosY),
                                        c06.getZ(pc.LastPosZ),
                                        c06.getYaw(pc.LastYaw),
                                        (float)(-89.9 + Math.random()),
                                        c06.isOnGround(),
                                        c06.horizontalCollision()
                                    )
                                );
                            }

                            if (packetp instanceof LookAndOnGround c05) {
                                e.setPacket(
                                    new Full(
                                        pc.LastPosX,
                                        pc.LastPosY,
                                        pc.LastPosZ,
                                        c05.getYaw(pc.LastYaw),
                                        (float)(-89.9 + Math.random()),
                                        c05.isOnGround(),
                                        c05.horizontalCollision()
                                    )
                                );
                            }

                            if (packetp instanceof PlayerInteractItemC2SPacket c082) {
                                e.setPacket(new PlayerInteractItemC2SPacket(c082.getHand(), c082.getSequence(), c082.getYaw(), (float)(-89.9 + Math.random())));
                            }
                        }
                        break;
                    case "Dash":
                        if (packetp instanceof PlayerMoveC2SPacket && e.getPermissionidstate() < 5) {
                            e.cancel();
                        }

                        if (packetp instanceof PlayerInteractItemC2SPacket c082) {
                            e.setPacket(new PlayerInteractItemC2SPacket(c082.getHand(), c082.getSequence(), pc.LastYaw, pc.LastPitch));
                        }
                }
        }
    }

    @EventTarget
    public void onPrePacket(EventSendPacketBlink e) {
        Packet<?> packetp = e.getPacket();
        PacketHelper.Values pc = Client.instance.packet;
        String var4 = this.Mode.getCurrentMode();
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
                            case -785521396:
                                if (var6.equals("NewFlag")) {
                                    var7 = 0;
                                }
                            default:
                                switch (var7) {
                                    case 0:
                                        if (!(packetp instanceof KeepAliveC2SPacket)
                                            && this.index2 < 4
                                            && e.getPermissionidstate() < 5
                                            && !e.isCanceled()
                                            && this.state
                                            && this.LatePacketss.size() < 200) {
                                            e.cancel();
                                            this.LatePacketss.add(packetp);
                                        }
                                }
                        }
                }
        }
    }

    @EventTarget
    public void onMove(EventOnMovePost event) {
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)MinecraftClient.getInstance().player.getYaw());
        if (MoveUtil.getdir() != -1.0F) {
            yawt = Math.toRadians((double)MoveUtil.getdir());
        }

        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        double mult = 0.06249;
        String var11 = this.Mode.getCurrentMode();
        switch (var11) {
            case "Matrix":
                String var13 = MMode.getCurrentMode();
                switch (var13) {
                    case "Dash":
                        TimerUtil.setTimerspeed(this.DashTimer.getValue());

                        for (int i = 0; (float)i < this.DashPackets.getValue(); i++) {
                            EntityUtil.dtp(MoveUtil.getmovedir3(mc.player.getYaw(), mc.player.getPitch(), mult));
                            Disabler.savedabusepacket--;
                            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                            PacketHelper.Values.sendPacket(
                                new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, false),
                                10,
                                true
                            );
                        }

                        pc.LastPosX = mc.player.getX();
                        pc.LastPosY = mc.player.getY();
                        pc.LastPosZ = mc.player.getZ();
                        this.index1++;
                        MoveUtil.stop3();
                        if ((float)this.index1 >= this.DashTicks.getValue()) {
                            this.toggle();
                        }
                        break;
                    case "NewFlag":
                        if (mc.player.verticalCollision && this.index2 == 0) {
                            this.index2 = 1;
                        }

                        if (this.LatePacketss.size() > 180) {
                            mc.player.setPosition(this.startpos);
                            this.LatePacketss.clear();
                            this.state = false;
                            this.onDisable();
                            return;
                        }

                        if (ACUtil.isground()) {
                            this.index5++;
                        } else {
                            this.index5 = 0;
                        }

                        boolean ongr = this.index5 > 1;
                        if (this.index2 == 1) {
                            if (this.index1 == 0) {
                                this.startpos = mc.player.getPos();
                                this.startposcamera = mc.gameRenderer.getCamera().getPos();
                                mc.player.jump();
                                if (SaveTpAngle.isEnabled()) {
                                    this.prevPitch = mc.player.getPitch();
                                    this.prevYaw = mc.player.getYaw();
                                }
                            } else {
                                MoveUtil.minsmartstrafe(0.2);
                            }

                            TimerUtil.setTimerspeed(this.BHT.getValue());
                            MoveUtil.addmotY(0.00345);
                            double diff = MathematicHelper.getVecDist(
                                new Vec3d(this.startpos.x, 0.0, this.startpos.z),
                                new Vec3d(
                                    mc.player.getX() - mc.player.getVelocity().x,
                                    0.0,
                                    mc.player.getZ() - mc.player.getVelocity().z
                                )
                            );
                            diff *= 0.95;
                            if (diff > (double)this.NewFlagMotion.getValue() && ((double)this.NewFlagMotion.getValue() < 3.1 || ongr)) {
                                MoveUtil.stop3();
                                this.index2 = 3;
                                this.pushPackets();
                                TimerUtil.reset();
                                if (this.LatePacketss.size() == 0) {
                                    this.index2 = 4;
                                    if (ongr) {
                                        PacketHelper.Values.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision), 10, true);
                                    }

                                    this.index4 = ongr ? 1 : 2;
                                    double mts = pc.lastVeltimer.hasTimeElapsed(2000L, false) ? 1.0 : 2.5;
                                    PacketHelper.Values.sendPacket(
                                        new PositionAndOnGround(
                                            mc.player.getX() + xt * mts,
                                            mc.player.getY() + 0.42,
                                            mc.player.getZ() + zt * mts,
                                            false,
                                            false
                                        ),
                                        10,
                                        true
                                    );
                                    TimerUtil.setTimerspeed(this.FFLT.getValue());
                                }
                            }

                            this.index1++;
                        } else if (this.index2 == 3) {
                            MoveUtil.stop3();
                            TimerUtil.reset();
                            this.pushPackets();
                            if (this.LatePacketss.size() == 0 && ((double)this.NewFlagMotion.getValue() < 3.1 || ongr)) {
                                this.index2 = 4;
                                if (ongr) {
                                    PacketHelper.Values.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision), 10, true);
                                }

                                this.index4 = ongr ? 1 : 2;
                                double mts = pc.lastVeltimer.hasTimeElapsed(2000L, false) ? 1.0 : 2.5;
                                PacketHelper.Values.sendPacket(
                                    new PositionAndOnGround(
                                        mc.player.getX() + xt * mts,
                                        mc.player.getY() + 0.42,
                                        mc.player.getZ() + zt * mts,
                                        false,
                                        false
                                    ),
                                    10,
                                    true
                                );
                                TimerUtil.setTimerspeed(this.FFLT.getValue());
                            }
                        } else if (this.index2 == 4) {
                            this.index8++;
                        } else if (this.index2 == 5) {
                            TimerUtil.setTimerspeed(this.FFLT.getValue());
                            if (this.index1 >= 40 || mc.player.verticalCollision) {
                                this.state = false;
                                this.onDisable();
                            }

                            if (onlyforward.isEnabled()) {
                                MoveUtil.strafe();
                            }

                            MoveUtil.addmotY(pc.lastVeltimer.hasTimeElapsed(2000L, false) ? 0.00345 : 0.0);
                            this.index1++;
                        }
                        break;
                    case "NewBoost":
                        if (this.index2 == 0) {
                            if (this.index1 == 0 && mc.player.isOnGround() && ACUtil.isground()) {
                                mc.player.jump();
                            }

                            TimerUtil.setTimerspeed(this.BHT.getValue());
                            double val = this.index5 > 0 ? (double)BstTicks2.getValue() : (double)BstTicks1.getValue();
                            if ((double)this.index1 >= val) {
                                this.startpos = mc.player.getPos();
                                mc.player.jump();
                                MoveUtil.strafe(5.0);
                                this.index2 = 1;
                                this.index1 = 0;
                            }
                        } else if (this.index2 == 1) {
                            MoveUtil.stop3();
                        } else if (this.index2 == 3) {
                            TimerUtil.setTimerspeed(this.FFLT.getValue());
                            if (this.index1 > 40 || mc.player.verticalCollision) {
                                this.state = false;
                                this.onDisable();
                                return;
                            }

                            if (onlyforward.isEnabled()) {
                                MoveUtil.strafe();
                            }

                            MoveUtil.addmotY(pc.lastVeltimer.hasTimeElapsed(2000L, false) ? 0.00345 : 0.0);
                        }

                        this.index1++;
                        break;
                    case "OldFlag":
                        int tickstostart = 3;
                        if (this.index1 < tickstostart) {
                            if (FUGB.isEnabled() && this.index4 == 0) {
                                if (!ACUtil.ismatrixonground()) {
                                    this.index1 = tickstostart;
                                } else {
                                    if (this.index1 == 0) {
                                        MoveUtil.setmotY(0.42349);
                                    }

                                    if (LF.isEnabled() && this.index1 > 1) {
                                        this.index4 = 1;
                                        this.index1 = tickstostart;
                                    }

                                    if (this.index4 == 0) {
                                        if (this.index1 == 1) {
                                            MoveUtil.addmotY(0.00349);
                                            MoveUtil.strafe(0.04);
                                        }

                                        if (this.index1 == 2) {
                                            MoveUtil.setmotY(0.42349);
                                            mc.player.setOnGround(true);
                                            MoveUtil.strafe(0.02);
                                        }
                                    }
                                }
                            } else if (this.index1 <= 0) {
                                this.index1 = tickstostart - 1;
                            }
                        }

                        if (this.index1 == tickstostart) {
                            MoveUtil.ssmartstrafe(1.999);
                            MoveUtil.setmotY(0.42);
                            this.OldFlagskip = 1;
                            pc.LastTpNum++;
                            if (!LF.isEnabled()) {
                                mc.player.setOnGround(false);
                            }

                            TimerUtil.setTimerspeed(this.FFLT.getValue());
                        }

                        if (this.index1 > tickstostart && this.OldFlagskip == 1) {
                            MoveUtil.stop3();
                        }

                        if (this.index1 == 15 && FUG.isEnabled()) {
                            MoveUtil.setmotY(0.0);
                        }

                        if (this.index1 >= 16 + tickstostart) {
                            this.state = false;
                            this.onDisable();
                        }

                        if (this.OldFlagskip == 2 && !timerfromlastflaglong.hasTimeElapsed(1300L, false)) {
                            MoveUtil.smartstrafe();
                        }

                        if (this.index1 != 4) {
                            this.index1++;
                        }

                        if (this.OldFlagskip == 1) {
                            this.index8++;
                        }
                        break;
                    case "OldHighJump":
                        if (this.index1 == 0) {
                            PacketHelper.Values.sendPacket(
                                new PositionAndOnGround(pc.LastPosX + xt * 1.999, pc.LastPosY, pc.LastPosZ + zt * 1.999, false, mc.player.horizontalCollision), 10
                            );
                            Disabler.savedabusepacket--;
                            pc.LastTpNum++;
                            PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                            Client.instance
                                .flagsch
                                .getFlags()
                                .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, false));
                            mc.player.setPosition(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ);
                            if (Ver188MM.isEnabled()) {
                                PacketHelper.Values.sendPacket(
                                    new PositionAndOnGround(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, false, mc.player.horizontalCollision), 10, true
                                );
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, true, false));
                            }

                            MoveUtil.setmotY(0.9995);
                            MoveUtil.smartstrafe(1.999);
                            TimerUtil.setTimerspeed(0.5F);
                            mc.player.setOnGround(false);
                            timerfromlastflaglong.reset();
                            this.index2 = 1;
                        }

                        if (this.index1 == 5 && TimerUtil.getTimerspeed() == 0.5F) {
                            TimerUtil.reset();
                        }

                        if (mc.player.verticalCollision && this.index1 > 3) {
                            this.state = false;
                            this.onDisable();
                        }

                        this.index1++;
                        break;
                    case "Bow":
                        if (mc.player.isOnGround() && mc.player.verticalCollision) {
                            mc.player.jump();
                        }

                        if (pc.lastVeltimer.hasTimeElapsed(110L, false) && !pc.lastVeltimer.hasTimeElapsed(1260L, false)) {
                            MoveUtil.setmotY(mc.player.getVelocity().getY() < 0.0 ? -0.01 : mc.player.getVelocity().getY());
                            if (this.index4 == 0) {
                                this.index2 = 0;
                                this.index4 = 1;
                                MoveUtil.setmotXZ(this.lastMotX * 0.9, this.lastMotZ * 0.9);
                            }

                            if (this.index2 > 1) {
                                MoveUtil.addmotX(xt * (double)this.MatrixBowBoost.getValue());
                                MoveUtil.addmotZ(zt * (double)this.MatrixBowBoost.getValue());
                            }

                            MoveUtil.smartstrafe();
                            this.lastMotX = mc.player.getVelocity().getX();
                            this.lastMotZ = mc.player.getVelocity().getZ();
                            this.index2++;
                        } else if (mc.player.getVelocity().getY() < 0.0) {
                            this.index4 = 0;
                            MoveUtil.stop3();
                        }
                }
        }
    }

    @EventTarget
    public void camerada(EventCameraPosUpdate e) {
        PacketHelper.Values pc = Client.instance.packet;
        String var3 = this.Mode.getCurrentMode();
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
                            case -785521396:
                                if (var5.equals("NewFlag")) {
                                    var6 = 0;
                                }
                            default:
                                switch (var6) {
                                    case 0:
                                        if (this.index2 != 5 && cameraspoof.isEnabled()) {
                                            e.setPosition(
                                                new Vec3d(this.startposcamera.x, this.startposcamera.y, this.startposcamera.z)
                                            );
                                        }
                                }
                        }
                }
        }
    }

    public void pushPackets() {
        PacketHelper.Values pc = Client.instance.packet;
        int j = 0;
        int sizee = this.LatePacketss.size() > 45 ? 15 : 10;

        for (Packet pp : this.LatePacketss) {
            if (j >= sizee) {
                break;
            }

            PacketHelper.Values.sendPacket(pp, 10, true);
            j++;
        }

        for (int i = 0; i < sizee && this.LatePacketss.size() > 0; i++) {
            this.LatePacketss.removeFirst();
        }
    }

    @Override
    public void onEnable() {
        this.blinkpackets = false;
        this.groundstate = 0;
        this.LatePacketss.clear();
        this.index4 = 0;
        this.index8 = 0;
        this.index1 = 0;
        this.index2 = 0;
        this.index5 = 0;
        this.OldFlagskip = 0;
        if (mc.player != null) {
            this.startpos = mc.player.getPos();
            this.lastMotX = mc.player.getVelocity().x;
            this.lastMotY = mc.player.getVelocity().y;
            this.lastMotZ = mc.player.getVelocity().z;
        }

        if (mc.gameRenderer.getCamera() != null) {
            this.startposcamera = mc.gameRenderer.getCamera().getPos();
        }

        TimerUtil.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.reset();
        if (this.Mode.getCurrentMode().equals("Matrix")) {
            if (MMode.getCurrentMode().equals("Bow")) {
                if (MotionReset.isEnabled()) {
                    MoveUtil.stop3();
                }
            } else if (MMode.getCurrentMode().equals("Dash")) {
                MoveUtil.setmotXYZ(this.lastMotX, this.lastMotY, this.lastMotZ);
            } else if (MMode.getCurrentMode().equals("NewFlag")) {
                this.LatePacketss.clear();
            }
        }

        this.pushPackets();
        super.onDisable();
    }
}
