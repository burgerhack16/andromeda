package base.client.feature.impl.minigames;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.TimerHelper;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

public class BWAutoLeave extends Module {
    int state = 0;
    public TimerHelper timerr = new TimerHelper();
    public ModeSetting serverMode = new ModeSetting("Server Mode", "ForsCraft", () -> true, "ForsCraft");
    public ModeSetting MessageMode = new ModeSetting("Message Mode", "HUB", () -> true, "HUB", "Leave");
    public static NumberSetting relodams;
    public static NumberSetting Delay;

    public BWAutoLeave() {
        super(
            "BWAutoLeave",
            "\u041f\u043e\u043c\u043e\u0433\u0430\u0435\u0442 \u0432\u044b\u0439\u0442\u0438 \u0438\u0437 \u0432 \u043b\u043e\u0431\u0431\u0438 \u043f\u043e \u043e\u043a\u0430\u043d\u0447\u0430\u043d\u0438\u044e \u0438\u0433\u0440\u044b",
            Type.Minigames
        );
        relodams = new NumberSetting("Reload ms", 1000.0F, 0.0F, 5000.0F, 100.0F, () -> true);
        Delay = new NumberSetting("Delay", 2.0F, 0.0F, 15.0F, 1.0F, () -> true);
        this.addSettings(new Setting[]{this.serverMode, Delay, this.MessageMode, relodams});
    }

    @Override
    public void onEnable() {
        this.state = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        if ((float)this.state >= 4.0F + Delay.getValue()) {
            this.state = -1;
            mc.player.closeHandledScreen();
        }

        if ((float)this.state >= 3.0F + Delay.getValue()) {
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 2, 0, SlotActionType.PICKUP, mc.player);
        }

        if (this.state >= 2) {
            this.state++;
        }
    }

    @EventTarget
    public void onSendPacket(EventReceivePacketPre event) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = event.getPacket();
        if (packetp instanceof GameMessageS2CPacket && this.serverMode.getCurrentMode().equals("ForsCraft")) {
            GameMessageS2CPacket sPacketChat = (GameMessageS2CPacket)event.getPacket();
            String rawMessage = sPacketChat.content().getString();
            if (rawMessage.contains(
                    "\u0418\u043d\u0434\u0438\u0432\u0438\u0434\u0443\u0430\u043b\u044c\u043d\u0430\u044f \u0441\u0442\u0430\u0442\u0438\u0441\u0442\u0438\u043a\u0430 \u0437\u0430 \u0438\u0433\u0440\u0443"
                )
                || rawMessage.contains("Game statistics")) {
                MinecraftClient.getInstance().player.networkHandler.sendChatMessage("/leave");
                this.state = 1;
            }
        }

        if (event.getPacket() instanceof InventoryS2CPacket) {
            InventoryS2CPacket cont = (InventoryS2CPacket)event.getPacket();
            if (this.state > 0) {
                String mes = ((ItemStack)cont.contents().get(2)).toHoverableText().getString();
                if (cont.contents().size() < 46
                    && (mes.contains("\u041f\u043e\u0434\u0442\u0432\u0435\u0440\u0434\u0438\u0442\u044c") || mes.contains("Confirm"))) {
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 2, 0, SlotActionType.PICKUP, mc.player);
                    this.state = 2;
                    event.setCanceled(true);
                }
            }
        }
    }
}
