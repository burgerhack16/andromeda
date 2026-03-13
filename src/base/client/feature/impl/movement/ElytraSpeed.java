package base.client.feature.impl.movement;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.KillAuraNew;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;

public class ElytraSpeed extends Module {
    private final KillAuraNew killAura;

    public ElytraSpeed(KillAuraNew killAura) {
        super(
            "ElytraSpeed",
            "\u0443\u0441\u043a\u043e\u0440\u044f\u0435\u0442 \u0432\u0430\u0441 \u043d\u0430 \u044d\u043b\u0438\u0442\u0440\u0430\u0445",
            Type.Movement
        );
        this.killAura = killAura;
    }

    @EventTarget
    public void omp(EventTick e) {
        double yawt = Math.toRadians((double)MoveUtil.getdir());
        if (this.killAura.getState() && KillAuraNew.lasttarget != null && !mc.player.isOnGround()) {
            yawt = Math.toRadians((double)RotationUtils.getRotationToEntity(this.killAura.getTarget()).getX());
        }

        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        MoveUtil.strafe(0.6);
        MoveUtil.setmotY(-0.05);
    }
}
