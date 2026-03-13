package base.client.feature.impl.visual;

import Effekseer.swig.EffekseerEffectCore;
import Effekseer.swig.EffekseerManagerCore;
import base.client.Client;
import base.client.effekseer.api.EffekseerManager;
import base.client.effekseer.installer.Loader;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import net.minecraft.util.math.Vec3d;

public class KillEffect extends Module {
    private EffekseerManager manager;
    EffekseerEffectCore effekseerEffectCore = null;
    private int effectHandle = -1;

    public KillEffect() {
        super("KillEffect", "\u0423\u0431\u0438\u0432\u0430\u0442\u044c", Type.Hud);
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        this.manager = new EffekseerManager(Client.loadNatives.getEffekseerManagerCore());
        if (this.effectHandle == -1) {
            EffekseerEffectCore effect = Loader.loadEffect("magic.efkefc", 1.0F, mc.getResourceManager());
            if (effect != null) {
                this.effectHandle = this.manager.getImpl().Play(effect);
            }
        }

        if (this.effectHandle != -1) {
            Vec3d pos = mc.player.getPos();
            this.manager.getImpl().SetEffectPosition(this.effectHandle, (float)pos.x, (float)pos.y + 1.0F, (float)pos.z);
        }
    }

    @Override
    public void onDisable() {
        if (this.effectHandle != -1) {
            this.manager.getImpl().Stop(this.effectHandle);
            this.effectHandle = -1;
        }
    }

    @Override
    public void onEnable() {
        this.effekseerEffectCore = Loader.loadEffect("magic.efkefc", 100.0F, mc.getResourceManager());
        EffekseerManagerCore effekseerManagerCore = Client.loadNatives.getEffekseerManagerCore();
        this.effectHandle = effekseerManagerCore.Play(this.effekseerEffectCore);
        effekseerManagerCore.SetEffectPosition(
            this.effectHandle, (float)mc.player.getX(), (float)mc.player.getY(), (float)mc.player.getZ()
        );
        super.onEnable();
    }
}
