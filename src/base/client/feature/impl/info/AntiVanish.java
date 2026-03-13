package base.client.feature.impl.info;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.AntiBot;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.BotCheckPlayer;
import base.client.helpers.utils.TimerHelper;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.util.Formatting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;

public class AntiVanish extends Module {
    public static ModeSetting Mode = new ModeSetting("Mode", "CPIUP Data", () -> true, "CPIUP Data");
    public BooleanSetting NoInVis = new BooleanSetting("Try to UnVanish", true, () -> true);
    public static ArrayDeque<BotCheckPlayer> isSpecPlayer = new ArrayDeque<>();
    ArrayDeque<AntiVanish.lateMess> chatmess = new ArrayDeque<>();
    ArrayDeque<BotCheckPlayer> neeedcheck = new ArrayDeque<>();
    public static TimerHelper jointimer = new TimerHelper();

    public AntiVanish() {
        super("AntiVanish", "\u0418\u0449\u0435\u0442 \u043d\u0438\u0449\u0438\u0445", Type.Info);
        this.addSettings(new Setting[]{Mode});
    }

    @Override
    public void onEnable() {
        this.chatmess.clear();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof GameJoinS2CPacket) {
            isSpecPlayer.clear();
            this.chatmess.clear();
            this.neeedcheck.clear();
            jointimer.reset();
        }

        if (e.getPacket() instanceof PlayerListS2CPacket) {
            PlayerListS2CPacket p = (PlayerListS2CPacket)e.getPacket();
            if (!jointimer.hasTimeElapsed(300L, false)) {
                return;
            }

            String ss = Mode.getCurrentMode();
            switch (ss) {
                case "CPIUP Data":
                    for (Entry entry2 : p.getPlayerAdditionEntries()) {
                        for (Action action : p.getActions()) {
                            if (action.equals(Action.ADD_PLAYER)) {
                                PlayerEntity pl = mc.world.getPlayerByUuid(entry2.profileId());
                                if (pl == null) {
                                    long diffmillis = 2000L;
                                    this.neeedcheck.add(new BotCheckPlayer(entry2.profile(), System.currentTimeMillis() + diffmillis));
                                }
                            }
                        }
                    }
            }
        }

        if (Mode.getCurrentMode().equals("CPIUP Data") && e.getPacket() instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket s01 = (GameMessageS2CPacket)e.getPacket();
            String ss = ((Text)s01.content().getSiblings().get(0)).getString();
            long diffmillis = 500L;
            this.chatmess.add(new AntiVanish.lateMess(ss, System.currentTimeMillis() + diffmillis));
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        String var2 = Mode.getCurrentMode();
        switch (var2) {
            case "CPIUP Data":
                boolean findsss1 = false;

                while (isSpecPlayer.size() > 0 && !findsss1) {
                    if (isSpecPlayer.peekFirst().getRequiredMs() <= System.currentTimeMillis()) {
                        isSpecPlayer.pollFirst();
                    } else {
                        findsss1 = true;
                    }
                }

                boolean findssss1 = false;

                while (this.chatmess.size() > 0 && !findssss1) {
                    if (this.chatmess.peekFirst().getRequiredMs() <= System.currentTimeMillis()) {
                        this.chatmess.pollFirst();
                    } else {
                        findssss1 = true;
                    }
                }

                boolean findss1 = false;

                while (this.neeedcheck.size() > 0 && !findss1) {
                    if (this.neeedcheck.peekFirst().getRequiredMs() <= System.currentTimeMillis()) {
                        this.neeedcheck.pollFirst();
                    } else {
                        if (this.neeedcheck.peekFirst().getRequiredMs() - System.currentTimeMillis() > 1800L) {
                            return;
                        }

                        findss1 = true;
                    }
                }

                for (BotCheckPlayer bcp : this.neeedcheck) {
                    for (AntiVanish.lateMess lm : this.chatmess) {
                        if (lm.mess.contains(bcp.getProfile().getName().toString())) {
                            this.neeedcheck.remove(bcp);
                        }
                    }
                }

                if (this.neeedcheck.size() > 0) {
                    Iterator var6 = this.neeedcheck.iterator();

                    while (var6.hasNext()) {
                        boolean findsdds2 = false;
                        BotCheckPlayer var7 = (BotCheckPlayer)var6.next();
                        PlayerEntity pl = mc.world.getPlayerByUuid(var7.getProfile().getId());
                        if (pl != null) {
                            this.neeedcheck.remove(var7);
                        }

                        if (isSpecList(var7.getProfile().getId())) {
                            this.neeedcheck.remove(var7);
                        } else if (AntiBot.isBotList(var7.getProfile().getId())) {
                            this.neeedcheck.remove(var7);
                        } else {
                            Iterator targets1 = mc.player.networkHandler.getPlayerList().iterator();

                            while (true) {
                                if (targets1.hasNext()) {
                                    PlayerListEntry info = (PlayerListEntry)targets1.next();
                                    if (info == null
                                        || !info.getProfile().getId().equals(var7.getProfile().getId())
                                            && !info.getProfile().getName().toString().equals(var7.getProfile().getName().toString())) {
                                        continue;
                                    }

                                    this.neeedcheck.remove(var7);
                                    findsdds2 = true;
                                }

                                List<Entity> targets1x = StreamSupport.<Entity>stream(mc.world.getEntities().spliterator(), false)
                                    .filter(LivingEntity.class::isInstance)
                                    .collect(Collectors.toList());
                                List<Entity> var18 = targets1x.stream()
                                    .filter(
                                        entity -> entity != null
                                                && entity != mc.player
                                                && entity instanceof PlayerEntity
                                                && entity.isAlive()
                                                && entity.getUuid().equals(var7.getProfile().getId())
                                    )
                                    .collect(Collectors.toList());
                                if (var18.isEmpty() && !findsdds2) {
                                    ChatHelper.addChatMessage(
                                        "Vanished: "
                                            + var7.getProfile().getName()
                                            + " | "
                                            + (
                                                Client.instance.featureManager.getModuleByClass(StaffDetector.class).getState()
                                                    ? (
                                                        StaffDetector.isPlayerStaff(var7.getProfile().getName())
                                                            ? Formatting.RED + "Player is staff!"
                                                            : Formatting.GREEN + "Player isn't Admin"
                                                    )
                                                    : ""
                                            )
                                    );
                                    isSpecPlayer.add(new BotCheckPlayer(var7.getProfile(), System.currentTimeMillis() + 500L));
                                    this.neeedcheck.remove(var7);
                                }
                                break;
                            }
                        }
                    }
                }
        }
    }

    public static boolean isSpecList(UUID entity) {
        for (BotCheckPlayer bot : isSpecPlayer) {
            if (entity == bot.getProfile().getId()) {
                return true;
            }
        }

        return false;
    }

    public class lateMess {
        public String mess = "";
        public long RequiredMs = 0L;

        public long getRequiredMs() {
            return this.RequiredMs;
        }

        public void setRequiredMs(long requiredMs) {
            this.RequiredMs = requiredMs;
        }

        public lateMess(String mess1, long requiredMs2) {
            this.mess = mess1;
            this.RequiredMs = requiredMs2;
        }

        public String getMess() {
            return this.mess;
        }
    }
}
