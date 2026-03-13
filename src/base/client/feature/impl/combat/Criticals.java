package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketModify;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.movement.Flight;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;

public class Criticals extends Module {
    boolean matrixminimizespeed = false;
    boolean wascrit = false;
    private final ModeSetting Mode = new ModeSetting("Mode", "MatrixV1", () -> true, "MatrixV1", "MatrixV2", "MatrixDamage", "Nano1.17", "Test");
    private static final TimerHelper timer = new TimerHelper();
    public static NumberSetting Delay;
    private static ModeSetting GroundCondition = new ModeSetting("Ground Condition", "Always", () -> true, "Only Ground", "Only Air", "Always");

    public Criticals() {
        super(
            "Criticals",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u043d\u0430\u043d\u043e\u0441\u0438\u0442 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0438 \u043a\u0440\u0438\u0442\u0438\u0447\u0438\u0441\u043a\u0438\u0439 \u0443\u0440\u043e\u043d \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435",
            Type.Combat
        );
        Delay = new NumberSetting("Delay", 200.0F, 0.0F, 2000.0F, 10.0F, () -> true);
        this.addSettings(new Setting[]{this.Mode, GroundCondition, Delay});
    }

    @Override
    public void onEnable() {
        timer.reset();
        this.matrixminimizespeed = false;
        this.wascrit = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void Move(EventOnMovePost e) {
        if (this.matrixminimizespeed) {
            MoveUtil.limit2speed(ACUtil.matrixisusingitem() ? 0.1 : 0.15);
            this.matrixminimizespeed = false;
        }

        String var2 = this.Mode.getCurrentMode();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case 375462461:
                if (var2.equals("MatrixV2")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                }
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketCancel e) {
    }

    @EventTarget
    public void onmodify(EventSendPacketModify e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            if (action.getType().equals(InteractType.ATTACK)) {
                canCrit();
                timer.reset();
                String var7 = this.Mode.getCurrentMode();
                switch (var7) {
                    case "MatrixV1":
                        if (mc.player.isOnGround() || mc.player.getVelocity().y > 0.0) {
                            double deltaY = 1.0E-4;
                            PacketHelper.Values.sendPacket(
                                new VehicleMoveC2SPacket(new Vec3d(pc.LastPosX, pc.LastPosY - deltaY, pc.LastPosZ), pc.LastYaw, pc.LastPitch, pc.LastGround),
                                10,
                                true
                            );
                            PacketHelper.Values.sendPacket(
                                new PositionAndOnGround(pc.LastPosX, pc.LastPosY - deltaY, pc.LastPosZ, pc.LastGround, mc.player.horizontalCollision), 10, true
                            );
                            PacketHelper.Values.sendPacket(
                                new VehicleMoveC2SPacket(new Vec3d(pc.LastPosX, pc.LastPosY - deltaY, pc.LastPosZ), pc.LastYaw, pc.LastPitch, pc.LastGround),
                                10,
                                true
                            );
                            this.wascrit = true;
                        }
                        break;
                    case "MatrixV2":
                        if (mc.player.isOnGround() || mc.player.getVelocity().y > 0.0) {
                            double nx = pc.LastPosX + 1000.0 + Math.random() * 10000.0;
                            double nz = pc.LastPosZ + 1000.0 + Math.random() * 10000.0;
                            if (pc.LastGround) {
                                PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                                PacketHelper.Values.sendPacket(
                                    new Full(pc.LastPosX, pc.LastPosY - 0.001, pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                                    10,
                                    true
                                );
                                PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                            } else if (mc.player.getVelocity().y < 0.3) {
                                PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                                pc.LastTpNum++;
                                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, true, true));
                                PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true);
                                Disabler.savedabusepacket--;
                                PacketHelper.Values.sendPacket(new PositionAndOnGround(nx, pc.LastPosY, nz, pc.LastGround, mc.player.horizontalCollision), 10, true);
                                pc.LastTpNum++;
                                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                                Client.instance
                                    .flagsch
                                    .getFlags()
                                    .addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, true, true));
                                PacketHelper.Values.sendPacket(
                                    new PositionAndOnGround(pc.LastPosX, pc.LastPosY - 0.06, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true
                                );
                                Disabler.savedabusepacket--;
                                mc.player.setPosition(pc.LastPosX, pc.LastPosY, pc.LastPosZ);
                                MoveUtil.setmotY(-0.078);
                                this.matrixminimizespeed = true;
                            }

                            this.wascrit = true;
                        }
                        break;
                    case "MatrixDamage":
                        if (mc.player.isOnGround() || mc.player.getVelocity().y > 0.0) {
                            if (pc.lastVeltimer.hasTimeElapsed(1800L, false)) {
                                return;
                            }

                            if (mc.player.isOnGround()) {
                                PacketHelper.Values.sendPacket(
                                    new Full(pc.LastPosX, pc.LastPosY + 0.023, pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                                    10,
                                    true
                                );
                                PacketHelper.Values.sendPacket(
                                    new Full(pc.LastPosX, pc.LastPosY + 0.011, pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                                    10,
                                    true
                                );
                            } else {
                                PacketHelper.Values.sendPacket(
                                    new Full(
                                        pc.LastPosX, pc.LastPosY - 0.011, pc.LastPosZ, pc.LastYaw, pc.LastPitch, pc.LastGround, mc.player.horizontalCollision
                                    ),
                                    10,
                                    true
                                );
                                MoveUtil.setmotY(-0.08);
                            }

                            MoveUtil.stop2();
                            this.wascrit = true;
                        }
                        break;
                    case "Nano1.17":
                        double diff = 1.0E-4;
                        if (ACUtil.isground()) {
                            pc.LastPosY += diff;
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    pc.LastPosX,
                                    pc.LastPosY,
                                    pc.LastPosZ,
                                    (float)((double)pc.LastYaw + Math.random() * 0.001),
                                    pc.LastPitch,
                                    pc.LastGround,
                                    mc.player.horizontalCollision
                                ),
                                10,
                                true
                            );
                        }

                        PacketHelper.Values.sendPacket(
                            new Full(
                                pc.LastPosX,
                                pc.LastPosY - diff,
                                pc.LastPosZ,
                                (float)((double)pc.LastYaw + Math.random() * 0.001),
                                pc.LastPitch,
                                pc.LastGround,
                                mc.player.horizontalCollision
                            ),
                            10,
                            true
                        );
                        this.wascrit = true;
                }
            }
        }
    }

    @EventTarget
    public void onmodify(EventSendPacketPost e) {
        Packet<?> packetp = e.getPacket();
        PacketHelper.Values pc = Client.instance.packet;
        if (packetp instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            if (action.getType().equals(InteractType.ATTACK)) {
                canCrit();
                String var7 = this.Mode.getCurrentMode();
                switch (var7) {
                    case "MatrixV1":
                        if (this.wascrit) {
                            double deltaY = 1.0E-4;
                            if (mc.player.isOnGround()) {
                                EntityUtil.dtp(0.0, deltaY, 0.0);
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
                        break;
                    case "MatrixV2":
                        if (this.wascrit) {
                            if (pc.LastGround && !mc.player.isOnGround()) {
                                PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                                PacketHelper.Values.sendPacket(
                                    new Full(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision), 10, true
                                );
                                PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                            }

                            this.wascrit = false;
                        }
                        break;
                    case "Nano1.17":
                        if (this.wascrit) {
                        }
                        break;
                    case "MatrixDamage":
                        if (!mc.player.isOnGround()) {
                        }
                }
            }
        }
    }

    public static boolean canCrit() {
        PacketHelper.Values pc = Client.instance.packet;
        if (Client.instance.featureManager.getModuleByClass(Flight.class).getState()) {
            return false;
        } else if (mc.player.isClimbing()
            || mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
            || mc.player.isTouchingWater()
            || mc.player.hasPassengers()) {
            return false;
        } else {
            return !isCondition(pc) ? false : timer.hasTimeElapsed((long)Delay.getValue(), false);
        }
    }

    public static boolean isCondition(PacketHelper.Values pc) {
        return GroundCondition.getCurrentMode().equals("Only Ground") && !pc.LastGround
            ? false
            : !GroundCondition.getCurrentMode().equals("Only Air") || !pc.LastGround;
    }
}
