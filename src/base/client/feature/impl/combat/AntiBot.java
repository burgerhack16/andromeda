package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.BotCheckPlayer;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.GameMode;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;

public class AntiBot extends Module {
    public ModeSetting Mode = new ModeSetting("Mode", "MatrixZero", () -> true, "MatrixZero", "MatrixUUID");
    public BooleanSetting MCK = new BooleanSetting(
        "Matrix Check Combat", false, () -> this.Mode.getCurrentMode().equals("MatrixZero") || this.Mode.getCurrentMode().equals("MatrixUUID")
    );
    public ModeSetting NMode = new ModeSetting("Notify Mode", "Notification", () -> true, "Notification", "Chat", "None");
    public BooleanSetting DeleteBot = new BooleanSetting("Delete Bot", false, () -> true);
    public static List<Entity> isBotPlayer = new ArrayList<>();
    ArrayDeque<BotCheckPlayer> neeedcheck = new ArrayDeque<>();
    public static TimerHelper jointimer = new TimerHelper();

    public AntiBot() {
        super(
            "AntiBot",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0443\u0434\u0430\u043b\u044f\u0435\u0442(\u0438\u0441\u043a\u043b\u044e\u0447\u0430\u0435\u0442 \u0431\u043e\u0442\u0430)",
            Type.Combat
        );
        this.addSettings(new Setting[]{this.Mode, this.MCK, this.DeleteBot, this.NMode});
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        isBotPlayer.clear();
        this.neeedcheck.clear();
        jointimer.reset();
        super.onEnable();
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof GameJoinS2CPacket) {
            isBotPlayer.clear();
            this.neeedcheck.clear();
            jointimer.reset();
        }

        if (e.getPacket() instanceof PlayerListHeaderS2CPacket) {
        }

        if (e.getPacket() instanceof PlayerListS2CPacket) {
            PlayerListS2CPacket p = (PlayerListS2CPacket)e.getPacket();
            String var4 = this.Mode.getCurrentMode();
            switch (var4) {
                case "MatrixZero":
                    if (!jointimer.hasTimeElapsed(1000L, false) || pc.lastC02timer.hasTimeElapsed(1500L, false) && this.MCK.isEnabled()) {
                        return;
                    }

                    for (Entry entry : p.getPlayerAdditionEntries()) {
                        for (Action action : p.getActions()) {
                            if (action.equals(Action.ADD_PLAYER)) {
                                PlayerEntity pl = mc.world.getPlayerByUuid(entry.profileId());
                                if (entry.gameMode().equals(GameMode.SURVIVAL)
                                    && entry.displayName() != null
                                    && entry.displayName().getSiblings().size() == 0) {
                                    long diffmillis = 2000L;
                                    this.neeedcheck.add(new BotCheckPlayer(entry.profile(), System.currentTimeMillis() + diffmillis));
                                }
                            }
                        }
                    }
                    break;
                case "MatrixUUID":
                    if (!jointimer.hasTimeElapsed(1000L, false) || pc.lastC02timer.hasTimeElapsed(1500L, false) && this.MCK.isEnabled()) {
                        return;
                    }

                    for (Entry entry2 : p.getPlayerAdditionEntries()) {
                        for (Action actionx : p.getActions()) {
                            if (actionx.equals(Action.ADD_PLAYER)) {
                                PlayerEntity pl = mc.world.getPlayerByUuid(entry2.profileId());
                                if (entry2.gameMode().equals(GameMode.SURVIVAL)
                                    && (
                                        entry2.profile().getId().toString().contains("FakePlayer")
                                            || entry2.profile().getId().toString().contains("OfflinePlayer")
                                    )) {
                                    long diffmillis = 2000L;
                                    this.neeedcheck.add(new BotCheckPlayer(entry2.profile(), System.currentTimeMillis() + diffmillis));
                                }
                            }
                        }
                    }
            }
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        String var2 = this.Mode.getCurrentMode();
        switch (var2) {
            case "MatrixZero":
            case "MatrixUUID":
                boolean findss1 = false;

                while (this.neeedcheck.size() > 0 && !findss1) {
                    if (this.neeedcheck.peekFirst().getRequiredMs() <= System.currentTimeMillis()) {
                        this.neeedcheck.pollFirst();
                    } else {
                        findss1 = true;
                    }
                }

                List<Entity> targets1 = StreamSupport.<Entity>stream(mc.world.getEntities().spliterator(), false)
                    .filter(LivingEntity.class::isInstance)
                    .collect(Collectors.toList());
                targets1 = targets1.stream()
                    .filter(
                        entity -> entity != null
                                && entity != mc.player
                                && entity instanceof PlayerEntity
                                && entity.isAlive()
                                && entity.age > 0
                                && entity.age < 120
                    )
                    .collect(Collectors.toList());
                if (!targets1.isEmpty() && this.neeedcheck.size() > 0) {
                    targets1.sort(Comparator.comparingDouble(entity -> (double)entity.distanceTo(mc.player)));

                    for (int i = 0; i < targets1.size(); i++) {
                        PlayerEntity target = (PlayerEntity)targets1.get(i);
                        boolean findsdds = false;
                        boolean findsdds2 = false;

                        for (int qi = 0; qi < isBotPlayer.size(); qi++) {
                            if (isBotPlayer.get(qi) != null && isBotPlayer.get(qi).getId() == target.getId()) {
                                findsdds = true;
                                break;
                            }
                        }

                        for (BotCheckPlayer var7 : this.neeedcheck) {
                            if (target.getUuid().equals(var7.getProfile().getId())) {
                                findsdds2 = true;
                                break;
                            }
                        }

                        if (findsdds || !findsdds2) {
                            break;
                        }

                        int armors = EntityUtil.getArmorCount(target);
                        if (armors == 4) {
                            this.proccesbot(target);
                        }
                    }
                }
        }
    }

    public static boolean isBotList(UUID entity) {
        for (Entity bot : isBotPlayer) {
            if (entity.equals(bot.getUuid())) {
                return true;
            }
        }

        return false;
    }

    private void proccesbot(Entity target) {
        this.neeedcheck.clear();
        isBotPlayer.clear();
        if (this.DeleteBot.isEnabled()) {
            mc.world.removeEntity(target.getId(), RemovalReason.KILLED);
        } else {
            isBotPlayer.add(target);
        }

        String var2 = this.NMode.getCurrentMode();
        switch (var2) {
            case "Chat":
                ChatHelper.addChatMessage("Bot " + target.getDisplayName().getString() + (this.DeleteBot.isEnabled() ? " deleted" : " neutralized"));
                break;
            case "Notification":
                NotificationManager.publicity(
                    "Bot " + target.getDisplayName().getString(), this.DeleteBot.isEnabled() ? "Deleted" : "Neutralized", 5, NotificationType.WARNING
                );
        }
    }
}
