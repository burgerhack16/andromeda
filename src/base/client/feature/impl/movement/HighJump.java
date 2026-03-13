package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.SelfDamage;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.inventory.InventoryUtil;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import base.client.helpers.utils.TraceUtil;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import base.mixin.client.accessors.ServerboundMovePlayerPacketAccessor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class HighJump extends Module {
    public ModeSetting hmode;
    public NumberSetting motionBoost;
    public boolean jump = false;
    public TimerHelper timerr = new TimerHelper();
    public static ModeSetting MHMode;
    public static ModeSetting GHMode;
    public static ModeSetting IHMode;
    public static ModeSetting PMode;
    double lastMotY = 0.0;
    int index1 = 0;
    int index2 = 0;
    int index3 = 0;
    int index4 = 0;
    int index5 = 0;
    int index6 = 0;
    int index7 = 0;
    int index8 = 0;
    private int ticks = 0;
    private boolean timerEnable = false;
    boolean spoofground = false;
    public static int groundstate = 0;
    public NumberSetting mdBoost = new NumberSetting(
        "Matrix Default Motion", 0.999F, 1.0E-4F, 0.99999F, 0.001F, () -> MHMode.isVisible() && MHMode.getCurrentMode().equals("Default")
    );
    public NumberSetting vanillaMotionY = new NumberSetting("Vanilla MotionY", 2.999F, 1.0E-4F, 9.99999F, 0.01F, () -> this.hmode.currentMode.equals("Vanilla"));
    NumberSetting MatrixDamageVer = new NumberSetting(
        "Matrix Damage Vertical", 4.0F, 0.1F, 9.99F, 0.001F, () -> this.hmode.getCurrentMode().equals("Matrix") && MHMode.getCurrentMode().equals("Damage")
    );
    BooleanSetting DamageBoostHor = new BooleanSetting(
        "Boost Horizontal", false, () -> this.hmode.getCurrentMode().equals("Matrix") && MHMode.getCurrentMode().equals("Damage")
    );
    NumberSetting MatrixDamageHor = new NumberSetting(
        "Matrix Damage Horizontal",
        1.97F,
        0.1F,
        1.97F,
        0.001F,
        () -> this.hmode.getCurrentMode().equals("Matrix") && MHMode.getCurrentMode().equals("Damage") && this.DamageBoostHor.isEnabled()
    );
    public static BooleanSetting AutoDamage;
    public static BooleanSetting Ver188MM;
    public static BooleanSetting AutoDisable = new BooleanSetting("Server Join Auto Disable", true, () -> true);

    public HighJump() {
        super(
            "HighJump",
            "\u0412\u044b \u043f\u043e\u0434\u043b\u0435\u0442\u0430\u0435\u0442\u0435 \u043d\u0430 \u0431\u043e\u043b\u044c\u0448\u0443\u044e \u0432\u044b\u0441\u043e\u0442\u0443",
            Type.Movement
        );
        this.hmode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix", "Vanilla", "Intave", "Grim", "Polar");
        MHMode = new ModeSetting("Matrix Mode", "Default", () -> this.hmode.getCurrentMode().equals("Matrix"), "Damage", "Default", "Block");
        GHMode = new ModeSetting("Grim Mode", "Exploit1", () -> this.hmode.getCurrentMode().equals("Grim"), "Exploit1", "ExploitPre");
        IHMode = new ModeSetting("Intave Mode", "Damage1", () -> this.hmode.getCurrentMode().equals("Intave"), "Damage1");
        PMode = new ModeSetting("Polar Mode", "Simple1", () -> this.hmode.getCurrentMode().equals("Polar"), "Simple1");
        AutoDamage = new BooleanSetting("Auto Damage", false, () -> this.hmode.getCurrentMode().equals("Matrix") && MHMode.getCurrentMode().equals("Damage"));
        Ver188MM = new BooleanSetting("1.8.8", false, () -> MHMode.isVisible() && MHMode.getCurrentMode().equals("Damage"));
        this.addSettings(
            new Setting[]{
                this.hmode,
                MHMode,
                AutoDamage,
                this.vanillaMotionY,
                this.mdBoost,
                GHMode,
                IHMode,
                PMode,
                this.MatrixDamageVer,
                Ver188MM,
                this.DamageBoostHor,
                this.MatrixDamageHor,
                this.motionBoost,
                AutoDisable
            }
        );
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        this.ticks = 0;
        this.timerEnable = false;
        String var1 = this.hmode.getCurrentMode();
        byte var2 = -1;
        switch (var1.hashCode()) {
            case -1997372447:
                if (var1.equals("Matrix")) {
                    var2 = 0;
                }
            default:
                switch (var2) {
                    case 0:
                        String var3 = MHMode.getCurrentMode();
                        byte var4 = -1;
                        switch (var3.hashCode()) {
                            case 64279661:
                                if (var3.equals("Block")) {
                                    var4 = 0;
                                }
                            default:
                                switch (var4) {
                                    case 0:
                                        if (pc.prevslotid != mc.player.getInventory().getSelectedSlot()) {
                                            PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
                                        }
                                }
                        }
                    default:
                        super.onDisable();
                }
        }
    }

    @Override
    public void onEnable() {
        groundstate = 0;
        String var1 = this.hmode.getCurrentMode();
        byte var2 = -1;
        switch (var1.hashCode()) {
            case -1997372447:
                if (var1.equals("Matrix")) {
                    var2 = 0;
                }
            default:
                switch (var2) {
                    case 0:
                        String var3 = MHMode.getCurrentMode();
                        byte var4 = -1;
                        switch (var3.hashCode()) {
                            case 64279661:
                                if (var3.equals("Block")) {
                                    var4 = 0;
                                }
                            default:
                                switch (var4) {
                                    case 0:
                                        if (InventoryUtil.getblockhotbarslot() == -1) {
                                            ChatHelper.addChatMessage(
                                                "\u0412 \u0445\u043e\u0442\u0431\u0430\u0440\u0435 \u0434\u043e\u043b\u0436\u043d\u044b \u0431\u044b\u0442\u044c \u0431\u043b\u043e\u043a\u0438"
                                            );
                                            NotificationManager.publicity(
                                                "\u041e\u0448\u0438\u0431\u043a\u0430",
                                                Formatting.RED
                                                    + "\u0412 \u0445\u043e\u0442\u0431\u0430\u0440\u0435 \u0434\u043e\u043b\u0436\u043d\u044b \u0431\u044b\u0442\u044c \u0431\u043b\u043e\u043a\u0438",
                                                4,
                                                NotificationType.ERROR
                                            );
                                            Client.instance.featureManager.getModuleByClass(HighJump.class).toggle();
                                            return;
                                        }
                                }
                        }
                    default:
                        TimerUtil.setTimerspeed(1.0F);
                        this.spoofground = false;
                        if (AutoDamage.isEnabled() && this.hmode.getCurrentMode().equals("Matrix") && MHMode.getCurrentMode().equals("Damage")) {
                            Client.instance.featureManager.getModuleByClass(SelfDamage.class).onEnable();
                            Client.instance.featureManager.getModuleByClass(SelfDamage.class).state = true;
                        }

                        this.ticks = 0;
                        this.index1 = 0;
                        this.index2 = 0;
                        this.index3 = 0;
                        this.index4 = 0;
                        this.index5 = 0;
                        this.index6 = 0;
                        this.index7 = 0;
                        this.index8 = 0;
                        this.lastMotY = 0.0;
                        super.onEnable();
                }
        }
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost event) {
        PacketHelper.Values pc = Client.instance.packet;
        String mode = this.hmode.getCurrentMode();
        byte var5 = -1;
        switch (mode.hashCode()) {
            case 2228079:
                if (mode.equals("Grim")) {
                    var5 = 0;
                }
            default:
                switch (var5) {
                    case 0:
                        String gmode = GHMode.getCurrentMode();
                        byte var8 = -1;
                        switch (gmode.hashCode()) {
                            case -554980040:
                                if (gmode.equals("ExploitPre")) {
                                    var8 = 0;
                                }
                            default:
                                switch (var8) {
                                    case 0:
                                        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
                                            this.index3 = 1;
                                        }
                                }
                        }
                }
        }
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof GameJoinS2CPacket && AutoDisable.isEnabled()) {
            this.toggle();
        }

        String mode = this.hmode.getCurrentMode();
        switch (mode) {
            case "Grim":
                String gmode = GHMode.getCurrentMode();
                byte var13 = -1;
                switch (gmode.hashCode()) {
                    case -554980040:
                        if (gmode.equals("ExploitPre")) {
                            var13 = 0;
                        }
                    default:
                        switch (var13) {
                            case 0:
                                if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == mc.player.getId()) {
                                    EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)e.getPacket();
                                    if (s12.getVelocityY() < 0.0) {
                                        this.toggle();
                                        return;
                                    }
                                }

                                return;
                            default:
                                return;
                        }
                }
            case "Intave":
                String imode = IHMode.getCurrentMode();
                switch (imode) {
                    case "Damage1":
                        boolean iss12 = e.getPacket() instanceof ExplosionS2CPacket
                            || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == mc.player.getId();
                        if (iss12 && this.index2 == 0) {
                            this.index2 = 1;
                            e.setCancelled(true);
                            TimerUtil.setTimerspeed(1.0F);
                        }

                        return;
                    default:
                        return;
                }
            case "Matrix":
                String mmode = MHMode.getCurrentMode();
                switch (mmode) {
                    case "Damage":
                        boolean iss12 = e.getPacket() instanceof ExplosionS2CPacket
                            || e.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == mc.player.getId();
                        if (iss12) {
                            e.cancel();
                            this.index2 = 1;
                            MoveUtil.limit2speed(0.1);
                        } else if (e.getPacket() instanceof PlayerPositionLookS2CPacket) {
                            PlayerPositionLookS2CPacket s08 = (PlayerPositionLookS2CPacket)e.getPacket();
                            if (this.index2 == 1) {
                                e.cancel();
                                mc.player
                                    .setPosition(
                                        s08.change().position().x, s08.change().position().y, s08.change().position().z
                                    );
                                if (Ver188MM.isEnabled()) {
                                    PacketHelper.Values.sendPacket(
                                        new PositionAndOnGround(
                                            s08.change().position().x,
                                            s08.change().position().y,
                                            s08.change().position().z,
                                            false,
                                            false
                                        ),
                                        10,
                                        true
                                    );
                                } else {
                                    pc.LastTpNum++;
                                    PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(s08.teleportId()));
                                }

                                if (this.lastMotY != 0.0) {
                                    MoveUtil.setmotY(this.lastMotY);
                                }

                                this.index5 = 0;
                                mc.player.setOnGround(false);
                                MoveUtil.minstrafe(0.1);
                                if (this.DamageBoostHor.isEnabled()) {
                                    MoveUtil.smartstrafe((double)this.MatrixDamageHor.getValue());
                                    if (this.index3 == 1) {
                                        MoveUtil.mult2ds(0.9);
                                    }
                                }

                                this.index4 = 0;
                                this.index3++;
                            }

                            if (this.index3 >= 9) {
                                this.toggle();
                            }
                        }
                }
        }
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        String mode = this.hmode.getCurrentMode();
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            xt = 0.0;
            zt = 0.0;
        }

        switch (mode) {
            case "Vanilla":
                if (mc.player.isOnGround() && mc.player.verticalCollision) {
                    MoveUtil.setmotY((double)this.vanillaMotionY.getValue());
                    this.toggle();
                }
                break;
            case "Intave":
                String imode = IHMode.getCurrentMode();
                byte var19 = -1;
                switch (imode.hashCode()) {
                    case -1193575806:
                        if (imode.equals("Damage1")) {
                            var19 = 0;
                        }
                    default:
                        switch (var19) {
                            case 0:
                                if (this.index2 == 1) {
                                    if (this.ticks == 0) {
                                        TimerUtil.setTimerspeed(1.0F);
                                        MoveUtil.stop2();
                                        if (mc.player.isOnGround() && mc.player.verticalCollision) {
                                            MoveUtil.setmotY(0.42);
                                        }
                                    }

                                    if (this.ticks == 13) {
                                        TimerUtil.setTimerspeed(1.0F);
                                    }

                                    this.ticks++;
                                }

                                return;
                            default:
                                return;
                        }
                }
            case "Grim":
                String gmode = GHMode.getCurrentMode();
                switch (gmode) {
                    case "Exploit1":
                        if (this.ticks == 0) {
                            mc.player.jump();
                        }

                        TimerUtil.setTimerspeed(1.1F);
                        if (this.ticks > 0) {
                            PacketHelper.Values.sendPacket(new OnGroundOnly(false, false), 10, true);
                            PacketHelper.Values.sendPacket(new ClientTickEndC2SPacket(), 10);
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING, 0), 5, true);
                            PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING, 0), 10, true);
                            PacketHelper.Values.sendPacket(new OnGroundOnly(false, false), 10, true);
                            PacketHelper.Values.sendPacket(new ClientTickEndC2SPacket(), 10);
                            MoveUtil.stop3();
                        }

                        this.ticks++;
                        return;
                    case "ExploitPre":
                        if (this.index1 == 0) {
                            mc.player.jump();
                        }

                        if (this.index1 == 1) {
                            this.index2 = 1;

                            for (int i = 0; i < 20; i++) {
                                PacketHelper.Values.sendPacket(new OnGroundOnly(false, mc.player.horizontalCollision), 10);
                            }

                            this.index3 = 1;
                        }

                        this.index1++;
                        return;
                    default:
                        return;
                }
            case "Polar":
                String pmode = PMode.getCurrentMode();
                byte i = -1;
                switch (pmode.hashCode()) {
                    case -536437601:
                        if (pmode.equals("Simple1")) {
                            i = 0;
                        }
                    default:
                        switch (i) {
                            case 0:
                                if (this.ticks > 3 && mc.player.verticalCollision && mc.player.isOnGround()) {
                                    this.toggle();
                                    return;
                                }

                                if (this.ticks == 0) {
                                    PacketHelper.Values.sendPacket(
                                        new Full(
                                            mc.player.getX() + xt * 1.0,
                                            mc.player.getY() + 0.6,
                                            mc.player.getZ() + zt * 1.0,
                                            0.0F,
                                            0.0F,
                                            true,
                                            mc.player.horizontalCollision
                                        ),
                                        10
                                    );
                                    TimerUtil.setTimerspeed(0.1);
                                } else if (this.ticks == 1) {
                                    mc.player.jump();
                                    MoveUtil.setmotY(0.6);
                                    TimerUtil.setTimerspeed(1.0F);
                                } else {
                                    double var17 = 0.00249;
                                }

                                this.ticks++;
                        }
                }
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        String mode = this.hmode.getCurrentMode();
        String mmode = MHMode.getCurrentMode();
        PacketHelper.Values pc = Client.instance.packet;
        if (mode.equals("Matrix")) {
            if (mmode.equals("Default")) {
                if (this.spoofground) {
                    mc.player.setOnGround(false);
                    MoveUtil.setmotY((double)this.mdBoost.getValue());
                    this.toggle();
                }
            } else if (mmode.equals("Damage") && this.spoofground) {
                mc.player.setOnGround(false);
                this.spoofground = false;
            }
        }

        if (groundstate == 1) {
            mc.player.setOnGround(false);
            groundstate = 0;
        } else if (groundstate == 2) {
            mc.player.setOnGround(true);
            groundstate = 0;
        }
    }

    @EventTarget
    public void onPreMotion(EventPreMotion e) {
        String mode = this.hmode.getCurrentMode();
        String mmode = MHMode.getCurrentMode();
        PacketHelper.Values pc = Client.instance.packet;
        label128:
        switch (mode) {
            case "Matrix":
                switch (mmode) {
                    case "Block":
                        if (mc.player.getY() - ACUtil.findnearestgroundY10() > 4.0
                            || !ACUtil.isground() && mc.player.getVelocity().y < 0.0) {
                            this.toggle();
                            return;
                        }

                        int slott = mc.player.getInventory().getSelectedSlot();
                        if (this.index1 % 2 == 0) {
                            groundstate = 2;
                            mc.player.jump();
                            e.setOnGround(true);
                        }

                        boolean selected = mc.player.getInventory().getSelectedStack().getItem() instanceof BlockItem;
                        if (!selected && InventoryUtil.getblockhotbarslot() != -1 && pc.prevslotid != InventoryUtil.getblockhotbarslot()) {
                            PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(InventoryUtil.getblockhotbarslot()));
                        }

                        BlockPos bpp = new BlockPos(mc.player.getBlockX(), (int)ACUtil.findnearestgroundY10(), mc.player.getBlockZ());
                        HitResult hr = TraceUtil.ClientpickNew(12.0, 1.0F, false, mc.player.getYaw(), 90.0F);
                        BlockHitResult bhr = (BlockHitResult)hr;
                        bhr = bhr.withBlockPos(bpp).withSide(Direction.UP);
                        PacketHelper.Values.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, bhr, mc.world.getPendingUpdateManager().incrementSequence().getSequence()));
                        this.index1++;
                        break label128;
                    case "Default":
                        if (!mc.player.verticalCollision || !mc.player.isOnGround()) {
                            this.ticks = -2;
                        }

                        if (this.ticks >= 0) {
                            this.spoofground = true;
                            e.setOnGround(false);
                        }

                        this.ticks++;
                        break label128;
                    case "Damage":
                        if (this.index2 == 1) {
                            e.setOnGround(false);
                            this.spoofground = true;
                            if (this.ticks == 0) {
                                MoveUtil.setmotY((double)this.MatrixDamageVer.getValue());
                                this.lastMotY = 0.0;
                                MoveUtil.minstrafe(0.1);
                                if (this.DamageBoostHor.isEnabled()) {
                                    MoveUtil.smartstrafe(1.97);
                                }

                                this.index4 = 0;
                                TimerUtil.setTimerspeed(0.3F);
                                this.index5 = 1;
                            }

                            if (this.ticks == 1 && this.index4 == 0) {
                                this.lastMotY = mc.player.getVelocity().getY();
                            }

                            if (this.index4 == 2) {
                                TimerUtil.reset();
                            }

                            if (this.index4 >= 7) {
                                this.toggle();
                            }

                            this.index4++;
                            this.ticks++;
                        }
                    default:
                        break label128;
                }
            case "Grim":
                String gmode = GHMode.getCurrentMode();
                switch (gmode) {
                    case "ExploitPre":
                        e.setPitch((float)((double)pc.LastPitch + Math.random() * 0.001));
                        e.setYaw((float)((double)pc.LastYaw + Math.random() * 0.001));
                        if (this.index2 == 0) {
                            return;
                        }

                        TimerUtil.setTimerspeed(10.0F);
                        MoveUtil.setmotY(0.42);
                        if (this.index3 == 1) {
                            this.index3 = 2;
                            TimerUtil.setTimerspeed(1.0F);
                            this.index6 = 0;
                            this.index7 = 0;
                        } else if (this.index3 == 2) {
                            for (int i = 0; i < 2; i++) {
                                PacketHelper.Values.sendPacket(new OnGroundOnly(false, mc.player.horizontalCollision), 10);
                            }

                            this.index5 = 1;
                            this.index7 = 1;
                            MoveUtil.stop3();
                            this.index3 = 0;
                        } else {
                            MoveUtil.stop3();
                            this.index5 = 1;
                            this.index6++;
                            if ((float)this.index6 > 6.0F * TimerUtil.getTimerspeed()) {
                                this.toggle();
                            }

                            this.index7 = 1;
                        }
                }
        }

        String highJumpMode = this.hmode.currentMode;
        this.setSuffix(highJumpMode);
    }

    @EventTarget
    public void onEMI(EventMoveInput e) {
        String mode = this.hmode.getCurrentMode();
        String mmode = MHMode.getCurrentMode();
        switch (mode) {
            case "Matrix":
                byte var8 = -1;
                switch (mmode.hashCode()) {
                    case 2039707535:
                        if (mmode.equals("Damage")) {
                            var8 = 0;
                        }
                    default:
                        switch (var8) {
                            case 0:
                                if (this.index2 == 1 && this.index4 < 5) {
                                    e.backward = false;
                                    e.forward = false;
                                    e.jump = false;
                                    e.sneak = false;
                                    e.sprint = false;
                                    e.left = false;
                                    e.right = false;
                                }

                                return;
                            default:
                                return;
                        }
                }
            case "Grim":
                byte var7 = -1;
                switch (mmode.hashCode()) {
                    case -554980040:
                        if (mmode.equals("ExploitPre")) {
                            var7 = 0;
                        }
                    default:
                        switch (var7) {
                            case 0:
                                if (this.index7 == 1) {
                                    e.backward = false;
                                    e.forward = false;
                                    e.jump = false;
                                    e.sneak = false;
                                    e.sprint = false;
                                    e.left = false;
                                    e.right = false;
                                }
                        }
                }
        }
    }

    @EventTarget
    public void onSendPacket(EventSendPacketCancel e) {
        if (!e.isCancelled()) {
            String mode = this.hmode.getCurrentMode();
            Packet<?> packetp = e.getPacket();
            switch (mode) {
                case "Intave":
                    String imode = IHMode.getCurrentMode();
                    byte var12 = -1;
                    switch (imode.hashCode()) {
                        case -2099899231:
                            if (imode.equals("Intave")) {
                                var12 = 0;
                            }
                        default:
                            switch (var12) {
                                case 0:
                                    if (packetp instanceof CommonPongC2SPacket && this.index2 == 1 && this.ticks < 11) {
                                        e.setCancelled(true);
                                    }

                                    return;
                                default:
                                    return;
                            }
                    }
                case "Matrix":
                    String mmode = MHMode.getCurrentMode();
                    byte var9 = -1;
                    switch (mmode.hashCode()) {
                        case 2039707535:
                            if (mmode.equals("Damage")) {
                                var9 = 0;
                            }
                        default:
                            switch (var9) {
                                case 0:
                                    if (packetp instanceof PlayerMoveC2SPacket c03 && this.index2 == 1) {
                                        ServerboundMovePlayerPacketAccessor accessor = (ServerboundMovePlayerPacketAccessor)packetp;
                                        accessor.setOnGround(false);
                                    }

                                    return;
                                default:
                                    return;
                            }
                    }
                case "Grim":
                    String gmode = GHMode.getCurrentMode();
                    byte c03 = -1;
                    switch (gmode.hashCode()) {
                        case -554980040:
                            if (gmode.equals("ExploitPre")) {
                                c03 = 0;
                            }
                        default:
                            switch (c03) {
                                case 0:
                                    if (e.getPacket() instanceof PlayerMoveC2SPacket) {
                                        PlayerMoveC2SPacket c03x = (PlayerMoveC2SPacket)packetp;
                                        if (this.index5 == 1) {
                                            this.index5 = 0;
                                            e.cancel();
                                        }
                                    }
                            }
                    }
            }
        }
    }
}
