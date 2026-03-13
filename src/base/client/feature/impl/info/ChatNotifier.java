package base.client.feature.impl.info;

import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.StringSetting;
import base.client.helpers.impl.misc.ChatHelper;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

public class ChatNotifier extends Module {
    public static BooleanSetting Sound;
    public static StringSetting CustomMessage;
    public static ModeSetting Mode;

    public ChatNotifier() {
        super(
            "ChatNotifier",
            "\u041e\u043f\u043e\u0432\u0435\u0449\u0430\u0435\u0442 \u043e \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0438 \u0432 \u0447\u0430\u0442\u0435",
            Type.Info
        );
        Mode = new ModeSetting("Mode", "Nickname", () -> true, "Nickname", "Custom");
        CustomMessage = new StringSetting("Custom", "text", () -> Mode.getCurrentMode().equals("Custom"));
        Sound = new BooleanSetting("Sound", true, () -> true);
        this.addSettings(new Setting[]{Mode, CustomMessage, Sound});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        if (event.getPacket() instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket s01 = (GameMessageS2CPacket)event.getPacket();
            String mess = "";
            String currentMode = Mode.getCurrentMode();
            switch (currentMode) {
                case "Nickname":
                    mess = mc.getGameProfile().getName();
                    break;
                case "Custom": // Исправляем "CustomMessage" на "Custom"
                    mess = CustomMessage.getCurrentText();
                    break; // Добавляем break, чтобы избежать проваливания кода
            }

            MutableText cm = Text.translatable(""); // Теперь переменная cm уникальна
            Style prevstyle = Style.EMPTY;
            int count = 0;

            for (Text d : s01.content().getSiblings()) {
                String newstr = ChatHelper.legacySanitize(d.getString());
                if (newstr.startsWith(mess + " ") || newstr.contains(" " + mess) || newstr.contains(" " + mess + " ") || newstr.equals(mess)) {
                    count++;
                }
            }

            for (Text dx : s01.content().getSiblings()) {
                String newstr = ChatHelper.legacySanitize(dx.getString());
                if (!newstr.startsWith(mess + " ") && !newstr.contains(" " + mess) && !newstr.contains(" " + mess + " ") && !newstr.equals(mess)) {
                    cm.append(Text.translatable(newstr).fillStyle(dx.getStyle()));
                } else if (count > 1) {
                    count = 0;
                    cm.append(Text.translatable(newstr).fillStyle(dx.getStyle()));
                } else {
                    MinecraftClient.getInstance()
                        .world
                        .playSound(
                            MinecraftClient.getInstance().player,
                            MinecraftClient.getInstance().player.getBlockPos(),
                            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                            SoundCategory.PLAYERS,
                            1.0F,
                            1.0F
                        );
                    prevstyle = dx.getStyle();
                    String[] words = newstr.split(" ");

                    for (String word : words) {
                        if (word.equals(mess)) {
                            Style newstyle = dx.getStyle().withFormatting(Formatting.YELLOW).withBold(true).withItalic(true);
                            cm.append(Text.translatable(word + " ").fillStyle(newstyle));
                        } else {
                            cm.append(Text.translatable(word + " ").fillStyle(prevstyle));
                        }
                    }
                }
            }

            cm.content = s01.content().getContent();
            s01 = new GameMessageS2CPacket(cm, s01.overlay());
            event.setPacket(s01);
        }
    }
}
