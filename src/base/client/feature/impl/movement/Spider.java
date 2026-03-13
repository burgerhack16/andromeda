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
import base.client.feature.settings.Setting;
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
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.hit.BlockHitResult;

public class Spider extends Module {
    public ModeSetting Mode;
    public boolean jump = false;
    public TimerHelper timerr = new TimerHelper();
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
    public NumberSetting vanillaMotionY;
    public NumberSetting matrixticks;

    public Spider() {
        super("Spider", "\u041b\u0430\u0437\u0430\u0442\u044c \u043f\u043e \u0441\u0442\u0435\u043d\u0430\u043c", Type.Movement);
        this.Mode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix", "IntaveBlock", "Vanilla");
        NumberSetting vanillaMotionY = new NumberSetting("Vanilla Motion", 0.42F, 1.0E-4F, 9.99999F, 0.01F, () -> this.Mode.currentMode.equals("Vanilla"));
        NumberSetting matrixticks = new NumberSetting("Matrix Ticks", 3.0F, 1.0F, 10.0F, 1.0F, () -> this.Mode.currentMode.equals("MatrixLatest"));
        this.addSettings(new Setting[]{this.Mode, matrixticks, vanillaMotionY});
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        this.ticks = 0;
        this.timerEnable = false;
        String var1 = this.Mode.getCurrentMode();
        byte var2 = -1;
        switch (var1.hashCode()) {
            case -1997372447:
                if (var1.equals("Matrix")) {
                    var2 = 0;
                }
            default:
                switch (var2) {
                    case 0:
                        if (pc.prevslotid != mc.player.getInventory().getSelectedSlot()) {
                            PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
                        }
                    default:
                        super.onDisable();
                }
        }
    }

    @Override
    public void onEnable() {
        groundstate = 0;
        String var1 = this.Mode.getCurrentMode();
        switch (var1) {
            case "Matrix":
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
                    Client.instance.featureManager.getModuleByClass(Spider.class).toggle();
                    return;
                }
                break;
            case "IntaveBlock":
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
                    Client.instance.featureManager.getModuleByClass(Spider.class).toggle();
                    return;
                }
        }

        TimerUtil.setTimerspeed(1.0F);
        this.spoofground = false;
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

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost event) {
        PacketHelper.Values pc = Client.instance.packet;
        String mode = this.Mode.getCurrentMode();
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        String mode = this.Mode.getCurrentMode();
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        String mode = this.Mode.getCurrentMode();
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            xt = 0.0;
            zt = 0.0;
        }

        byte var11 = -1;
        switch (mode.hashCode()) {
            case 1897755483:
                if (mode.equals("Vanilla")) {
                    var11 = 0;
                }
            default:
                switch (var11) {
                    case 0:
                        if (mc.player.horizontalCollision && !mc.player.isClimbing()) {
                            MoveUtil.setmotY((double)this.vanillaMotionY.getValue());
                        }
                }
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        String mode = this.Mode.getCurrentMode();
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
        String mode = this.Mode.getCurrentMode();
        switch (mode) {
            case "Matrix":
                if (!mc.player.horizontalCollision || mc.player.isClimbing()) {
                    this.index1 = 0;
                    if (pc.prevslotid != mc.player.getInventory().getSelectedSlot()) {
                        PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
                    }

                    return;
                }

                Direction npd = Direction.UP;
                BlockPos blockPos = BlockPos.ORIGIN;
                BlockPos bpp = new BlockPos(mc.player.getBlockX(), mc.player.getBlockY() - 1, mc.player.getBlockZ());
                if (!mc.world.getBlockState(bpp.down()).isAir()) {
                    blockPos = bpp.down();
                } else if (!mc.world.getBlockState(bpp.south()).isAir()) {
                    blockPos = bpp.south();
                    npd = Direction.NORTH;
                } else if (!mc.world.getBlockState(bpp.north()).isAir()) {
                    blockPos = bpp.north();
                    npd = Direction.SOUTH;
                } else if (!mc.world.getBlockState(bpp.east()).isAir()) {
                    blockPos = bpp.east();
                    npd = Direction.WEST;
                } else if (!mc.world.getBlockState(bpp.west()).isAir()) {
                    blockPos = bpp.west();
                    npd = Direction.EAST;
                }

                if (blockPos.equals(BlockPos.ORIGIN)) {
                    this.index1 = 0;
                    if (pc.prevslotid != mc.player.getInventory().getSelectedSlot()) {
                        PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
                    }

                    return;
                }

                int slott = mc.player.getInventory().getSelectedSlot();
                if ((float)this.index1 % this.matrixticks.getValue() == 0.0F) {
                    groundstate = 2;
                    mc.player.jump();
                    e.setOnGround(true);
                }

                boolean selected = mc.player.getInventory().getSelectedStack().getItem() instanceof BlockItem;
                if (!selected && InventoryUtil.getblockhotbarslot() != -1 && pc.prevslotid != InventoryUtil.getblockhotbarslot()) {
                    PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(InventoryUtil.getblockhotbarslot()));
                }

                if (!ACUtil.ismatrixonground()) {
                    HitResult hr = TraceUtil.ClientpickNew(
                        12.0,
                        1.0F,
                        false,
                        npd.equals(Direction.UP) ? mc.player.getYaw() : npd.getPositiveHorizontalDegrees(),
                        npd.equals(Direction.UP) ? 90.0F : mc.player.getPitch()
                    );
                    BlockHitResult bhr = (BlockHitResult)hr;
                    bhr = bhr.withBlockPos(blockPos).withSide(npd);
                    PacketHelper.Values.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, bhr, mc.world.getPendingUpdateManager().incrementSequence().getSequence()));
                }

                this.index1++;
        }
    }

    @EventTarget
    public void onEMI(EventMoveInput e) {
        String mode = this.Mode.getCurrentMode();
    }

    @EventTarget
    public void onSendPacket(EventSendPacketCancel e) {
        if (!e.isCancelled()) {
            String mode = this.Mode.getCurrentMode();
            Packet<?> packetp = e.getPacket();
        }
    }
}
