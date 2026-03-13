package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.velocities.VelocityBoost;
import base.client.feature.impl.combat.velocities.VelocityIgnoreHorizontal;
import base.client.feature.impl.combat.velocities.VelocityLegit;
import base.client.feature.impl.combat.velocities.VelocityMatrix;
import base.client.feature.impl.combat.velocities.VelocityMotMatrix;
import base.client.feature.impl.combat.velocities.VelocityMotMatrix2;
import base.client.feature.impl.combat.velocities.VelocityNoKB;
import base.client.feature.impl.combat.velocities.VelocityPolarTest;
import base.client.feature.impl.combat.velocities.VelocityReverse;
import base.client.feature.impl.combat.velocities.grim.VelocityGrim2371;
import base.client.feature.impl.combat.velocities.grim.VelocityGrim2372;
import base.client.feature.impl.movement.Flight;
import base.client.feature.impl.movement.Speed;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;

public class Velocity extends Module {
    public static int ticks = 0;
    public static int polarticks = 0;
    public static int skippedvelos = 0;
    public static boolean modifynexts12 = false;
    public static int flagskip = 0;
    public static double prevvelmotX = 0.0;
    public static double prevvelmotZ = 0.0;
    public static Vec3d prevMot = Vec3d.ZERO;
    public static TimerHelper veltimer = new TimerHelper();
    public static BooleanSetting triggerVelAfterHP = new BooleanSetting("Damage Check", false, () -> true);
    public static BooleanSetting cancelOtherDamage;
    public static ModeSetting velocityMode;
    public static ModeSetting GrimMode;
    public static ModeSetting MatrixMode;
    public static ModeSetting PolarMode;
    public static BooleanSetting LegitJump;
    public static ModeSetting LJM;
    public static NumberSetting LegitJJumps;
    public static NumberSetting LegitJChance;
    public static BooleanSetting DoubleReduce;
    public static ModeSetting DRM;
    public static NumberSetting LegitReduceMult;
    public static BooleanSetting LegitTimer;
    public static NumberSetting LegitTimerVal;
    public static NumberSetting LegitTimerTicks;
    public static NumberSetting revtick = new NumberSetting("Reverse Tick", 1.0F, 0.0F, 10.0F, 1.0F, () -> velocityMode.getCurrentMode().equals("Reverse"));
    public static NumberSetting revmult = new NumberSetting("Reverse Mult", 0.7F, 0.0F, 5.0F, 0.01F, () -> velocityMode.getCurrentMode().equals("Reverse"));
    public static BooleanSetting reverseStrafe = new BooleanSetting("Reverse Strafe", true, () -> velocityMode.getCurrentMode().equals("Reverse"));
    public static BooleanSetting DownMR = new BooleanSetting("LowMotionY ", true, () -> velocityMode.getCurrentMode().equals("Reverse"));
    public static NumberSetting LTimeFromKB = new NumberSetting(
        "Time From KB", 100.0F, 50.0F, 2000.0F, 1.0F, () -> DRM.isVisible() && DRM.getCurrentMode().equals("Simple1")
    );
    public static NumberSetting LTimeFromLastAttack = new NumberSetting(
        "Time From Last Attack",
        100.0F,
        50.0F,
        2000.0F,
        1.0F,
        () -> DRM.isVisible() && (DRM.getCurrentMode().equals("Simple1") || DRM.getCurrentMode().equals("Simple2"))
    );
    public static ModeSetting BstMode;
    public static NumberSetting MultBst;
    public static NumberSetting MotionBst;
    public static NumberSetting BstTicks;
    public static NumberSetting SimpleHor;
    public static NumberSetting SimpleVer;
    public static int jumpcounter = 0;
    public static int ticksfromkb = 0;
    public static boolean wasdamage = false;

