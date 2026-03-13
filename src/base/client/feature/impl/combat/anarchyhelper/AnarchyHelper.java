package base.client.feature.impl.combat.anarchyhelper;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventKeyPress;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.anarchyhelper.impl.DezorentComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.EnderPearlComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.FastEXPComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.GodAuraComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.PlastComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.TotemSwapComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.TrapkaComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.YavnayaPilComponent;
import base.client.feature.impl.combat.anarchyhelper.impl.ZamorozkaComponent;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.KeyBindSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.PacketHelper;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;

public class AnarchyHelper extends Module {
    int useSlot = -1488;
    int tickDelay = 0;
    KeyBindSetting[] settings;
    AnarchyHelperComponent pearl;
    AnarchyHelperComponent trapka;
    AnarchyHelperComponent aura;
    AnarchyHelperComponent dezorent;
    AnarchyHelperComponent zamorozka;
    AnarchyHelperComponent plast;
    AnarchyHelperComponent yavnayaPil;
    AnarchyHelperComponent swap;
    AnarchyHelperComponent exp;
    public BooleanSetting render = new BooleanSetting("RenderItems", true, () -> true);
    public KeyBindSetting pearlSetting = new KeyBindSetting("\u041f\u0435\u0440\u043b", 0, () -> true);
    public KeyBindSetting trapkaSetting = new KeyBindSetting("\u0422\u0440\u0430\u043f\u043a\u0430", 0, () -> true);
    public KeyBindSetting auraSetting = new KeyBindSetting("\u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430", 0, () -> true);
    public KeyBindSetting dezorentSetting = new KeyBindSetting("\u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f", 0, () -> true);
    public KeyBindSetting zamorozkaSetting = new KeyBindSetting(
        "\u0421\u043d\u0435\u0436\u043e\u043a \u0437\u0430\u043c\u043e\u0440\u043e\u0437\u043a\u0430", 0, () -> true
    );
    public KeyBindSetting plastSetting = new KeyBindSetting("\u041f\u043b\u0430\u0441\u0442", 0, () -> true);
    public KeyBindSetting yavnayaPilSetting = new KeyBindSetting("\u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c", 0, () -> true);
    public KeyBindSetting swapKrushSetting = new KeyBindSetting(
        "\u0421\u043c\u0435\u043d\u0438\u0442\u044c \u0442\u0430\u043b\u0438\u0441\u043c\u0430\u043d \u043a\u0440\u0443\u0448\u0438\u0442\u0435\u043b\u044f \u0438 \u043a\u0430\u0440\u0430\u0442\u0435\u043b\u044f",
        0,
        () -> true
    );
    public KeyBindSetting fastExp = new KeyBindSetting("Fast Exp", 0, () -> true);

    public AnarchyHelper() {
        super(
            "AnarchyHelper",
            "\u041f\u043e\u043c\u043e\u0433\u0430\u0435\u0442 \u0438\u0441\u043f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u0442\u044c \u0432\u0435\u0449\u0438 \u0441 ft-\u043f\u043e\u0434\u043e\u0431\u043d\u044b\u0445 \u0430\u043d\u0430\u0440\u0445\u0438\u0439 \u043f\u043e \u0431\u0438\u043d\u0434\u0430\u043c",
            Type.Combat
        );
        this.addSettings(
            new Setting[]{
                this.pearlSetting,
                this.auraSetting,
                this.trapkaSetting,
                this.dezorentSetting,
                this.zamorozkaSetting,
                this.plastSetting,
                this.yavnayaPilSetting,
                this.swapKrushSetting,
                this.fastExp
            }
        );
        this.settings = new KeyBindSetting[]{
            this.pearlSetting,
            this.auraSetting,
            this.trapkaSetting,
            this.dezorentSetting,
            this.zamorozkaSetting,
            this.plastSetting,
            this.yavnayaPilSetting,
            this.swapKrushSetting,
            this.fastExp
        };
        this.pearl = new EnderPearlComponent();
        this.trapka = new TrapkaComponent();
        this.aura = new GodAuraComponent();
        this.dezorent = new DezorentComponent();
        this.zamorozka = new ZamorozkaComponent();
        this.plast = new PlastComponent();
        this.yavnayaPil = new YavnayaPilComponent();
        this.swap = new TotemSwapComponent();
        this.exp = new FastEXPComponent();
    }

    @EventTarget
    public void onKey(EventKeyPress e) {
        PacketHelper.Values pc = Client.instance.packet;

        for (KeyBindSetting setting : this.settings) {
            if (setting.getKeyCode() == e.getKey()) {
                String var7 = setting.getName();

                this.useSlot = switch (var7) {
                    case "\u041f\u0435\u0440\u043b" -> this.pearl.executeItem();
                    case "\u0422\u0440\u0430\u043f\u043a\u0430" -> this.trapka.executeItem();
                    case "\u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430" -> this.aura.executeItem();
                    case "\u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f" -> this.dezorent.executeItem();
                    case "\u0421\u043d\u0435\u0436\u043e\u043a \u0437\u0430\u043c\u043e\u0440\u043e\u0437\u043a\u0430" -> this.zamorozka.executeItem();
                    case "\u041f\u043b\u0430\u0441\u0442" -> this.plast.executeItem();
                    case "\u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c" -> this.yavnayaPil.executeItem();
                    case "\u0421\u043c\u0435\u043d\u0438\u0442\u044c \u0442\u0430\u043b\u0438\u0441\u043c\u0430\u043d \u043a\u0440\u0443\u0448\u0438\u0442\u0435\u043b\u044f \u0438 \u043a\u0430\u0440\u0430\u0442\u0435\u043b\u044f" -> this.swap
                    .executeItem();
                    case "Fast Exp" -> this.exp.executeItem();
                    default -> -1488;
                };
                if (this.useSlot != -1337) {
                    if (this.useSlot == -1488) {
                        ChatHelper.addChatMessage(
                            "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043d\u0430\u0439\u0442\u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442!"
                        );
                        this.tickDelay = 0;
                    } else {
                        this.tickDelay = 2;
                    }
                }
                break;
            }
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.tickDelay == 0 && this.useSlot != -1488) {
            mc.interactionManager
                .clickSlot(
                    mc.player.currentScreenHandler.syncId, this.useSlot, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player
                );
            mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            mc.getNetworkHandler()
                .sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, mc.world.getPendingUpdateManager().incrementSequence().getSequence(), pc.LastYaw, pc.LastPitch));
            this.useSlot = -1488;
        } else if (this.tickDelay > 0) {
            this.tickDelay--;
        }
    }
}
