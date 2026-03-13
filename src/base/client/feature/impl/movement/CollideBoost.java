package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.AntiBot;
import base.client.feature.impl.combat.KillAuraNew;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class CollideBoost extends Module {
    public static ModeSetting Mode = new ModeSetting("Mode", "Funtime", () -> true, "Funtime", "Matrix", "Grim");
    public NumberSetting speed = new NumberSetting(
        "Speed",
        "\u0423\u0441\u043a\u043e\u0440\u0435\u043d\u0438\u0435 (0.17 \u043c\u043e\u0436\u0435\u0442\u044c \u0444\u043b\u0430\u0433\u0430\u0442\u044c\u0441\u044f)",
        0.16F,
        0.01F,
        0.15F,
        0.01F,
        () -> true
    );

    public CollideBoost(KillAuraNew killAura) {
        super(
            "CollideBoost",
            "\u0423\u0441\u043a\u043e\u0440\u0435\u043d\u0438\u0435 \u043f\u0440\u0438 \u043a\u043e\u043b\u043b\u0430\u0439\u0434\u0435",
            Type.Movement
        );
        this.addSettings(new Setting[]{Mode, this.speed});
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @EventTarget
    public void eom(EventOnMovePost e) {
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            xt = 0.0;
            zt = 0.0;
        }

        List<Entity> targets = this.getTargets();
        String var10 = Mode.getCurrentMode();
        switch (var10) {
            case "Funtime":
                for (Entity targetxx : targets) {
                    if (mc.player.getBoundingBox().intersects(targetxx.getBoundingBox())) {
                        mc.player.addVelocityInternal(new Vec3d(xt * (double)this.speed.getValue(), 0.0, zt * (double)this.speed.getValue()));
                        break;
                    }
                }
                break;
            case "Matrix":
                for (Entity targetx : targets) {
                    double resize = 1.0;
                    double csz = (resize - 1.0) / 2.0;
                    Box pb = new Box(
                        pc.LastPosX - (double)mc.player.getWidth() * csz,
                        pc.LastPosY,
                        pc.LastPosZ - (double)mc.player.getWidth() * csz,
                        pc.LastPosX + (double)mc.player.getWidth() * (1.0 + csz),
                        pc.LastPosY + (double)mc.player.getHeight(),
                        pc.LastPosZ + (double)mc.player.getWidth() * (1.0 + resize)
                    );
                    new Box(
                        targetx.lastRenderX,
                        targetx.lastRenderY,
                        targetx.lastRenderZ,
                        targetx.lastRenderX + (double)targetx.getWidth(),
                        targetx.lastRenderY + (double)targetx.getHeight(),
                        targetx.lastRenderZ + (double)targetx.getWidth()
                    );
                    new Box(
                        targetx.getX(),
                        targetx.getY(),
                        targetx.getZ(),
                        targetx.getX() + (double)targetx.getWidth(),
                        targetx.getY() + (double)targetx.getHeight(),
                        targetx.getZ() + (double)targetx.getWidth()
                    );
                    new Box(
                        targetx.getX() + targetx.getVelocity().x,
                        targetx.getY() + targetx.getVelocity().y,
                        targetx.getZ() + targetx.getVelocity().z,
                        targetx.getX() + targetx.getVelocity().x + (double)targetx.getWidth(),
                        targetx.getY() + (double)targetx.getHeight() + targetx.getVelocity().y,
                        targetx.getZ() + (double)targetx.getWidth() + targetx.getVelocity().z
                    );
                    Box c2 = targetx.getBoundingBox();
                    double mult = EntityUtil.getTotalXYZIntersectionLength(pb, c2) * 0.045;
                    if (mult > 0.0) {
                        mc.player.addVelocityInternal(new Vec3d(xt * mult, 0.0, zt * mult));
                        break;
                    }
                }
                break;
            case "Grim":
                double ents = 0.0;

                for (Entity target : targets) {
                    if (mc.player.getBoundingBox().intersects(target.getBoundingBox())) {
                        ents++;
                        break;
                    }
                }

                double bstn = 0.05;
                bstn *= ents;
                MoveUtil.addmotXZ(xt * bstn, zt * bstn);
        }
    }

    List<Entity> getTargets() {
        List<Entity> targets = StreamSupport.<Entity>stream(mc.world.getEntities().spliterator(), false)
            .filter(LivingEntity.class::isInstance)
            .collect(Collectors.toList());
        return targets.stream()
            .filter(
                entity -> entity != null
                        && entity.getId() != mc.player.getId()
                        && entity instanceof LivingEntity
                        && !(entity instanceof ArmorStandEntity)
                        && entity.isAlive()
                        && !AntiBot.isBotList(entity.getUuid())
            )
            .collect(Collectors.toList());
    }
}