    public Velocity() {
        super(
            "Velocity",
            "\u0423\u043c\u0435\u043d\u044c\u0448\u0430\u0435\u0442 \u043a\u043d\u043e\u043a\u0431\u044d\u043a \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435",
            Type.Combat
        );
        velocityMode = new ModeSetting(
            "Mode",
            "Ignore Horizontal",
            () -> true,
            "Matrix",
            "Reverse",
            "BlockmcNoKB",
            "Ignore Horizontal",
            "Boost",
            "NoKB",
            "Legit",
            "Simple",
            "Grim",
            "Polar"
        );
        GrimMode = new ModeSetting("Grim Mode", "2.3.71", () -> velocityMode.getCurrentMode().equals("Grim"), "2.3.71", "2.3.72", "Simple");
        MatrixMode = new ModeSetting("Matrix Mode", "Motion1", () -> velocityMode.getCurrentMode().equals("Matrix"), "Motion1", "Motion1", "Motion2", "Packet");
        PolarMode = new ModeSetting("Polar Mode", "Test", () -> velocityMode.getCurrentMode().equals("Polar"), "Test");
        cancelOtherDamage = new BooleanSetting("Cancel Other Damage", true, () -> true);
        SimpleHor = new NumberSetting("Simple Horizontal", 100.0F, 0.0F, 300.0F, 1.0F, () -> velocityMode.getCurrentMode().equals("Simple"));
        SimpleVer = new NumberSetting("Simple Vertical", 100.0F, 0.0F, 300.0F, 1.0F, () -> velocityMode.getCurrentMode().equals("Simple"));
        boolean boostmode = velocityMode.getCurrentMode().equals("Ignore Horizontal") || velocityMode.getCurrentMode().equals("Boost");
        BstMode = new ModeSetting("Boost Mode", "Mult", () -> boostmode, "Motion", "Mult");
        MultBst = new NumberSetting("Mult Boost", 1.0F, 1.0F, 3.0F, 0.1F, () -> boostmode && BstMode.getCurrentMode().equals("Mult"));
        MotionBst = new NumberSetting("Motion Boost", 0.3F, 0.0F, 1.0F, 0.01F, () -> boostmode && BstMode.getCurrentMode().equals("Motion"));
        BstTicks = new NumberSetting("Boost Ticks", 1.0F, 1.0F, 10.0F, 1.0F, () -> boostmode);
        LegitJump = new BooleanSetting("Legit Jump", true, () -> velocityMode.getCurrentMode().equals("Legit"));
        LJM = new ModeSetting("Legit Jump Chance Mode", "Jumps", () -> LegitJump.isVisible() && LegitJump.isEnabled(), "Jumps", "Chance");
        LegitJJumps = new NumberSetting("Jumps", 2.0F, 1.0F, 10.0F, 1.0F, () -> LJM.isVisible() && LJM.getCurrentMode().equals("Jumps"));
        LegitJChance = new NumberSetting("Jump chance", 50.0F, 1.0F, 100.0F, 1.0F, () -> LJM.isVisible() && LJM.getCurrentMode().equals("Chance"));
        DoubleReduce = new BooleanSetting("Double Reduce", true, () -> velocityMode.getCurrentMode().equals("Legit"));
        DRM = new ModeSetting("Double Reduce Mode", "Simple1", () -> DoubleReduce.isVisible() && DoubleReduce.isEnabled(), "Simple1", "Simple2");
        LegitReduceMult = new NumberSetting("LegitReduceMult", 0.6F, 0.0F, 2.0F, 0.05F, () -> DRM.isVisible());
        LegitTimer = new BooleanSetting("Use Timer", true, () -> velocityMode.getCurrentMode().equals("Legit"));
        LegitTimerVal = new NumberSetting("Timer", 1.1F, 0.25F, 3.0F, 0.05F, () -> velocityMode.getCurrentMode().equals("Legit") && LegitTimer.isEnabled());
        LegitTimerTicks = new NumberSetting(
            "Timer Ticks", 1.0F, 1.0F, 10.0F, 1.0F, () -> velocityMode.getCurrentMode().equals("Legit") && LegitTimer.isEnabled()
        );
        this.addSettings(
            new Setting[]{
                velocityMode,
                GrimMode,
                MatrixMode,
                PolarMode,
                triggerVelAfterHP,
                SimpleHor,
                SimpleVer,
                BstMode,
                MotionBst,
                MultBst,
                BstTicks,
                LegitJump,
                LJM,
                LegitJJumps,
                LegitJChance,
                LegitTimer,
                LegitTimerVal,
                LegitTimerTicks,
                DoubleReduce,
                LegitReduceMult,
                DRM,
                LTimeFromKB,
                LTimeFromLastAttack,
                revtick,
                revmult,
                reverseStrafe,
                DownMR,
                cancelOtherDamage
            }
        );
    }

