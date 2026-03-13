package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FluidBlock;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;

public class Phase extends Module {
    public static ModeSetting Mode;
    int index1;
    int index2;
    int index4;
    int flagskip;
    int groundstate = 0;
    boolean skipnextc03 = false;
    public BooleanSetting Ver188MM;

    public Phase() {
        super("Phase", "\u0425\u043e\u0434\u0438\u043c \u0441\u043a\u0432\u043e\u0437\u044c \u0431\u043b\u043e\u043a\u0438", Type.Movement);
        Mode = new ModeSetting("Mode", "OldMatrix", () -> true, "OldMatrix", "NewMatrix", "MatrixAutoSW");
        this.Ver188MM = new BooleanSetting("1.8", false, () -> Mode.getCurrentMode().equals("OldMatrix") || Mode.getCurrentMode().equals("NewMatrix"));
        this.addSettings(new Setting[]{Mode, this.Ver188MM});
    }

    @Override
    public void onDisable() {
        TimerUtil.reset();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        this.skipnextc03 = false;
        this.flagskip = 0;
        this.groundstate = 0;
        this.index1 = 0;
        this.index2 = 0;
        this.index4 = 0;
        super.onEnable();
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
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.getState() && event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            PlayerPositionLookS2CPacket s08 = (PlayerPositionLookS2CPacket)event.getPacket();
            if (this.flagskip > 0) {
                PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(s08.teleportId()));
                event.setCancelled(true);
                this.flagskip--;
            }
        }
    }

    @EventTarget
    public void onPreMotion(EventPreMotion event) {
        PacketHelper.Values pc = Client.instance.packet;
        String var3 = Mode.getCurrentMode();
        switch (var3) {
            case "OldMatrix":
                if (!this.Ver188MM.isEnabled()) {
                    if (mc.player.horizontalCollision) {
                        MoveUtil.strafe(0.0);
                        float yaw = (float)Math.toRadians((double)mc.player.getYaw());
                        double x = mc.player.getX() + -Math.sin((double)yaw) * 1.0E-8;
                        double z = mc.player.getZ() + Math.cos((double)yaw) * 1.0E-8;
                        double mt = 1.9;
                        double x2 = mc.player.getX() + -Math.sin((double)yaw) * mt;
                        double z2 = mc.player.getZ() + Math.cos((double)yaw) * mt;
                        this.index1 = 5;
                        double y = mc.player.getY();
                        TimerUtil.setTimerspeed(0.1);
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(x, y, z, false, mc.player.horizontalCollision), 10, true);
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(x, y, z, true, mc.player.horizontalCollision), 10, true);
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(x2, y, z2, false, mc.player.horizontalCollision), 10, true);
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(x2, y, z2, false, mc.player.horizontalCollision), 10, true);
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                        mc.player.setPosition(x2, y, z2);
                        mc.player.setOnGround(true);
                        this.groundstate = 2;
                        MoveUtil.strafe(0.0);
                        this.index2 = 1;
                        this.flagskip = 4;
                    } else {
                        this.index1--;
                    }
                    break;
                }
            case "NewMatrix":
                if (!this.Ver188MM.isEnabled() && this.index1 < 10) {
                    event.setYaw(pc.LastYaw);
                    event.setPitch(pc.LastPitch);
                }
        }
    }

    @EventTarget
    public void DDMove(EventOnMovePost eventMove) {
        PacketHelper.Values pc = Client.instance.packet;
        String var3 = Mode.getCurrentMode();
        switch (var3) {
            case "OldMatrix":
                if (this.Ver188MM.isEnabled()) {
                    float yaw = (float)Math.toRadians((double)mc.player.getYaw());
                    if (mc.player.horizontalCollision && this.index1 == 0) {
                        MoveUtil.stop3();
                        double x = mc.player.getX() + -Math.sin((double)yaw) * 0.04;
                        double z = mc.player.getZ() + Math.cos((double)yaw) * 0.04;
                        this.index1 = 4;
                        double y = pc.LastPosY;
                        TimerUtil.setTimerspeed(0.1);
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true);
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(x, y, z, false, mc.player.horizontalCollision), 10, true);
                        mc.player.setPosition(x, y, z);
                        this.index2 = 1;
                        this.index4 = 4;
                    } else {
                        if (this.index4 == 0) {
                            TimerUtil.reset();
                        } else {
                            this.index4--;
                        }

                        if (this.index1 > 1) {
                            MoveUtil.stop3();
                        }
                    }

                    if (this.index1 == 1) {
                        MoveUtil.stop3();
                        double y = pc.LastPosY;
                        double mt = 1.9;
                        double x2 = pc.LastPosX + -Math.sin((double)yaw) * mt;
                        double z2 = pc.LastPosZ + Math.cos((double)yaw) * mt;
                        PacketHelper.Values.sendPacket(new Full(x2, y, z2, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision), 10, true);
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true);
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                        PacketHelper.Values.sendPacket(new Full(x2, y, z2, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision), 10, true);
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10, true);
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                        mc.player.setPosition(x2, y, z2);
                        this.flagskip = 1;
                    }

                    if (this.index1 == 2) {
                        MoveUtil.stop3();
                        double y = pc.LastPosY;
                        double mt = 0.04;
                        double x2 = pc.LastPosX + -Math.sin((double)yaw) * mt;
                        double z2 = pc.LastPosZ + Math.cos((double)yaw) * mt;
                        PacketHelper.Values.sendPacket(new PositionAndOnGround(x2, y, z2, false, mc.player.horizontalCollision), 10, true);
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum));
                        mc.player.setPosition(x2, y, z2);
                    }

                    if (this.index1 > 0) {
                        this.index1--;
                    }
                }
                break;
            case "NewMatrix":
                if (this.Ver188MM.isEnabled()) {
                    Client.instance
                        .flagsch
                        .getFlags()
                        .addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, false));
                    Client.instance
                        .flagsch
                        .getFlags()
                        .addFirst(new FlagHelper.SkippedFlag(pc.LastGPosX, pc.LastGPosY, pc.LastGPosZ, pc.LastTpNum, false, false));
                    EntityUtil.dtp(0.0, -0.0624, 0.0);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    EntityUtil.dtp(0.0, -0.01, 0.0);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    MoveUtil.stop2();
                    this.toggle();
                } else {
                    if (this.index1 == 0) {
                        MoveUtil.stop3();
                    } else if (this.index1 != 1) {
                        if (this.index1 == 2) {
                            this.toggle();
                        }
                    } else {
                        ACUtil.send117DuplPacket();

                        for (int i = 0; i < 4; i++) {
                            EntityUtil.dtp(0.0, -0.06249, 0.0);
                            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                            PacketHelper.Values.sendPacket(
                                new PositionAndOnGround(pc.LastPosX, mc.player.getY(), pc.LastPosZ, false, mc.player.horizontalCollision), 10, true
                            );
                        }

                        PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
                        TimerUtil.setTimerspeed(0.2F);
                    }

                    this.index1++;
                }
                break;
            case "MatrixAutoSW":
                if (this.index2 > 0) {
                    this.index2--;
                    if (this.index2 == 1) {
                        TimerUtil.setTimerspeed(1.0F);
                        EntityUtil.dtp(0.0, -0.062, 0.0);
                        PacketHelper.Values.sendPacket(
                            new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision),
                            10,
                            true
                        );
                        PacketHelper.Values.sendPacket(
                            new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                            10,
                            true
                        );
                        EntityUtil.dtp(0.0, -0.01, 0.0);
                        PacketHelper.Values.sendPacket(
                            new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision),
                            10,
                            true
                        );
                        PacketHelper.Values.sendPacket(
                            new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                            10,
                            true
                        );
                        this.index1 = 5;
                    }

                    MoveUtil.stop3();
                    return;
                }

                if (this.index1 > 0) {
                    this.index1--;
                } else {
                    if (!mc.player.isOnGround() || !ACUtil.isground()) {
                        return;
                    }

                    BlockPos sp = mc.player.getBlockPos();
                    Block elementCodec = mc.world.getBlockState(sp.down()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.east()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.west()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.north()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.south()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp).getBlock();
                    if (!(elementCodec instanceof AirBlock) && !(elementCodec instanceof FluidBlock)) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.up().east()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.up().west()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.up().north()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.up().south()).getBlock();
                    if (elementCodec instanceof AirBlock || elementCodec instanceof FluidBlock) {
                        return;
                    }

                    elementCodec = mc.world.getBlockState(sp.up()).getBlock();
                    if (!(elementCodec instanceof AirBlock) && !(elementCodec instanceof FluidBlock)) {
                        return;
                    }

                    if (!pc.lastTptimer.hasTimeElapsed(2000L, false)) {
                        return;
                    }

                    EntityUtil.dtp(0.0, -0.062, 0.0);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    EntityUtil.dtp(0.0, -0.01, 0.0);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, true, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, mc.player.getY(), pc.LastPosZ, pc.LastYaw, pc.LastPitch, false, mc.player.horizontalCollision),
                        10,
                        true
                    );
                    this.index2 = 10;
                    MoveUtil.stop3();
                }
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketCancel e) {
        if (e.getPacket() instanceof PlayerMoveC2SPacket) {
            String var2 = Mode.getCurrentMode();
            byte var3 = -1;
            switch (var2.hashCode()) {
                case 1219007841:
                    if (var2.equals("NewMatrix")) {
                        var3 = 0;
                    }
                default:
                    switch (var3) {
                        case 0:
                            if (!this.Ver188MM.isEnabled()) {
                                this.skipnextc03 = true;
                            }
                        default:
                            if (this.skipnextc03) {
                                this.skipnextc03 = false;
                                e.setCancelled(true);
                                return;
                            }
                    }
            }
        }
    }
}
