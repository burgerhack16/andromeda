package base.client.feature.impl.misc;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventRunGameLoop;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.feature.settings.impl.StringSetting;
import base.client.helpers.utils.NicknameGeneratorUtil;
import base.client.helpers.utils.TimerHelper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import org.apache.commons.lang3.RandomStringUtils;

public class Spammer extends Module {
    private NumberSetting delay;
    private NumberSetting rsymbols;
    private NumberSetting mcount;
    private ModeSetting SMode;
    private ModeSetting RMode;
    private ModeSetting RULCase;
    private StringSetting message;
    private NumberSetting PlayerLimit;
    TimerHelper timerr = new TimerHelper();

    public Spammer() {
        super(
            "Spammer",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0441\u043f\u0430\u043c\u0438\u0442 \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u044f\u043c\u0438 \u0432 \u0447\u0430\u0442",
            Type.Misc
        );
        this.SMode = new ModeSetting("Mode", "Default", () -> true, "Default", "Direct");
        this.message = new StringSetting("Message", "useless useless useless", () -> true);
        this.delay = new NumberSetting("Delay", 3000.0F, 50.0F, 10000.0F, 10.0F, () -> true);
        this.mcount = new NumberSetting("Message Count", 1.0F, 1.0F, 100.0F, 1.0F, () -> true);
        this.PlayerLimit = new NumberSetting("PlayerLimit", 5.0F, 0.0F, 200.0F, 1.0F, () -> this.SMode.getCurrentMode().equals("Direct"));
        this.RMode = new ModeSetting("Random Mode", "RandomAlphabet", () -> true, "None", "RandomAlphabet", "RandomNickName");
        this.rsymbols = new NumberSetting("Random Symbols", 3.0F, 1.0F, 100.0F, 1.0F, () -> this.RMode.getCurrentMode().equals("RandomAlphabet"));
        this.RULCase = new ModeSetting("Random Case", "Low", () -> !this.RMode.getCurrentMode().equals("None"), "Low", "Every", "Upper");
        this.addSettings(new Setting[]{this.SMode, this.PlayerLimit, this.message, this.delay, this.mcount, this.RMode, this.rsymbols, this.RULCase});
    }

    @Override
    public void onEnable() {
        String mode = this.SMode.getOptions();
        this.timerr.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventRunGameLoop event) throws IOException {
        String mode = this.SMode.getCurrentMode();
        this.setSuffix(mode + ", " + (int)this.delay.getValue());
        if (this.timerr.hasTimeElapsed((long)this.delay.getValue(), true)) {
            if (mode.equalsIgnoreCase("Default")) {
                for (int i = 0; (float)i < this.mcount.getValue(); i++) {
                    MinecraftClient.getInstance().player.networkHandler.sendChatMessage(this.getnextessage() + " " + this.getRandom());
                }
            } else if (mode.equalsIgnoreCase("Direct")) {
                String str = "";
                int sz = 0;

                for (PlayerListEntry info : mc.player.networkHandler.getPlayerList()) {
                    if (info != null && !info.getProfile().getId().equals(mc.player.getUuid())) {
                        if ((float)sz > this.PlayerLimit.getValue()) {
                            return;
                        }

                        for (int i = 0; (float)i < this.mcount.getValue(); i++) {
                            MinecraftClient.getInstance()
                                .player
                                .networkHandler
                                .sendChatMessage("/message " + info.getProfile().getName() + " " + this.getnextessage() + " " + this.getRandom());
                        }

                        sz++;
                    }
                }
            }
        }
    }

    private String getRandom() {
        String ss = "";
        String var2 = this.RMode.getCurrentMode();
        switch (var2) {
            case "RandomAlphabet":
                ss = ss + RandomStringUtils.randomAlphabetic((int)this.rsymbols.getValue());
                break;
            case "RandomNickName":
                ss = ss + NicknameGeneratorUtil.generatenickname();
        }

        if (this.RULCase.getCurrentMode().equals("Low")) {
            ss = ss.toLowerCase();
        } else if (this.RULCase.getCurrentMode().equals("Upper")) {
            ss = ss.toUpperCase();
        }

        return ss;
    }

    private String getnextessage() {
        return this.message.getCurrentText();
    }

    private List<PlayerEntity> getPlayerByTab() {
        ArrayList<PlayerEntity> list = new ArrayList<>();

        for (PlayerListEntry info : mc.player.networkHandler.getPlayerList()) {
            if (info != null) {
                list.add((PlayerEntity)mc.world.getEntity(info.getProfile().getId()));
            }
        }

        return list;
    }
}