    @Override
    public void onEnable() {
        ticks = 0;
        prevMot = Vec3d.ZERO;
        jumpcounter = 0;
        flagskip = 0;
        prevvelmotX = 0.0;
        prevvelmotZ = 0.0;
        wasdamage = false;
        modifynexts12 = false;
        polarticks = 0;
        skippedvelos = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost e) {
        String mode = velocityMode.getCurrentMode();
        if (mode.equals("Legit")) {
            e = VelocityLegit.proccesPacket(e);
        }
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        String mode = velocityMode.getCurrentMode();
        if (!Client.instance.featureManager.getModuleByClass(Flight.class).getState()) {
            if (e.getPacket() instanceof PlayerPositionLookS2CPacket) {
                PlayerPositionLookS2CPacket s08 = (PlayerPositionLookS2CPacket)e.getPacket();
                if (flagskip > 0) {
                    e.setCancelled(true);
                    flagskip--;
                    return;
                }
            }

            boolean iss12 = e.getPacket() instanceof ExplosionS2CPacket
                || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == mc.player.getId();
            if (iss12) {
                pc.lastVeltimer.reset();
                if (Client.instance.featureManager.getModuleByClass(Speed.class).getState() && Speed.Ver188MM.isVisible()) {
                    e.cancel();
                    return;
                }

                if (mc.player.getY() < -30.0) {
                    return;
                }
            }

            double yawt = Math.toRadians((double)mc.player.getYaw());
            yawt = Math.toRadians((double)MoveUtil.getdir());
            double xt = -Math.sin(yawt);
            double zt = Math.cos(yawt);
            if (MoveUtil.getdir() == -1.0F) {
                xt = 0.0;
                zt = 0.0;
            }

            if (e.getPacket() instanceof HealthUpdateS2CPacket) {
                HealthUpdateS2CPacket shu = (HealthUpdateS2CPacket)e.getPacket();
                if (shu.getHealth() < mc.player.getHealth()) {
                    wasdamage = true;
                }
            } else {
                if (cancelOtherDamage.isEnabled() && e.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                    if (mc.player.getStatusEffects().size() > 0) {
                        for (StatusEffectInstance mobeffectinstance : mc.player.getStatusEffects()) {
                            if (mobeffectinstance.getEffectType().equals(StatusEffects.POISON) || mobeffectinstance.getEffectType().equals(StatusEffects.WITHER)) {
                                e.cancel();
                                return;
                            }
                        }
                    }

                    if (mc.player.isOnFire() || mc.player.getY() < 0.0) {
                        e.cancel();
                        return;
                    }
                }

                if (!e.isCancelled() && (wasdamage || !triggerVelAfterHP.isEnabled()) && iss12) {
                    veltimer.reset();
                    ticksfromkb = 0;
                    wasdamage = false;
                    switch (mode) {
                        case "Grim":
                            String var30 = GrimMode.getCurrentMode();
                            switch (var30) {
                                case "2.3.71":
                                    e = VelocityGrim2371.proccesPacketPre(e);
                                    return;
                                case "2.3.72":
                                    e = VelocityGrim2372.proccesPacketPre(e);
                                    return;
                                default:
                                    return;
                            }
                        case "Polar":
                            String var29 = PolarMode.getCurrentMode();
                            byte var32 = -1;
                            switch (var29.hashCode()) {
                                case 2603186:
                                    if (var29.equals("Test")) {
                                        var32 = 0;
                                    }
                                default:
                                    switch (var32) {
                                        case 0:
                                            e = VelocityPolarTest.proccesPacketPre(e);
                                            return;
                                        default:
                                            return;
                                    }
                            }
                        case "Legit":
                            e = VelocityLegit.proccesPacketPre(e);
                            break;
                        case "NoKB":
                            if ((e.getPacket() instanceof EntityVelocityUpdateS2CPacket || e.getPacket() instanceof ExplosionS2CPacket)
                                && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == mc.player.getId()) {
                                e = VelocityNoKB.proccesPacket(e);
                            }
                            break;
                        case "Matrix":
                            String var28 = MatrixMode.getCurrentMode();
                            switch (var28) {
                                case "Motion1":
                                    if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                                        e = VelocityMotMatrix.proccesPacket(e, xt, zt);
                                    }

                                    return;
                                case "Motion2":
                                    if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                                        e = VelocityMotMatrix2.proccesPacket(e);
                                    }

                                    return;
                                case "Packet":
                                    if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                                        e = VelocityMatrix.proccesPacket(e);
                                    }

                                    return;
                                default:
                                    return;
                            }
                        case "BlockmcNoKB":
                            e.cancel();
                            PlayerInput ff = mc.player.input.playerInput;
                            PacketHelper.Values.sendPacket(
                                new PlayerInputC2SPacket(
                                    new PlayerInput(ff.forward(), ff.backward(), ff.left(), ff.right(), ff.jump(), true, ff.sprint())
                                )
                            );
                            PacketHelper.Values.sendPacket(
                                new PlayerInputC2SPacket(
                                    new PlayerInput(ff.forward(), ff.backward(), ff.left(), ff.right(), ff.jump(), false, ff.sprint())
                                )
                            );
                            break;
                        case "Ignore Horizontal":
                            if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                                e = VelocityIgnoreHorizontal.proccesPacket(e);
                            }
                            break;
                        case "Simple":
                            if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                                EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)e.getPacket();
                                e.setPacket(
                                    new EntityVelocityUpdateS2CPacket(
                                        mc.player.getId(),
                                        new Vec3d(
                                            1.0 - s12.getVelocityX() * (double)SimpleHor.getValue() / 100.0,
                                            s12.getVelocityY() * (double)(1.0F - SimpleVer.getValue() / 100.0F),
                                            1.0 - s12.getVelocityZ() * (double)SimpleHor.getValue() / 100.0
                                        )
                                    )
                                );
                                e.cancel();
                            }
                    }
                }
            }
        }
    }

    @EventTarget
    public void Tick(EventTick e) {
        String mode = velocityMode.getCurrentMode();
        byte var4 = -1;
        switch (mode.hashCode()) {
            case 2228079:
                if (mode.equals("Grim")) {
                    var4 = 0;
                }
            default:
                switch (var4) {
                    case 0:
                        String var5 = GrimMode.getCurrentMode();
                        switch (var5) {
                            case "2.3.71":
                                VelocityGrim2371.proccesPacketsend();
                                break;
                            case "2.3.72":
                                VelocityGrim2372.proccesPacketsend();
                        }
                }
        }
    }

    @EventTarget
    public void esend(EventSendPacketCancel e) {
        String mode = velocityMode.getCurrentMode();
        byte var4 = -1;
        switch (mode.hashCode()) {
            case 2228079:
                if (mode.equals("Grim")) {
                    var4 = 0;
                }
            default:
                switch (var4) {
                    case 0:
                        String var5 = GrimMode.getCurrentMode();
                        switch (var5) {
                            case "2.3.71":
                                e = VelocityGrim2371.proccesPacketsend(e);
                                break;
                            case "2.3.72":
                                e = VelocityGrim2372.proccesPacketsend(e);
                        }
                }
        }
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        PacketHelper.Values pc = Client.instance.packet;
        String mode = velocityMode.getCurrentMode();
        this.setSuffix(mode);
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            xt = 0.0;
            zt = 0.0;
        }

        label65:
        switch (mode) {
            case "Grim":
                String var16 = GrimMode.getCurrentMode();
                switch (var16) {
                    case "2.3.71":
                        VelocityGrim2371.proccesMove();
                        break label65;
                    case "2.3.72":
                        VelocityGrim2371.proccesMove();
                    default:
                        break label65;
                }
            case "Boost":
                VelocityBoost.proccesMove(yawt, xt, zt);
                break;
            case "Ignore Horizontal":
                VelocityIgnoreHorizontal.proccesMove(yawt, xt, zt);
                break;
            case "Reverse":
                VelocityReverse.proccesMove(yawt, xt, zt);
                break;
            case "Legit":
                VelocityLegit.proccesMove(yawt, xt, zt);
                break;
            case "Polar":
                String var15 = PolarMode.getCurrentMode();
                byte var17 = -1;
                switch (var15.hashCode()) {
                    case 2603186:
                        if (var15.equals("Test")) {
                            var17 = 0;
                        }
                    default:
                        switch (var17) {
                            case 0:
                                VelocityPolarTest.proccesMove(yawt, xt, zt);
                        }
                }
            case "MotMatrix":
            default:
                break;
            case "Matrix":
                String var12 = MatrixMode.getCurrentMode();
                byte var13 = -1;
                switch (var12.hashCode()) {
                    case -1388458213:
                        if (var12.equals("Motion1")) {
                            var13 = 0;
                        }
                    default:
                        switch (var13) {
                            case 0:
                                VelocityMotMatrix.proccesMove();
                        }
                }
        }

        ticksfromkb++;
    }

    public static boolean isgoodmotion() {
        return RotationUtils.yawdiff(MoveUtil.getdir(true), MoveUtil.getmovedir()) < 45.0F;
    }

    public static boolean legitjump() {
        if (LJM.getCurrentMode().equals("Jumps")) {
            jumpcounter++;
            if ((float)jumpcounter >= LegitJJumps.getValue()) {
                mc.player.jump();
                jumpcounter = 0;
                return true;
            }
        } else {
            if (Math.random() * 100.0 > (double)LegitJChance.getValue()) {
                mc.player.jump();
                return true;
            }

            jumpcounter = 0;
        }

        return false;
    }
}
