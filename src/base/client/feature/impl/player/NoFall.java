package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.movement.AirStuck;
import base.client.feature.impl.movement.Flight;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import java.util.Objects;
import net.minecraft.text.Text;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class NoFall extends Module {
    boolean spoofgroundmotion = false;
    boolean spoofnextvel = false;
    int flagskip = 0;
    public static ModeSetting Mode;
    public static ModeSetting PMode;
    public static ModeSetting GMode;
    public static ModeSetting MMode;
    public static ModeSetting OMode;
    public static ModeSetting NCPMode;
    public static ModeSetting AACMode;
    public static ModeSetting SMode;
    public static ModeSetting IMode;
    public TimerHelper timerHelper = new TimerHelper();
    int index1;
    int index2;
    int index3;
    int index4;
    int index5;
    int groundstate = 0;
    double indexd1;
    double indexd2;
    double indexd3;
    double indexd4;
    double indexd5;
    double indexd6;
    double indexd7;
    double indexd8;
    public static double totalfalldist = 0.0;
    public static BooleanSetting AutoDisable = new BooleanSetting("Server Join Auto Disable", true, () -> true);
    boolean modifyc03 = false;

    public NoFall() {
        super(
            "NoFall",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u043f\u043e\u043b\u0443\u0447\u0438\u0442\u044c \u043c\u0435\u043d\u044c\u0448\u0438\u0439 \u0434\u0430\u043c\u0430\u0433 \u043f\u0440\u0438 \u043f\u0430\u0434\u0435\u043d\u0438\u0438",
            Type.Player
        );
        Mode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix", "Simple", "NCP", "AAC", "Intave", "Grim", "Other");
        PMode = new ModeSetting("Polar Mode", "Basic", () -> Mode.getCurrentMode().equals("Polar"), "Basic");
        GMode = new ModeSetting("Grim Mode", "PacketV1", () -> Mode.getCurrentMode().equals("Grim"), "PacketV1", "PacketV2", "NoGround", "NanoPacket");
        MMode = new ModeSetting("Matrix Mode", "NewPacket", () -> Mode.getCurrentMode().equals("Matrix"), "663", "OldPacket", "NewPacket", "NewSlow", "ML-SW");
        IMode = new ModeSetting("Intave Mode", "PacketSlow", () -> Mode.getCurrentMode().equals("Intave"), "PacketSlow", "FlagJump");
        SMode = new ModeSetting("Simple Mode", "OnlyGround", () -> Mode.getCurrentMode().equals("Simple"), "OnlyGround", "GroundCancel");
        AACMode = new ModeSetting("AAC Mode", "Flags", () -> Mode.getCurrentMode().equals("AAC"), "Flags", "AAC6Test");
        NCPMode = new ModeSetting("NCP Mode", "OldHypixel", () -> Mode.getCurrentMode().equals("NCP"), "OldHypixel");
        OMode = new ModeSetting("Other Mode", "OldSpartan", () -> Mode.getCurrentMode().equals("Other"), "OldSpartan");
        this.addSettings(new Setting[]{Mode, GMode, MMode, IMode, AutoDisable});
    }

    @Override
    public void onEnable() {
        this.groundstate = 0;
        this.index1 = 0;
        this.index2 = 0;
        this.index3 = 0;
        this.index4 = 0;
        this.index5 = 0;
        totalfalldist = 0.0;
        this.indexd1 = 0.0;
        this.indexd2 = 0.0;
        this.indexd3 = 0.0;
        this.indexd4 = 0.0;
        this.indexd5 = 0.0;
        this.indexd6 = 0.0;
        this.indexd7 = 0.0;
        this.indexd8 = 0.0;
        this.flagskip = 0;
        this.spoofgroundmotion = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        totalfalldist = 0.0;
        if (mc.player != null) {
            TimerUtil.setTimerspeed(1.0F);
        }

        super.onDisable();
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        String mode = Mode.getCurrentMode();
        if (event.getPacket() instanceof GameJoinS2CPacket && AutoDisable.isEnabled()) {
            this.state = false;
            this.onDisable();
        }

        String s09 = Mode.getCurrentMode();
        label75:
        switch (s09) {
            case "Matrix":
                String var9 = MMode.getCurrentMode();
                switch (var9) {
                    case "NewPacket":
                        if (mc.player.hurtTime > 0
                            && event.getPacket() instanceof EntityVelocityUpdateS2CPacket
                            && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId()
                            && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getVelocityY() < 0.0) {
                            event.setCancelled(true);
                            this.index2 = 1;
                        }
                        break label75;
                    case "OldPacket":
                        if (mc.player.hurtTime > 0
                            && event.getPacket() instanceof EntityVelocityUpdateS2CPacket
                            && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId()
                            && this.spoofnextvel) {
                            this.spoofnextvel = false;
                            event.setCancelled(true);
                            MoveUtil.setmotY(-0.01);
                        }
                        break label75;
                    case "ML-SW":
                        if (event.getPacket() instanceof GameMessageS2CPacket) {
                            GameMessageS2CPacket s01 = (GameMessageS2CPacket)event.getPacket();
                            if (((Text)s01.content().getSiblings().get(0)).getString().contains("You cannot leave the arena.")) {
                                event.cancel();
                            }
                        }
                    default:
                        break label75;
                }
            case "Intave":
                String var5 = IMode.getCurrentMode();
                byte var6 = -1;
                switch (var5.hashCode()) {
                    case -2146172215:
                        if (var5.equals("PacketSlow")) {
                            var6 = 0;
                        }
                    default:
                        switch (var6) {
                            case 0:
                                if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket
                                    && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId()
                                    && this.index2 == 1) {
                                    EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)event.getPacket();
                                    MoveUtil.setmotXYZ(s12.getVelocityX() / 8000.0, s12.getVelocityY() / 8000.0, s12.getVelocityZ() / 8000.0);
                                    event.cancel();
                                    this.index2 = 2;
                                }
                        }
                }
        }

        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            PlayerPositionLookS2CPacket s08 = (PlayerPositionLookS2CPacket)event.getPacket();
            if (this.flagskip > 0) {
                event.setCancelled(true);
                this.flagskip--;
            }
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        if (this.groundstate == 1) {
            mc.player.setOnGround(false);
            this.groundstate = 0;
        } else if (this.groundstate == 2) {
            mc.player.setOnGround(true);
            this.groundstate = 0;
        }

        if (this.spoofgroundmotion) {
            mc.player.setOnGround(false);
            this.spoofgroundmotion = false;
        }
    }

    @EventTarget
    public void onPreMotion(EventPreMotion event) {
        PacketHelper.Values pc = Client.instance.packet;
        String mode = Mode.getCurrentMode();
        this.setSuffix(mode);
        String var4 = Mode.getCurrentMode();
        switch (var4) {
            case "Matrix":
                String var15 = MMode.getCurrentMode();
                switch (var15) {
                    case "NewPacket":
                        if (mc.player.isOnGround() && mc.player.verticalCollision && CombatUtil.fallDistance == 0.0F) {
                            totalfalldist = 0.0;
                            if (TimerUtil.getTimerspeed() == 0.287F) {
                                TimerUtil.reset();
                            }
                        }

                        boolean f2 = true;
                        if (ACUtil.ismatrixonground()
                            || Client.instance.featureManager.getModuleByClass(Flight.class).getState()
                                && Flight.Mode.getCurrentMode().equals("Matrix")
                                && Flight.MMode.getCurrentMode().equals("DamageFloat")) {
                            f2 = false;
                            return;
                        }

                        if (CombatUtil.ofallDistance > 15.0F) {
                            f2 = false;
                            return;
                        }

                        if (mc.player.getVelocity().y > 0.1 || Client.instance.featureManager.getModuleByClass(AirStuck.class).getState()) {
                            f2 = false;
                            return;
                        }

                        if (f2 && ((double)CombatUtil.fallDistance > 2.5 || totalfalldist > 20.0)) {
                            totalfalldist = totalfalldist + (double)CombatUtil.fallDistance;
                            CombatUtil.resetfd(0.001F);
                            this.index2 = 2;
                            if (Disabler.notimerbalance()) {
                                TimerUtil.setTimerspeed(0.287F);
                                return;
                            }
                        } else if (TimerUtil.getTimerspeed() == 0.287F) {
                            TimerUtil.reset();
                            return;
                        }

                        return;
                    case "663":
                        if (mc.player.isOnGround() && mc.player.verticalCollision && CombatUtil.fallDistance == 0.0F) {
                            totalfalldist = 0.0;
                            if (TimerUtil.getTimerspeed() == 0.287F) {
                                TimerUtil.reset();
                            }
                        }

                        boolean f = true;
                        if (ACUtil.ismatrixonground()
                            || Client.instance.featureManager.getModuleByClass(Flight.class).getState()
                                && Flight.Mode.getCurrentMode().equals("Matrix")
                                && Flight.MMode.getCurrentMode().equals("DamageFloat")) {
                            f = false;
                            return;
                        }

                        if (CombatUtil.fallDistance > 15.0F) {
                            f = false;
                            return;
                        }

                        if (f && ((double)CombatUtil.fallDistance > 2.5 || totalfalldist > 20.0)) {
                            totalfalldist = totalfalldist + (double)CombatUtil.fallDistance;
                            CombatUtil.resetfd();
                            this.index2 = 1;
                            if (Disabler.notimerbalance()) {
                                TimerUtil.setTimerspeed(0.287F);
                                return;
                            }
                        } else if (TimerUtil.getTimerspeed() == 0.287F) {
                            TimerUtil.reset();
                            return;
                        }

                        return;
                    case "OldPacket":
                        if ((double)CombatUtil.fallDistance > 3.5) {
                            CombatUtil.fallDistance = (float)(Math.random() * 1.0E-12);
                            PacketHelper.Values.sendPacket(
                                new PositionAndOnGround(pc.LastPosX, pc.LastPosY + 1.0E-11, pc.LastPosZ, true, mc.player.horizontalCollision), 10, true
                            );
                            MoveUtil.mult2ds(0.75);
                            this.spoofnextvel = true;
                        }

                        return;
                    default:
                        return;
                }
            case "Intave":
                String var14 = IMode.getCurrentMode();
                switch (var14) {
                    case "PacketSlow":
                        if (this.index2 == 1) {
                            event.setYaw(pc.LastYaw);
                            event.setPitch(pc.LastPitch);
                        }

                        return;
                    case "FlagJump":
                        event.setOnGround(false);
                        if (mc.player.verticalCollision && MoveUtil.motYstate() < 1) {
                            mc.player.setOnGround(false);
                            this.spoofgroundmotion = true;
                        }

                        event.setPosY(event.getPosY() + 0.015);
                        return;
                    default:
                        return;
                }
            case "Grim":
                String var13 = GMode.getCurrentMode();
                switch (var13) {
                    case "PacketV1":
                        if (CombatUtil.fallDistance >= 4.0F) {
                            CombatUtil.resetfd();
                            this.index5++;
                        }

                        if (mc.player.isOnGround() && mc.player.verticalCollision && this.index5 > 0) {
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING), 10);
                        }

                        return;
                    case "PacketV2":
                        if (mc.player.isOnGround() && mc.player.verticalCollision && CombatUtil.fallDistance == 0.0F || mc.player.isGliding()) {
                            totalfalldist = 0.0;
                        }

                        if (this.index2 > 0) {
                            this.index2--;
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    pc.LastPosX,
                                    pc.LastPosY,
                                    pc.LastPosZ,
                                    (float)((double)mc.player.getYaw() + 0.001 * Math.random()),
                                    (float)((double)mc.player.getPitch() + 1.0E-4 * Math.random()),
                                    true,
                                    mc.player.horizontalCollision
                                ),
                                10,
                                true
                            );
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING), 10);
                        } else if (((double)CombatUtil.fallDistance > 2.5 || totalfalldist > 10.0) && !ACUtil.ismatrixonground()) {
                            totalfalldist = totalfalldist + (double)CombatUtil.fallDistance;
                            this.index2 = 5;
                            MoveUtil.stop3();
                            CombatUtil.resetfd();
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    pc.LastPosX,
                                    pc.LastPosY,
                                    pc.LastPosZ,
                                    (float)((double)mc.player.getYaw() + 0.001 * Math.random()),
                                    (float)((double)mc.player.getPitch() + 1.0E-4 * Math.random()),
                                    true,
                                    mc.player.horizontalCollision
                                ),
                                10,
                                true
                            );
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING), 10);
                            return;
                        }

                        return;
                    case "NoGround":
                        event.setOnGround(false);
                        TimerUtil.setTimerspeed(0.5);
                        if (MoveUtil.motYstate() > 0 && mc.player.verticalCollision) {
                            mc.player.jump();
                        } else {
                            mc.player.setOnGround(false);
                            this.spoofgroundmotion = true;
                            event.setPosY(event.getPosY() + 1.0E-5);
                        }

                        return;
                    case "NanoPacket":
                        if (!pc.LastGround && !mc.player.isOnGround() && CombatUtil.fallDistance > 3.0F) {
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    pc.LastPosX, pc.LastPosY - 2.0E-4, pc.LastPosZ, pc.LastYaw, pc.LastPitch, pc.LastGround, mc.player.horizontalCollision
                                ),
                                10
                            );
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    pc.LastPosX, pc.LastPosY + 2.0E-4, pc.LastPosZ, pc.LastYaw, pc.LastPitch, pc.LastGround, mc.player.horizontalCollision
                                ),
                                10
                            );
                            CombatUtil.resetfd(0.01F);
                        }

                        return;
                    default:
                        return;
                }
            case "Simple":
                String var12 = SMode.getCurrentMode();
                switch (var12) {
                    case "OnlyGround":
                        if (CombatUtil.fallDistance > 3.0F) {
                            event.setOnGround(true);
                            PacketHelper.Values.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision), 10);
                        }

                        return;
                    case "GroundCancel":
                        event.setOnGround(false);
                        mc.player.setOnGround(false);
                        this.spoofgroundmotion = true;
                        return;
                    default:
                        return;
                }
            case "NCP":
                String var11 = NCPMode.getCurrentMode();
                byte var17 = -1;
                switch (var11.hashCode()) {
                    case 957686798:
                        if (var11.equals("OldHypixel")) {
                            var17 = 0;
                        }
                    default:
                        switch (var17) {
                            case 0:
                                if ((double)CombatUtil.fallDistance > 3.4) {
                                    event.setOnGround(mc.player.age % 2 == 0);
                                }

                                return;
                            default:
                                return;
                        }
                }
            case "AAC":
                String var10 = AACMode.getCurrentMode();
                byte var16 = -1;
                switch (var10.hashCode()) {
                    case 67960423:
                        if (var10.equals("Flags")) {
                            var16 = 0;
                        }
                    default:
                        switch (var16) {
                            case 0:
                                MoveUtil.addmotY(-0.1);
                                event.setOnGround(true);
                                mc.player.getAbilities().invulnerable = true;
                                return;
                            default:
                                return;
                        }
                }
            case "Other":
                String var6 = OMode.getCurrentMode();
                byte var7 = -1;
                switch (var6.hashCode()) {
                    case 1859041676:
                        if (var6.equals("OldSpartan")) {
                            var7 = 0;
                        }
                    default:
                        switch (var7) {
                            case 0:
                                if (CombatUtil.fallDistance > 3.5F) {
                                    if (this.timerHelper.hasReached(150.0F)) {
                                        MoveUtil.stop2();
                                        PacketHelper.Values.sendPacket(
                                            new PositionAndOnGround(
                                                mc.player.getX(),
                                                mc.player.getY(),
                                                mc.player.getZ(),
                                                true,
                                                mc.player.horizontalCollision
                                            ),
                                            10
                                        );
                                        this.timerHelper.reset();
                                    } else {
                                        mc.player.setOnGround(false);
                                        this.spoofgroundmotion = true;
                                    }
                                }
                        }
                }
        }
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        PacketHelper.Values pc = Client.instance.packet;
        String mode = Mode.getCurrentMode();
        String var4 = Mode.getCurrentMode();
        switch (var4) {
            case "Matrix":
                String var9 = MMode.getCurrentMode();
                switch (var9) {
                    case "NewSlow":
                        if (mc.player.getY() > -64.0 && mc.player.getVelocity().getY() < 0.0) {
                            if (this.index2 == 1) {
                                this.index2 = 0;
                            }

                            boolean f = true;
                            if (Client.instance.featureManager.getModuleByClass(Flight.class).getState()
                                && Flight.Mode.getCurrentMode().equals("Matrix")
                                && Flight.MMode.getCurrentMode().equals("DamageFloat")) {
                                f = false;
                            }

                            if (f && (double)CombatUtil.fallDistance > 2.5) {
                                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                pc.LastTpNum++;
                                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, true, true));
                                PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true);
                                Disabler.savedabusepacket--;
                                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                pc.LastTpNum++;
                                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, true, true));
                                PacketHelper.Values.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision), 10, true);
                                Disabler.savedabusepacket--;
                                mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                                totalfalldist = totalfalldist + (double)CombatUtil.fallDistance;
                                CombatUtil.resetfd(0.01F);
                                this.index2 = 1;
                                MoveUtil.setmotY(-0.078);
                                MoveUtil.limit2speed(mc.player.isUsingItem() ? 0.1 : 0.15);
                            }

                            if (mc.player.isOnGround() && mc.player.verticalCollision && CombatUtil.fallDistance == 0.0F) {
                                totalfalldist = 0.0;
                            }

                            this.index1++;
                        }

                        return;
                    case "ML-SW":
                        if (mc.player.getY() > -64.0 && mc.player.getVelocity().getY() < 0.0) {
                            boolean f1 = true;
                            if (Client.instance.featureManager.getModuleByClass(Flight.class).getState()
                                && Flight.Mode.getCurrentMode().equals("Matrix")
                                && Flight.MMode.getCurrentMode().equals("DamageFloat")) {
                                f1 = false;
                            }

                            if (f1 && (double)CombatUtil.fallDistance > 2.5) {
                                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, true, mc.player.horizontalCollision), 10, true);
                                ACUtil.send117DuplPacket();
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, false));
                                totalfalldist = totalfalldist + (double)CombatUtil.fallDistance;
                                CombatUtil.resetfd(0.01F);
                                mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                                MoveUtil.setmotY(-0.078);
                                MoveUtil.limit2speed(mc.player.isUsingItem() ? 0.1 : 0.15);
                            }

                            if (mc.player.isOnGround() && mc.player.verticalCollision && CombatUtil.fallDistance == 0.0F) {
                                totalfalldist = 0.0;
                            }

                            this.index1++;
                        }

                        return;
                    default:
                        return;
                }
            case "Intave":
                String var6 = IMode.getCurrentMode();
                switch (var6) {
                    case "PacketSlow":
                        if (CombatUtil.fallDistance > 3.0F && !ACUtil.matrixisvoidcheck()) {
                            PacketHelper.Values.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision), 10, true);
                            MoveUtil.stop3();
                            TimerUtil.setTimerspeed(0.1);
                            CombatUtil.resetfd();
                            this.index1 = 0;
                            this.index2 = 1;
                        }

                        if (this.index1 == 5 && this.index2 == 1 || this.index2 == 2) {
                            TimerUtil.setTimerspeed(1.0F);
                        }

                        return;
                    default:
                        return;
                }
            case "Grim":
                Objects.requireNonNull(GMode.getCurrentMode());
        }
    }

    @EventTarget
    public void oncand(EventSendPacketCancel e) {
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
                        switch (var6) {
                            case "663":
                                if (e.getPermissionidstate() > 3) {
                                    return;
                                } else {
                                    if (e.getPacket() instanceof PlayerMoveC2SPacket) {
                                        PlayerMoveC2SPacket c03 = (PlayerMoveC2SPacket)packetp;
                                        if (this.index2 == 1) {
                                            this.index2 = 0;
                                            PacketHelper.Values.sendPacket(
                                                new PositionAndOnGround(
                                                    c03.getX(pc.LastPosX),
                                                    c03.getY(pc.LastPosY),
                                                    c03.getZ(pc.LastPosZ),
                                                    true,
                                                    mc.player.horizontalCollision
                                                )
                                            );
                                            PacketHelper.Values.sendPacket(
                                                new PositionAndOnGround(
                                                    c03.getX(pc.LastPosX),
                                                    c03.getY(pc.LastPosY),
                                                    c03.getZ(pc.LastPosZ),
                                                    false,
                                                    mc.player.horizontalCollision
                                                )
                                            );
                                            if (packetp instanceof Full c06) {
                                                e.cancel();
                                                PacketHelper.Values.sendPacket(
                                                    new PositionAndOnGround(c06.x, c06.y, c06.z, c06.onGround, c06.horizontalCollision), 5
                                                );
                                            }
                                        }
                                    }
                                    break;
                                }
                            case "NewPacket":
                                if (e.getPermissionidstate() > 3) {
                                    return;
                                } else if (e.getPacket() instanceof PlayerMoveC2SPacket) {
                                    PlayerMoveC2SPacket c03 = (PlayerMoveC2SPacket)packetp;
                                    if (this.index2 > 0) {
                                        if (this.index2 == 1) {
                                            this.index2 = 0;
                                        }

                                        if (packetp instanceof Full c06) {
                                            e.cancel();
                                            PacketHelper.Values.sendPacket(
                                                new PositionAndOnGround(c06.x, c06.y, c06.z, c06.onGround, c06.horizontalCollision), 5
                                            );
                                        }
                                    }
                                }
                        }
                }
        }
    }

    @EventTarget
    public void oncand(EventSendPacketPost e) {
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
                            case 1304381992:
                                if (var6.equals("NewPacket")) {
                                    var7 = 0;
                                }
                            default:
                                switch (var7) {
                                    case 0:
                                        if (e.getPacket() instanceof PlayerMoveC2SPacket) {
                                            PlayerMoveC2SPacket c03 = (PlayerMoveC2SPacket)packetp;
                                            if (this.index2 == 2) {
                                                this.index2 = 1;
                                                PacketHelper.Values.sendPacket(
                                                    new PositionAndOnGround(
                                                        mc.player.getX(),
                                                        mc.player.getY(),
                                                        mc.player.getZ(),
                                                        false,
                                                        mc.player.horizontalCollision
                                                    ),
                                                    10
                                                );
                                                PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                                                PacketHelper.Values.sendPacket(
                                                    new PositionAndOnGround(
                                                        mc.player.getX(),
                                                        mc.player.getY(),
                                                        mc.player.getZ(),
                                                        true,
                                                        mc.player.horizontalCollision
                                                    ),
                                                    10
                                                );
                                            }
                                        }
                                }
                        }
                }
        }
    }
}
