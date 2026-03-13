package base.client.feature.impl.client;

import base.client.Client;
import base.client.feature.impl.LockedModule;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.AntiBot;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.friend.Friend;
import base.client.helpers.utils.EntityUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;

public class CombatTargets extends LockedModule {
    public static BooleanSetting players = new BooleanSetting(
        "Players",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u0438\u0433\u0440\u043e\u043a\u043e\u0432",
        true,
        () -> true
    );
    public static BooleanSetting armorStands = new BooleanSetting(
        "Armor Stands",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u0430\u0440\u043c\u043e\u0440-\u0441\u0442\u0435\u043d\u0434\u044b",
        false,
        () -> true
    );
    public static BooleanSetting monsters = new BooleanSetting(
        "Monsters",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u043c\u043e\u043d\u0441\u0442\u0440\u043e\u0432",
        false,
        () -> true
    );
    public static BooleanSetting villagers = new BooleanSetting(
        "Villagers",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u0436\u0438\u0442\u0435\u043b\u0435\u0439",
        false,
        () -> true
    );
    public static BooleanSetting animals = new BooleanSetting(
        "Animals",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u0431\u0435\u0437\u043e\u0431\u0438\u0434\u043d\u044b\u0445 \u043c\u043e\u0431\u043e\u0432",
        false,
        () -> true
    );
    public static BooleanSetting team = new BooleanSetting(
        "Teams",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u0442\u0438\u043c\u0435\u0439\u0442\u043e\u0432 \u043d\u0430 \u043c\u0438\u043d\u0438-\u0438\u0433\u0440\u0430\u0445",
        false,
        () -> true
    );
    public static BooleanSetting invis = new BooleanSetting(
        "Invisible",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u043d\u0435\u0432\u0438\u0434\u0435\u043c\u044b\u0445 \u0441\u0443\u0449\u0435\u0441\u0442\u0432",
        true,
        () -> true
    );
    public static BooleanSetting nakedPlayer = new BooleanSetting(
        "Naked Players", "\u0411\u0438\u0442\u044c \u0433\u043e\u043b\u044b\u0445 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", true, () -> true
    );

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    public CombatTargets() {
        super(
            "Targets",
            "\u041e\u043f\u0440\u0435\u0434\u0435\u043b\u044f\u0435\u0442 \u043a\u0430\u043a\u0438\u0435 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0438 \u044f\u0432\u043b\u044f\u044e\u0442\u0441\u044f \u0446\u0435\u043b\u044f\u043c\u0438",
            Type.Client
        );
        this.addSettings(new Setting[]{players, armorStands, monsters, villagers, animals, team, invis, nakedPlayer});
    }

    public static boolean isTarget(Entity ent) {
        if (ent instanceof LivingEntity && ent.isAlive()) {
            LivingEntity entity = (LivingEntity)ent;
            if (AntiBot.isBotList(entity.getUuid())) {
                return false;
            } else {
                for (Friend friend : Client.instance.friendManager.getFriends()) {
                    if (entity.getName().equals(friend.getName())) {
                        return false;
                    }
                }

                if (!(entity instanceof PlayerEntity)
                    && !(entity instanceof AnimalEntity)
                    && !(entity instanceof MobEntity)
                    && !(entity instanceof VillagerEntity)
                    && !(entity instanceof ArmorStandEntity)) {
                    return false;
                } else {
                    if (entity instanceof PlayerEntity) {
                        if (!players.isEnabled()) {
                            return false;
                        }

                        if (!nakedPlayer.isEnabled() && EntityUtil.getArmorCount(entity) <= 0) {
                            return false;
                        }
                    }

                    if (entity instanceof AnimalEntity && !animals.isEnabled()) {
                        return false;
                    } else if (entity instanceof VillagerEntity && !villagers.isEnabled()) {
                        return false;
                    } else if (entity instanceof ArmorStandEntity && !armorStands.isEnabled()) {
                        return false;
                    } else if (entity instanceof HostileEntity && !monsters.isEnabled()) {
                        return false;
                    } else {
                        return ent.getScoreboardTeam() == mc.player.getScoreboardTeam() && !team.isEnabled() ? false : !entity.isInvisible() || invis.isEnabled();
                    }
                }
            }
        } else {
            return false;
        }
    }
}
