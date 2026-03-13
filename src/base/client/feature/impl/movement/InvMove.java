package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.exploit.TeleportBack;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Queue;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.AirBlockItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;

public class InvMove extends Module {
    boolean ismoving = false;
    private Queue<Packet> clickPackets = new LinkedList<>();
    private Queue<ClickSlotC2SPacket> C0Es = new LinkedList<>();
    private Deque<KeyBinding> keys = new LinkedList<>();
    public static BooleanSetting OnlyInv = new BooleanSetting("Only none Inventory", false, () -> true);
    public static BooleanSetting Sprint = new BooleanSetting("Allow Sprint", true, () -> true);
    public static BooleanSetting Sneak = new BooleanSetting("Allow Sneak", true, () -> true);
    public static BooleanSetting Jump = new BooleanSetting("Allow Jump", true, () -> true);
    public ModeSetting mode = new ModeSetting("Mode", "Vanilla", () -> true, "PredictionAC", "Matrix", "Vanilla");

    public InvMove() {
        super(
            "InvMove",
            "\u043f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0434\u0432\u0438\u0433\u0430\u0442\u0441\u044c\u044f \u0441 \u043e\u0442\u043a\u0440\u044b\u0442\u044b\u043c \u0438\u043d\u0432\u0435\u043d\u0442\u043e\u0440\u0435\u043c",
            Type.Movement
        );
        this.addSettings(new Setting[]{this.mode, Sprint, OnlyInv});
    }

    @Override
    public void onEnable() {
        this.C0Es.clear();
        this.ismoving = false;
        this.clickPackets.clear();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        this.sendc0es();
        super.onDisable();
    }

    @EventTarget
    public void onEMI(EventMoveInput e) {
        if (this.mode.getCurrentMode().equals("Matrix") && this.C0Es.size() > 0) {
            e.jump = true;
        }

        this.ismoving = e.backward || e.forward || e.left || e.right || e.jump;
    }

    @EventTarget
    public void omp(EventTick e) {
        if (this.ismovegui()) {
            this.keys.add(mc.options.forwardKey);
            this.keys.add(mc.options.backKey);
            this.keys.add(mc.options.leftKey);
            this.keys.add(mc.options.rightKey);
            if (Jump.isEnabled()) {
                this.keys.add(mc.options.jumpKey);
            }

            if (Sneak.isEnabled()) {
                this.keys.add(mc.options.sneakKey);
            }

            if (Sprint.isEnabled()) {
                this.keys.add(mc.options.sprintKey);
            }

            String var2 = this.mode.getCurrentMode();
            switch (var2) {
                case "Grim":
                    if (mc.player.currentScreenHandler.getCursorStack().getItem() instanceof AirBlockItem) {
                        for (KeyBinding k : this.keys) {
                            k.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), InputUtil.fromTranslationKey(k.getBoundKeyTranslationKey()).getCode()));
                        }
                    } else {
                        for (KeyBinding key : this.keys) {
                            key.setPressed(false);
                            mc.player.setSprinting(false);
                        }
                    }
                    break;
                case "PredictionAC":
                    for (KeyBinding k : new KeyBinding[]{
                        mc.options.forwardKey,
                        mc.options.backKey,
                        mc.options.leftKey,
                        mc.options.rightKey,
                        mc.options.jumpKey,
                        mc.options.sprintKey,
                        mc.options.sneakKey
                    }) {
                        k.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), InputUtil.fromTranslationKey(k.getBoundKeyTranslationKey()).getCode()));
                    }
                    break;
                case "Matrix":
                    for (KeyBinding k : new KeyBinding[]{
                        mc.options.forwardKey,
                        mc.options.backKey,
                        mc.options.leftKey,
                        mc.options.rightKey,
                        mc.options.jumpKey,
                        mc.options.sprintKey,
                        mc.options.sneakKey
                    }) {
                        k.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), InputUtil.fromTranslationKey(k.getBoundKeyTranslationKey()).getCode()));
                    }
                    break;
                case "Vanilla":
                    for (KeyBinding k : new KeyBinding[]{
                        mc.options.forwardKey,
                        mc.options.backKey,
                        mc.options.leftKey,
                        mc.options.rightKey,
                        mc.options.jumpKey,
                        mc.options.sprintKey,
                        mc.options.sneakKey
                    }) {
                        k.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), InputUtil.fromTranslationKey(k.getBoundKeyTranslationKey()).getCode()));
                    }
            }
        }
    }

    @EventTarget
    public void ops(EventSendPacketPost e) {
        if (this.ismovegui()) {
            String var2 = this.mode.getCurrentMode();
            switch (var2) {
                case "Grim":
                    if (mc.currentScreen != null
                        && mc.player.currentScreenHandler.getCursorStack().getItem() instanceof AirBlockItem
                        && e.getPacket() instanceof ClickSlotC2SPacket p
                        && p.actionType() != SlotActionType.PICKUP
                        && p.actionType() != SlotActionType.PICKUP_ALL) {
                        PacketHelper.Values.sendCloseInventoryPacket();
                    }
                    break;
                case "Matrix":
                    if (e.getPacket() instanceof PlayerMoveC2SPacket) {
                        PlayerMoveC2SPacket c03 = (PlayerMoveC2SPacket)e.getPacket();
                        if (!c03.onGround) {
                            this.sendc0es();
                        }
                    }
            }
        }
    }

    @EventTarget
    public void osp(EventSendPacketCancel e) {
        Packet packetp = e.getPacket();
        if (this.ismovegui()) {
            String var3 = this.mode.getCurrentMode();
            switch (var3) {
                case "PredictionAC":
                    if (e.getPacket() instanceof ClickSlotC2SPacket csp && this.ismoving) {
                        this.C0Es.add(csp);
                        e.cancel();
                    }

                    if (packetp instanceof PlayerMoveC2SPacket && !this.ismoving) {
                        this.sendc0es();
                    }
                    break;
                case "Matrix":
                    if (packetp instanceof ClickSlotC2SPacket) {
                        if (!e.isCancelled()) {
                            ClickSlotC2SPacket c0e = (ClickSlotC2SPacket)packetp;
                            if (mc.player.isOnGround()
                                && mc.player.verticalCollision
                                && MoveUtil.ismovingmfms()
                                && !Client.instance.featureManager.getModuleByClass(TeleportBack.class).getState()) {
                                this.C0Es.add(c0e);
                                e.setCancelled(true);
                            }
                        }
                    } else if (packetp instanceof ButtonClickC2SPacket) {
                    }
            }
        }
    }

    boolean ismovegui() {
        return mc.currentScreen instanceof ChatScreen || mc.currentScreen instanceof SignEditScreen || mc.currentScreen == null
            ? false
            : !OnlyInv.isEnabled() || !(mc.currentScreen instanceof GenericContainerScreen);
    }

    void sendc0es() {
        PacketHelper.Values pc = Client.instance.packet;

        for (ClickSlotC2SPacket pa : this.C0Es) {
            PacketHelper.Values.sendPacket(pa, 10, true);
        }

        this.C0Es.clear();
    }
}
