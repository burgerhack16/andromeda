package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventLook;
import base.client.event.events.impl.game.EventOnSprint;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.movement.MoveFix;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.BlockPosUtil;
import base.client.helpers.utils.LatePacket;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TraceUtil;
import java.util.ArrayDeque;
import net.minecraft.util.Hand;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class Scaffold extends Module {
    int index1;
    int index2;
    int index3;
    int index4;
    static int index5;
    int index6;
    int index7;
    int index8;
    int index9;
    int index10;
    double indexd1;
    double indexd2;
    double indexd3;
    double indexd4;
    double indexd5;
    double indexd6;
    double indexd7;
    double indexd8;
    double prevY;
    float lastyaw;
    float lastpitch;
    double bestdist = 999.0;
    float moveyaw = 0.0F;
    float movepitch = 0.0F;
    public boolean needspoofnext = false;
    boolean skippackets = false;
    public static TimerHelper timefromlastC08 = new TimerHelper();
    ArrayDeque<LatePacket> Packets = new ArrayDeque<>();
    public BlockPos prevpos = null;
    public BlockPos npb = null;
    public BlockPos finishpos = null;
    public Direction npd = null;
    public ModeSetting Mode;
    public static BooleanSetting LockY = new BooleanSetting("LockY", true, () -> true);
    public static NumberSetting InteractRange = new NumberSetting("Interact Range", 4.0F, 0.0F, 8.0F, 0.01F, () -> true);
    BooleanSetting mfix = new BooleanSetting(
        "MoveFix",
        "\u0422\u0430\u043a\u0436\u0435 \u0442\u0440\u0435\u0431\u0443\u0435\u0442\u0441\u044f \u0432\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u043c\u043e\u0434\u0443\u043b\u044c MoveFix",
        true,
        () -> true
    );
    public static BooleanSetting BypassTech;
    public static ModeSetting Tower = new ModeSetting("Tower", "None", () -> true, "Matrix", "None");

    public Scaffold() {
        super("Scaffold", "\u0421\u0422\u0420\u041e\u0418\u0422\u042c\u0421\u042f", Type.Player);
        this.Mode = new ModeSetting("Mode", "1.17", () -> true, "1.17", "Vanilla", "Matrix");
        BypassTech = new BooleanSetting("Bypass Tech", false, () -> true);
        this.addSettings(new Setting[]{this.Mode, Tower, InteractRange, LockY, this.mfix});
    }

    @Override
    public void onEnable() {
        this.skippackets = false;
        PacketHelper.Values pc = Client.instance.packet;
        this.prevpos = null;
        this.npb = null;
        this.npd = null;
        this.finishpos = null;
        this.index1 = 0;
        this.index7 = 0;
        this.index3 = 0;
        this.index2 = 0;
        this.index4 = 0;
        index5 = 0;
        this.index6 = 0;
        timefromlastC08.reset();
        this.index8 = 0;
        this.indexd1 = 0.0;
        this.indexd2 = 0.0;
        this.indexd3 = 0.0;
        this.indexd4 = 0.0;
        this.indexd5 = 0.0;
        this.indexd6 = mc.player.getX();
        this.indexd7 = mc.player.getY();
        this.indexd8 = mc.player.getZ();
        this.prevY = pc.LastGPosY - 1.0;
        this.lastyaw = pc.LastYaw;
        this.lastpitch = pc.LastPitch;
        this.bestdist = 999.0;
        if (mc.player != null) {
            this.prevY = pc.LastGPosY - 1.0;
            this.moveyaw = mc.player.getYaw();
            this.movepitch = mc.player.getPitch();
        }

        super.onEnable();
    }

    @Override
    public void onDisable() {
        if (this.mfix.isEnabled()) {
            MoveFix.needspoofyaw = false;
        }

        this.sendAllPackets();
        super.onDisable();
    }

    @EventTarget
    public void onTick(EventTick e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (mc.player != null) {
            this.moveyaw = this.lastyaw;
            this.movepitch = this.lastpitch;
            this.moveyaw = mc.player.getYaw();
            this.movepitch = mc.player.getPitch();
            double multt = 1.2;
            double motY = LockY.isEnabled() ? 0.0 : mc.player.getVelocity().y;
            if (mc.player.isOnGround()) {
                if (MoveUtil.motYstate() > 0) {
                    motY = 0.42;
                } else {
                    motY = 0.0;
                }
            }

            double dPosY = mc.player.getY() - 1.0;
            double diffY = motY <= 0.0 ? -0.4 : 0.01;
            this.finishpos = new BlockPos(
                (int)Math.floor(mc.player.getX() + mc.player.getVelocity().x * multt),
                (int)Math.floor(dPosY + motY - diffY),
                (int)Math.floor(mc.player.getZ() + mc.player.getVelocity().z * multt)
            );
            if (LockY.isEnabled() || MoveUtil.checkhoping() && MoveUtil.motYstate() < 1) {
                if (this.prevY - dPosY > 0.6) {
                    this.prevY = dPosY;
                } else if (!(dPosY - this.prevY >= 1.0) || !mc.player.isOnGround() && !(dPosY - this.prevY >= 3.0)) {
                    if (dPosY > this.prevY) {
                        this.finishpos = new BlockPos(
                            (int)Math.floor(mc.player.getX() + mc.player.getVelocity().x * multt),
                            (int)Math.floor(this.prevY + motY - diffY),
                            (int)Math.floor(mc.player.getZ() + mc.player.getVelocity().z * multt)
                        );
                    }
                } else {
                    this.prevY = dPosY;
                }
            }

            ItemStack itst = mc.player.getMainHandStack();
            if (itst != null && itst.getItem() instanceof BlockItem) {
                float prevYaw = mc.player.getYaw();
                float prevPitch = mc.player.getPitch();
                boolean blockplaced = false;
                String var15 = this.Mode.getCurrentMode();
                switch (var15) {
                    case "1.17":
                        this.bestdist = 999.0;
                        this.npd = null;
                        this.npb = null;
                        if (BlockPosUtil.placeableblock(this.finishpos)) {
                            this.getNextBlockNew(this.finishpos, this.finishpos, 0.0, Math.round(InteractRange.getValue()), false);
                        }

                        if (this.finishpos == null || this.npb == null || this.npd == null) {
                            return;
                        }

                        for (int i = 0; (long)i < Math.round(MoveUtil.getspeed2() * 20.0); i++) {
                            this.bestdist = 999.0;
                            this.npd = null;
                            this.npb = null;
                            if (!BlockPosUtil.placeableblock(this.finishpos)) {
                                break;
                            }

                            this.getNextBlockNew(this.finishpos, this.finishpos, 0.0, Math.round(InteractRange.getValue()), false);
                            if (this.finishpos == null || this.npb == null || this.npd == null) {
                                break;
                            }

                            float newrotY = this.getRotationsBlockPerfect117(this.npb, this.npd)[0];
                            float newrotX = this.getRotationsBlockPerfect117(this.npb, this.npd)[1];
                            double diffygp = (double)RotationUtils.yawdiff(pc.LastYaw, newrotY);
                            double diffpgp = (double)RotationUtils.pitchdiff(pc.LastPitch, newrotX);
                            float yaw2 = RotationUtils.addyaw(pc.LastYaw, newrotY, (float)diffygp, true, true);
                            float pitch2 = RotationUtils.addpitch(pc.LastPitch, newrotX, (float)diffpgp, true);
                            newrotY = ACUtil.GCDFix(pc.LastYaw, pc.LastPitch, yaw2, pitch2)[0];
                            newrotX = ACUtil.GCDFix(pc.LastYaw, pc.LastPitch, yaw2, pitch2)[1];
                            newrotX = Math.clamp(newrotX, -90.0F, 90.0F);
                            this.needspoofnext = true;
                            pc.LastYaw = newrotY;
                            pc.LastPitch = newrotX;
                            HitResult hr = TraceUtil.ClientpickNew((double)InteractRange.getValue(), 1.0F, false, newrotY, newrotX);
                            BlockHitResult bhr = (BlockHitResult)hr;
                            Vec3d vc3 = BlockPosUtil.fixvec(bhr.getPos(), this.npd);
                            boolean checkpass = BlockPosUtil.placecheck(this.npd, bhr.getPos(), 0.0);
                            BlockHitResult newbhr = new BlockHitResult(vc3, this.npd, this.npb, false);
                            if (bhr != null
                                && this.npb.toCenterPos().distanceTo(bhr.getBlockPos().toCenterPos()) < 0.001
                                && this.npd == bhr.getSide()
                                && checkpass) {
                                blockplaced = true;
                                PlayerMoveC2SPacket duplc06 = new Full(
                                    pc.LastPosX, pc.LastPosY, pc.LastPosZ, newrotY, newrotX, pc.LastGround, mc.player.horizontalCollision
                                );
                                PacketHelper.Values.sendPacket(duplc06, 10);
                                pc.LastYaw = newrotY;
                                pc.LastPitch = newrotX;
                                BlockItem bi = (BlockItem)mc.player.getMainHandStack().getItem();
                                mc.world.setBlockState(BlockPosUtil.generateBlock(this.npb, this.npd), bi.getBlock().getDefaultState());
                                PacketHelper.Values.sendPacket(
                                    new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, newbhr, mc.world.getPendingUpdateManager().incrementSequence().getSequence())
                                );
                                PacketHelper.Values.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                            }
                        }

                        if (blockplaced) {
                            PlayerMoveC2SPacket duplc062 = new Full(
                                pc.LastPosX,
                                pc.LastPosY,
                                pc.LastPosZ,
                                mc.player.getYaw(),
                                mc.player.getPitch(),
                                pc.LastGround,
                                mc.player.horizontalCollision
                            );
                            PacketHelper.Values.sendPacket(duplc062, 10);
                        }
                        break;
                    case "Vanilla":
                        this.bestdist = 999.0;
                        this.npd = null;
                        this.npb = null;
                        if (BlockPosUtil.placeableblock(this.finishpos)) {
                            this.getNextBlockNew(this.finishpos, this.finishpos, 0.0, Math.round(InteractRange.getValue()), false);
                        }

                        if (this.finishpos == null || this.npb == null || this.npd == null) {
                            return;
                        }

                        float newrotY = this.getRotationsBlockPerfect117(this.npb, this.npd)[0];
                        float newrotX = this.getRotationsBlockPerfect117(this.npb, this.npd)[1];
                        double diffygp = (double)RotationUtils.yawdiff(this.lastyaw, newrotY);
                        double diffpgp = (double)RotationUtils.pitchdiff(this.lastpitch, newrotX);
                        float yaw2 = RotationUtils.addyaw(this.lastyaw, newrotY, (float)diffygp, true, true);
                        float pitch2 = RotationUtils.addpitch(this.lastpitch, newrotX, (float)diffpgp, true);
                        newrotY = ACUtil.GCDFix(this.lastyaw, this.lastpitch, yaw2, pitch2)[0];
                        newrotX = ACUtil.GCDFix(this.lastyaw, this.lastpitch, yaw2, pitch2)[1];
                        newrotX = Math.clamp(newrotX, -90.0F, 90.0F);
                        HitResult hr = TraceUtil.ClientpickNew((double)InteractRange.getValue(), 1.0F, false, newrotY, newrotX);
                        BlockHitResult bhr = (BlockHitResult)hr;
                        Vec3d vc3 = BlockPosUtil.fixvec(bhr.getPos(), this.npd);
                        boolean checkpass = BlockPosUtil.placecheck(this.npd, bhr.getPos(), 0.0);
                        if (bhr != null
                            && this.npb.toCenterPos().distanceTo(bhr.getBlockPos().toCenterPos()) < 0.001
                            && this.npd == bhr.getSide()
                            && checkpass) {
                            this.lastyaw = newrotY;
                            this.lastpitch = newrotX;
                        }
                        break;
                    case "Matrix":
                        this.bestdist = 999.0;
                        this.npd = null;
                        this.npb = null;
                        if (BlockPosUtil.placeableblock(this.finishpos)) {
                            this.getNextBlockNew(this.finishpos, this.finishpos, 0.0, Math.round(InteractRange.getValue()), false);
                        }

                        if (this.finishpos == null || this.npb == null || this.npd == null) {
                            return;
                        }

                        float newrotYm = this.getRotationsBlockPerfect117(this.npb, this.npd)[0];
                        float newrotXm = this.getRotationsBlockPerfect117(this.npb, this.npd)[1];
                        double diffygpm = (double)RotationUtils.yawdiff(this.lastyaw, newrotYm);
                        double diffpgpm = (double)RotationUtils.pitchdiff(this.lastpitch, newrotXm);
                        float yaw2m = RotationUtils.addyaw(this.lastyaw, newrotYm, (float)diffygpm, true, true);
                        float pitch2m = RotationUtils.addpitch(this.lastpitch, newrotXm, (float)diffpgpm, true);
                        newrotYm = ACUtil.GCDFix(this.lastyaw, this.lastpitch, yaw2m, pitch2m)[0];
                        newrotXm = ACUtil.GCDFix(this.lastyaw, this.lastpitch, yaw2m, pitch2m)[1];
                        newrotXm = Math.clamp(newrotXm, -90.0F, 90.0F);
                        HitResult hrm = TraceUtil.ClientpickNew((double)InteractRange.getValue(), 1.0F, false, newrotYm, newrotXm);
                        BlockHitResult bhrm = (BlockHitResult)hrm;
                        Vec3d vc3m = BlockPosUtil.fixvec(bhrm.getPos(), this.npd);
                        boolean checkpassm = BlockPosUtil.placecheck(this.npd, bhrm.getPos(), 0.0);
                        if (bhrm != null
                                && this.npb.toCenterPos().distanceTo(bhrm.getBlockPos().toCenterPos()) < 0.001
                                && this.npd == bhrm.getSide()
                                && checkpassm) {
                            this.lastyaw = newrotYm;
                            this.lastpitch = newrotXm;
                        }
                }

                if (this.finishpos != null && this.npb != null && this.npd != null) {
                    if (this.mfix.isEnabled()) {
                        MoveFix.needspoofyaw = true;
                        MoveFix.RealYaw = this.lastyaw;
                    }
                } else if (this.mfix.isEnabled()) {
                    MoveFix.needspoofyaw = false;
                    MoveFix.RealYaw = this.lastyaw;
                }
            }
        }
    }

    @EventTarget
    public void onMotion(EventPreMotion e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (mc.player != null) {
            ItemStack itst = mc.player.getMainHandStack();
            if (itst != null && itst.getItem() instanceof BlockItem) {
                String var5 = this.Mode.getCurrentMode();
                switch (var5) {
                    case "Vanilla":
                        e.setYaw(this.lastyaw);
                        e.setPitch(this.lastpitch);
                        HitResult hr = TraceUtil.ClientpickNew((double)InteractRange.getValue(), 1.0F, false, this.lastyaw, this.lastpitch);
                        BlockHitResult bhr = (BlockHitResult)hr;
                        Vec3d vc3 = BlockPosUtil.fixvec(bhr.getPos(), this.npd);
                        boolean checkpass = BlockPosUtil.placecheck(this.npd, bhr.getPos(), 0.0);
                        BlockHitResult newbhr = new BlockHitResult(vc3, this.npd, this.npb, false);
                        if (newbhr != null
                            && this.npb.toCenterPos().distanceTo(bhr.getBlockPos().toCenterPos()) < 0.001
                            && this.npd == bhr.getSide()
                            && checkpass) {
                            BlockItem bi = (BlockItem)mc.player.getMainHandStack().getItem();
                            mc.world.setBlockState(BlockPosUtil.generateBlock(this.npb, this.npd), bi.getBlock().getDefaultState());
                            PacketHelper.Values.sendPacket(
                                new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, newbhr, mc.world.getPendingUpdateManager().incrementSequence().getSequence())
                            );
                            PacketHelper.Values.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                        }
                        break;
                    case "Matrix":
                        e.setYaw(this.lastyaw);
                        e.setPitch(this.lastpitch);
                        if (e.isOnGround()) {
                            return;
                        }

                        HitResult hrm = TraceUtil.ClientpickNew((double)InteractRange.getValue(), 1.0F, false, this.lastyaw, this.lastpitch);
                        BlockHitResult bhrm = (BlockHitResult)hrm;
                        Vec3d vc3m = BlockPosUtil.fixvec(bhrm.getPos(), this.npd);
                        boolean checkpassm = BlockPosUtil.placecheck(this.npd, bhrm.getPos(), 0.0);
                        BlockHitResult newbhrm = new BlockHitResult(vc3m, this.npd, this.npb, false);
                        if (newbhrm != null
                            && this.npb.toCenterPos().distanceTo(bhrm.getBlockPos().toCenterPos()) < 0.001
                            && this.npd == bhrm.getSide()
                            && checkpassm) {
                            BlockItem bi = (BlockItem)mc.player.getMainHandStack().getItem();
                            mc.world.setBlockState(BlockPosUtil.generateBlock(this.npb, this.npd), bi.getBlock().getDefaultState());
                            PacketHelper.Values.sendPacket(
                                new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, newbhrm, mc.world.getPendingUpdateManager().incrementSequence().getSequence())
                            );
                            PacketHelper.Values.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                            PacketHelper.Values.sendPacket(new HandSwingC2SPacket(Hand.OFF_HAND));
                        }
                }

                if (this.Packets.size() > 30 || this.Packets.size() > 0 && this.Packets.getFirst().getRequiredMs() > System.currentTimeMillis()) {
                    this.sendAllPackets();
                }

                if (!LockY.isEnabled()) {
                    var5 = Tower.getCurrentMode();
                    byte var19 = -1;
                    switch (var5.hashCode()) {
                        case -1997372447:
                            if (var5.equals("Matrix")) {
                                var19 = 0;
                            }
                        default:
                            switch (var19) {
                                case 0:
                                    if (MoveUtil.motYstate() > 0 && ACUtil.ismatrixonground() && index5 <= 0) {
                                        e.setOnGround(true);
                                        MoveUtil.setmotY(0.42);
                                        mc.player.setSprinting(false);
                                        MoveUtil.limit2speed(0.1);
                                        index5 = 1;
                                    }

                                    index5--;
                            }
                    }
                }
            }
        }
    }

    @EventTarget
    public void eom(EventOnMovePost e) {
    }

    @EventTarget
    public void onSprint(EventOnSprint event) {
        if (index5 > 0) {
            event.setsprint(false);
        }
    }

    @EventTarget
    public void onLook(EventLook e) {
        if (this.needspoofnext) {
            this.needspoofnext = false;
            PacketHelper.Values pc = Client.instance.packet;
            e.setYaw(pc.LastYaw);
            e.setPitch(pc.LastPitch);
            String var3 = this.Mode.getCurrentMode();
            switch (var3) {
                case "Vanilla":
                    e.setYaw(this.lastyaw);
                    e.setPitch(this.lastpitch);
                    break;
                case "Matrix":
                    e.setYaw(this.lastyaw);
                    e.setPitch(this.lastpitch);
            }
        }
    }

    @EventTarget
    public void onEventSendPacketBlink(EventSendPacketBlink e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (!this.skippackets) {
            if (BypassTech.isVisible() && BypassTech.isEnabled()) {
                if (packetp instanceof PlayerInteractBlockC2SPacket c08) {
                    this.index3++;
                    if (this.index3 == 5) {
                        this.Packets.add(new LatePacket(e.getPacket(), System.currentTimeMillis() + 400L));
                        e.setCancelled(true);
                        return;
                    }

                    if (this.index3 >= 0) {
                        this.index3 = 0;
                    }

                    boolean changedrot = false;
                    boolean firstmovement = false;
                    this.skippackets = true;

                    for (LatePacket lp : this.Packets) {
                        Packet packet;
                        label57: {
                            packet = lp.getPacket();
                            if (packet instanceof PlayerMoveC2SPacket c03 && !firstmovement) {
                                firstmovement = true;
                                break label57;
                            }

                            if (!changedrot) {
                                if (packet instanceof PlayerMoveC2SPacket c03 && c03.changesPosition()) {
                                    packet = new Full(
                                        c03.x, c03.y, c03.z, this.lastyaw, this.lastpitch, c03.onGround, c03.horizontalCollision
                                    );
                                    changedrot = true;
                                }
                            } else if (packet instanceof PlayerMoveC2SPacket c03) {
                                if (c03.changesPosition()) {
                                    packet = new PositionAndOnGround(c03.x, c03.y, c03.z, c03.onGround, c03.horizontalCollision);
                                } else {
                                    packet = new OnGroundOnly(c03.onGround, c03.horizontalCollision);
                                }

                                if (c03.changesLook()) {
                                }
                            }
                        }

                        if (packet instanceof PlayerInteractBlockC2SPacket) {
                            changedrot = false;
                        }

                        PacketHelper.Values.sendPacket(packet, 5);
                    }

                    this.skippackets = false;
                    this.Packets.clear();
                    this.index7 = 2;
                } else if (this.index7 > 0) {
                    this.index7--;
                } else {
                    this.Packets.add(new LatePacket(e.getPacket(), System.currentTimeMillis() + 400L));
                    e.setCancelled(true);
                }
            }
        }
    }

    public void sendAllPackets() {
        this.skippackets = true;

        while (this.Packets.size() > 0) {
            PacketHelper.Values.sendPacket(this.Packets.pollFirst().getPacket(), 5);
        }

        this.skippackets = false;
    }

    public static boolean isTowering() {
        return index5 > 0 && Client.instance.featureManager.getModuleByClass(Scaffold.class).getState();
    }

    public double getNextBlock(BlockPos p, double currdist, int maxdist) {
        if (currdist > (double)maxdist) {
            return (double)maxdist;
        } else if (!BlockPosUtil.placeableblock(p)) {
            return (double)maxdist;
        } else if (currdist < (double)maxdist) {
            BlockPos bestbp = null;
            double bestdist = 999.0;
            int beststate = -1;
            BlockPos beast = p.east();
            BlockPos bdown = p.down();
            BlockPos bnorth = p.north();
            BlockPos bwest = p.west();
            BlockPos bsouth = p.south();
            BlockPos bup = p.up();
            if (!BlockPosUtil.placeableblock(beast)) {
                this.npd = Direction.EAST.getOpposite();
                this.npb = p;
                return currdist + 1.0;
            } else {
                if (this.getNextBlock(beast, currdist + 1.0, maxdist) < bestdist) {
                    bestdist = this.getNextBlock(beast, currdist + 1.0, maxdist);
                    beststate = 1;
                }

                if (!BlockPosUtil.placeableblock(bnorth)) {
                    this.npd = Direction.NORTH.getOpposite();
                    this.npb = p;
                    return currdist + 1.0;
                } else {
                    if (this.getNextBlock(bnorth, currdist + 1.0, maxdist) < bestdist) {
                        bestdist = this.getNextBlock(bnorth, currdist + 1.0, maxdist);
                        beststate = 3;
                    }

                    if (!BlockPosUtil.placeableblock(bwest)) {
                        this.npd = Direction.WEST.getOpposite();
                        this.npb = p;
                        return currdist + 1.0;
                    } else {
                        if (this.getNextBlock(bwest, currdist + 1.0, maxdist) < bestdist) {
                            bestdist = this.getNextBlock(bwest, currdist + 1.0, maxdist);
                            beststate = 4;
                        }

                        if (!BlockPosUtil.placeableblock(bsouth)) {
                            this.npd = Direction.SOUTH.getOpposite();
                            this.npb = p;
                            return currdist + 1.0;
                        } else {
                            if (this.getNextBlock(bsouth, currdist + 1.0, maxdist) < bestdist) {
                                bestdist = this.getNextBlock(bsouth, currdist + 1.0, maxdist);
                                beststate = 5;
                            }

                            if (!BlockPosUtil.placeableblock(bdown)) {
                                this.npd = Direction.DOWN.getOpposite();
                                this.npb = p;
                                return currdist + 1.0;
                            } else {
                                if (this.getNextBlock(bdown, currdist + 1.0, maxdist) < bestdist) {
                                    bestdist = this.getNextBlock(bdown, currdist + 1.0, maxdist);
                                    beststate = 2;
                                }

                                if (bestdist < (double)maxdist) {
                                    if (beststate == 1) {
                                        this.getNextBlock(beast, currdist + 1.0, maxdist);
                                    }

                                    if (beststate == 2) {
                                        this.getNextBlock(bdown, currdist + 1.0, maxdist);
                                    }

                                    if (beststate == 3) {
                                        this.getNextBlock(bnorth, currdist + 1.0, maxdist);
                                    }

                                    if (beststate == 4) {
                                        this.getNextBlock(bwest, currdist + 1.0, maxdist);
                                    }

                                    if (beststate == 5) {
                                        this.getNextBlock(bsouth, currdist + 1.0, maxdist);
                                    }

                                    return bestdist;
                                } else {
                                    return (double)maxdist;
                                }
                            }
                        }
                    }
                }
            }
        } else {
            return (double)maxdist;
        }
    }

    public void StartNextBlockNew(BlockPos startp, BlockPos p, double currdist, int maxdist, boolean up) {
        this.bestdist = 999.0;
        this.getNextBlockNew(startp, p, currdist, maxdist, up);
    }

    public boolean getNextBlockNew(BlockPos startp, BlockPos p, double currdist, int maxdist, boolean up) {
        if (currdist > (double)maxdist) {
            return false;
        } else if (!BlockPosUtil.placeableblock(p)) {
            return false;
        } else {
            BlockPos testpos = BlockPosUtil.checkforplaceableblock(p, up);
            if (testpos != null && this.bestdist > currdist) {
                this.bestdist = currdist;
                this.npb = testpos;
                this.npd = BlockPosUtil.getDirection(startp, testpos);
                return true;
            } else {
                BlockPos beast = p.east();
                BlockPos bdown = p.down();
                BlockPos bnorth = p.north();
                BlockPos bwest = p.west();
                BlockPos bsouth = p.south();
                BlockPos bup = p.up();
                boolean finded = false;
                finded = this.getNextBlockNew(startp, beast, currdist + 1.0, maxdist, up) ? true : finded;
                finded = this.getNextBlockNew(startp, bwest, currdist + 1.0, maxdist, up) ? true : finded;
                finded = this.getNextBlockNew(startp, bnorth, currdist + 1.0, maxdist, up) ? true : finded;
                finded = this.getNextBlockNew(startp, bsouth, currdist + 1.0, maxdist, up) ? true : finded;
                finded = this.getNextBlockNew(startp, bdown, currdist + 1.0, maxdist, up) ? true : finded;
                if (up) {
                    finded = this.getNextBlockNew(startp, bup, currdist + 1.0, maxdist, up) ? true : finded;
                }

                return finded;
            }
        }
    }

    public float[] getRotationsBlockPerfect117(BlockPos p, Direction dir) {
        Vec3d center = p.toCenterPos();
        double deltaX2 = 0.0;
        double deltaY2 = 0.0;
        double deltaZ2 = 0.0;
        double diff = 0.501;
        switch (dir) {
            case DOWN:
                deltaY2 = -diff;
                break;
            case UP:
                deltaY2 = diff;
                break;
            case EAST:
                deltaX2 = diff;
                break;
            case WEST:
                deltaX2 = -diff;
                break;
            case NORTH:
                deltaZ2 = -diff;
                break;
            case SOUTH:
                deltaZ2 = diff;
        }

        deltaY2 -= 0.45;
        double playerX = pc.LastPosX;
        double playerY = pc.LastPosY + (double)mc.player.getStandingEyeHeight();
        double playerZ = pc.LastPosZ;
        float deltaX = (float)(center.getX() + deltaX2 - playerX);
        float deltaY = (float)(center.getY() + deltaY2 - playerY);
        float deltaZ = (float)(center.getZ() + deltaZ2 - playerZ);
        float getDistance = Math.abs(deltaX) + Math.abs(deltaZ);
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
        if (deltaX < 0.0F && deltaZ < 0.0F) {
            yaw = (float)(90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        } else if (deltaX > 0.0F && deltaZ < 0.0F) {
            yaw = (float)(-90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        }

        if (yaw < -360.0F) {
            yaw += 360.0F;
        }

        if (yaw > 360.0F) {
            yaw -= 360.0F;
        }

        return new float[]{yaw, pitch};
    }

    public float[] getRotationsBlock(BlockPos p, Direction dir) {
        Vec3d center = p.toCenterPos();
        PacketHelper.Values pc = Client.instance.packet;
        double deltaX2 = 0.0;
        double deltaY2 = 0.0;
        double deltaZ2 = 0.0;
        double diff = 0.5;
        if (dir == Direction.UP) {
            deltaY2 = diff;
        } else if (dir == Direction.DOWN) {
            deltaY2 = -diff;
        } else if (dir == Direction.EAST) {
            deltaX2 = diff;
        } else if (dir == Direction.WEST) {
            deltaX2 = -diff;
        } else if (dir == Direction.NORTH) {
            deltaZ2 = -diff;
        } else if (dir == Direction.SOUTH) {
            deltaZ2 = diff;
        }

        deltaY2 -= 0.4;
        float deltaX = (float)(center.getX() + deltaX2 - (pc.LastPosX + mc.player.getVelocity().x));
        float deltaY = (float)(center.getY() + deltaY2 - (pc.LastPosY + 1.8 + mc.player.getVelocity().y));
        float deltaZ = (float)(center.getZ() + deltaZ2 - (pc.LastPosZ + mc.player.getVelocity().z));
        float getDistance = Math.abs(deltaX) + Math.abs(deltaZ);
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
        if (deltaX < 0.0F && deltaZ < 0.0F) {
            yaw = (float)(90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        } else if (deltaX > 0.0F && deltaZ < 0.0F) {
            yaw = (float)(-90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        }

        if (yaw < -360.0F) {
            yaw += 360.0F;
        }

        if (yaw > 360.0F) {
            yaw -= 360.0F;
        }

        return new float[]{yaw, pitch};
    }
}
