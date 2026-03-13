package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventBlockBreaking;
import base.client.event.events.impl.packet.EventSendPacketModify;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class AutoTool extends Module {
    int bestdigitem = -1;
    int statechange = 0;
    int statechanges = 0;
    public ModeSetting DMode = new ModeSetting("Mode", "Simple", () -> true, "Simple", "SilentV1");
    public BooleanSetting InvCheck = new BooleanSetting("Check Inventory", false, () -> this.DMode.getCurrentMode().equals("SilentV1"));
    public BooleanSetting StartBypass = new BooleanSetting("Start Bypass", false, () -> this.DMode.getCurrentMode().equals("SilentV1"));

    public AutoTool() {
        super(
            "AutoTool",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0431\u0435\u0440\u0435\u0442 \u043b\u0443\u0447\u0448\u0438\u0439 \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442 \u0432 \u0440\u0443\u043a\u0438 \u043f\u0440\u0438 \u043b\u043e\u043c\u0430\u043d\u0438\u0438 \u0431\u043b\u043e\u043a\u0430",
            Type.Player
        );
        this.addSettings(new Setting[]{this.DMode, this.InvCheck, this.StartBypass});
    }

    @Override
    public void onEnable() {
        this.statechanges = 0;
        this.bestdigitem = -1;
        this.statechange = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onBlockInteract(EventBlockBreaking event) {
        BlockPos blockPos = mc.interactionManager.currentBreakingPos;
        Block block = mc.world.getBlockState(blockPos).getBlock();
        ItemStack current = mc.player.getInventory().getSelectedStack();
        float power = current.getMiningSpeedMultiplier(block.getDefaultState());
        int itemCount = -1;
        String var7 = this.DMode.getCurrentMode();
        switch (var7) {
            case "Simple":
                for (int i = 0; i < 9; i++) {
                    ItemStack itemStack = mc.player.getInventory().getStack(i);
                    if (itemStack.getMiningSpeedMultiplier(block.getDefaultState()) > power) {
                        power = itemStack.getMiningSpeedMultiplier(block.getDefaultState());
                        itemCount = i;
                    }
                }

                if (itemCount != -1) {
                    mc.player.getInventory().setSelectedSlot(itemCount);
                }
                break;
            case "SilentV1":
                if (this.InvCheck.isEnabled()) {
                    int itemCount1 = -1;

                    for (int ix = 0; ix < 9; ix++) {
                        ItemStack itemStack = mc.player.getInventory().getStack(ix);
                        if (itemStack.getMiningSpeedMultiplier(block.getDefaultState()) > power) {
                            power = itemStack.getMiningSpeedMultiplier(block.getDefaultState());
                            itemCount1 = ix;
                        }
                    }

                    for (int ixx = 0; ixx < mc.player.currentScreenHandler.slots.size(); ixx++) {
                        ItemStack itemStack = mc.player.currentScreenHandler.getSlot(ixx).getStack();
                        if (itemStack.getMiningSpeedMultiplier(block.getDefaultState()) > power) {
                            power = itemStack.getMiningSpeedMultiplier(block.getDefaultState());
                            itemCount = ixx;
                        }
                    }

                    if (itemCount != -1) {
                        this.statechange = 2;
                        this.bestdigitem = itemCount;
                        mc.player.getInventory().setSelectedStack(mc.player.getInventory().getStack(this.bestdigitem));
                        mc.interactionManager.currentBreakingProgress = mc.interactionManager.currentBreakingProgress
                            + mc.world.getBlockState(blockPos).calcBlockBreakingDelta(mc.player, mc.player.getWorld(), blockPos);
                        mc.player.getInventory().setSelectedStack(current);
                        mc.interactionManager.currentBreakingProgress = mc.interactionManager.currentBreakingProgress
                            - mc.world.getBlockState(blockPos).calcBlockBreakingDelta(mc.player, mc.player.getWorld(), blockPos);
                    } else if (itemCount1 != -1) {
                        this.statechange = 1;
                        this.bestdigitem = itemCount1;
                        mc.player.getInventory().setSelectedStack(mc.player.getInventory().getStack(this.bestdigitem));
                        mc.interactionManager.currentBreakingProgress = mc.interactionManager.currentBreakingProgress
                            + mc.world.getBlockState(blockPos).calcBlockBreakingDelta(mc.player, mc.player.getWorld(), blockPos);
                        mc.player.getInventory().setSelectedStack(current);
                        mc.interactionManager.currentBreakingProgress = mc.interactionManager.currentBreakingProgress
                            - mc.world.getBlockState(blockPos).calcBlockBreakingDelta(mc.player, mc.player.getWorld(), blockPos);
                    }
                } else {
                    for (int ixxx = 0; ixxx < 9; ixxx++) {
                        ItemStack itemStack = mc.player.getInventory().getStack(ixxx);
                        if (itemStack.getMiningSpeedMultiplier(block.getDefaultState()) > power) {
                            power = itemStack.getMiningSpeedMultiplier(block.getDefaultState());
                            itemCount = ixxx;
                        }
                    }

                    if (itemCount != -1 && itemCount != mc.player.getInventory().getSelectedSlot()) {
                        this.statechange = 1;
                        this.bestdigitem = itemCount;
                        mc.player.getInventory().setSelectedStack(mc.player.getInventory().getStack(this.bestdigitem));
                        mc.interactionManager.currentBreakingProgress = mc.interactionManager.currentBreakingProgress
                            + mc.world.getBlockState(blockPos).calcBlockBreakingDelta(mc.player, mc.player.getWorld(), blockPos);
                        mc.player.getInventory().setSelectedStack(current);
                        mc.interactionManager.currentBreakingProgress = mc.interactionManager.currentBreakingProgress
                            - mc.world.getBlockState(blockPos).calcBlockBreakingDelta(mc.player, mc.player.getWorld(), blockPos);
                    }
                }
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketModify e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (e.getPermissionidstate() < 1 && e.getPacket() instanceof PlayerActionC2SPacket) {
            PlayerActionC2SPacket c07 = (PlayerActionC2SPacket)packetp;
            if (this.DMode.getCurrentMode().equals("SilentV1")) {
                if (c07.getAction() == Action.STOP_DESTROY_BLOCK) {
                    if (this.statechange == 1) {
                        PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.bestdigitem));
                    } else if (this.statechange == 2) {
                        mc.interactionManager
                            .clickSlot(
                                mc.player.currentScreenHandler.syncId,
                                this.bestdigitem,
                                mc.player.getInventory().getSelectedSlot(),
                                SlotActionType.SWAP,
                                mc.player
                            );
                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                    }
                } else if (c07.getAction() == Action.START_DESTROY_BLOCK && this.StartBypass.isEnabled()) {
                    BlockPos blockPos = mc.interactionManager.currentBreakingPos;
                    Block block = mc.world.getBlockState(blockPos).getBlock();
                    ItemStack current = mc.player.getInventory().getSelectedStack();
                    float power = current.getMiningSpeedMultiplier(block.getDefaultState());
                    int itemCount = -1;
                    if (this.InvCheck.isEnabled()) {
                        int itemCount1 = -1;

                        for (int i = 0; i < 9; i++) {
                            ItemStack itemStack = mc.player.getInventory().getStack(i);
                            if (itemStack.getMiningSpeedMultiplier(block.getDefaultState()) > power) {
                                power = itemStack.getMiningSpeedMultiplier(block.getDefaultState());
                                itemCount1 = i;
                            }
                        }

                        for (int ix = 0; ix < mc.player.currentScreenHandler.slots.size(); ix++) {
                            ItemStack itemStack = mc.player.currentScreenHandler.getSlot(ix).getStack();
                            if (itemStack.getMiningSpeedMultiplier(block.getDefaultState()) > power) {
                                power = itemStack.getMiningSpeedMultiplier(block.getDefaultState());
                                itemCount = ix;
                            }
                        }

                        if (itemCount != -1) {
                            this.statechanges = 2;
                            this.bestdigitem = itemCount;
                            mc.interactionManager
                                .clickSlot(
                                    mc.player.currentScreenHandler.syncId,
                                    this.bestdigitem,
                                    mc.player.getInventory().getSelectedSlot(),
                                    SlotActionType.SWAP,
                                    mc.player
                                );
                            mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                        } else if (itemCount1 != -1) {
                            this.statechanges = 1;
                            this.bestdigitem = itemCount1;
                            PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
                        }
                    } else {
                        for (int ixx = 0; ixx < 9; ixx++) {
                            ItemStack itemStack = mc.player.getInventory().getStack(ixx);
                            if (itemStack.getMiningSpeedMultiplier(block.getDefaultState()) > power) {
                                power = itemStack.getMiningSpeedMultiplier(block.getDefaultState());
                                itemCount = ixx;
                            }
                        }

                        if (itemCount != -1 && itemCount != mc.player.getInventory().getSelectedSlot()) {
                            this.statechanges = 1;
                            this.bestdigitem = itemCount;
                            PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
                        }
                    }
                }
            }
        }
    }

    @EventTarget
    public void onpost(EventSendPacketPost e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (e.getPacket() instanceof PlayerActionC2SPacket) {
            PlayerActionC2SPacket c07 = (PlayerActionC2SPacket)packetp;
            if (this.DMode.getCurrentMode().equals("SilentV1")) {
                if (c07.getAction() == Action.STOP_DESTROY_BLOCK) {
                    if (this.statechange == 1) {
                        PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
                        this.statechange = 0;
                    } else if (this.statechange == 2) {
                        mc.interactionManager
                            .clickSlot(
                                mc.player.currentScreenHandler.syncId,
                                this.bestdigitem,
                                mc.player.getInventory().getSelectedSlot(),
                                SlotActionType.SWAP,
                                mc.player
                            );
                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                        this.statechange = 0;
                    }
                } else if (c07.getAction() == Action.START_DESTROY_BLOCK && this.StartBypass.isEnabled()) {
                    if (this.statechanges == 1) {
                        PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.bestdigitem));
                        this.statechanges = 0;
                    } else if (this.statechanges == 2) {
                        mc.interactionManager
                            .clickSlot(
                                mc.player.currentScreenHandler.syncId,
                                this.bestdigitem,
                                mc.player.getInventory().getSelectedSlot(),
                                SlotActionType.SWAP,
                                mc.player
                            );
                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                        this.statechanges = 0;
                    }
                }
            }
        }
    }
}
