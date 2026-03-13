package base.client.feature.impl.combat;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventLook;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMove;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.player.Breaker;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.rotation.Rotation;
import base.client.helpers.utils.RotationUtils;
import net.minecraft.util.math.MathHelper;

public class BackRotate extends Module {
    float lastYaw1;
    float lastPitch1;
    private final KillAuraNew killAura;
    boolean wasRotate;
    public NumberSetting speed = new NumberSetting("Speed", 10.0F, 1.0F, 180.0F, 1.0F, () -> true);

    public BackRotate(KillAuraNew killAura) {
        super(
            "BackRotate",
            "\u041f\u043e\u0441\u043b\u0435 \u0440\u0430\u0431\u043e\u0442\u044b \u043a\u0438\u043b\u043b\u0430\u0443\u0440\u044b \u043f\u043e\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u0435\u0442\u0441\u044f \u043f\u043b\u0430\u0432\u043d\u043e \u043e\u0431\u0440\u0430\u0442\u043d\u043e",
            Type.Combat
        );
        this.addSettings(new Setting[]{this.speed});
        this.killAura = killAura;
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
    public void onTick(EventTick e) {
        if (this.killAura.getState() && KillAuraNew.lasttarget != null) {
            this.wasRotate = true;
            this.lastYaw1 = RotationUtils.lastyaw;
            this.lastPitch1 = Breaker.lastpitch;
        } else if (this.wasRotate) {
            Rotation target = new Rotation(mc.player.getYaw(), mc.player.getPitch());
            float yawDelta = MathHelper.wrapDegrees(target.getX() - this.lastYaw1);
            float pitchDelta = MathHelper.wrapDegrees(target.getY() - this.lastPitch1);
            float rotdiff = (float)Math.hypot((double)yawDelta, (double)pitchDelta);
            if (rotdiff < 0.5F) {
                this.wasRotate = false;
                return;
            }

            yawDelta = Math.clamp(yawDelta, -this.speed.getValue(), this.speed.getValue());
            pitchDelta = Math.clamp(pitchDelta, -this.speed.getValue(), this.speed.getValue());
            float gcd = RotationUtils.getMouseGCD();
            yawDelta = (float)Math.round(yawDelta / gcd) * gcd;
            pitchDelta = (float)Math.round(pitchDelta / gcd) * gcd;
            this.lastYaw1 += yawDelta;
            this.lastPitch1 = MathHelper.clamp(this.lastPitch1 + pitchDelta, -90.0F, 90.0F);
            RotationUtils.lastyaw = this.lastYaw1;
            Breaker.lastpitch = this.lastPitch1;
        } else {
            this.lastYaw1 = mc.player.getYaw();
            this.lastPitch1 = mc.player.getPitch();
            RotationUtils.lastyaw = this.lastYaw1;
            Breaker.lastpitch = this.lastPitch1;
        }
    }

    @EventTarget
    public void onMotion(EventPreMotion e) {
        if ((!this.killAura.getState() || KillAuraNew.lasttarget == null) && this.wasRotate) {
            e.setYaw(this.lastYaw1);
            e.setPitch(this.lastPitch1);
        }
    }

    @EventTarget
    public void onLook(EventLook e) {
        if ((!this.killAura.getState() || KillAuraNew.lasttarget == null) && this.wasRotate) {
            e.setYaw(this.lastYaw1);
            e.setPitch(this.lastPitch1);
        }
    }

    @EventTarget
    public void onMoveFix(EventOnMove e) {
        if ((!this.killAura.getState() || KillAuraNew.lasttarget == null) && this.wasRotate) {
            e.setYaw(this.lastYaw1);
        }
    }

    @EventTarget
    public void onJump(EventOnJump e) {
        if ((!this.killAura.getState() || KillAuraNew.lasttarget == null) && this.wasRotate) {
            e.setYaw(this.lastYaw1);
        }
    }
}
