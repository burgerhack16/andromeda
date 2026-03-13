package base.client.feature.impl.misc;

import base.client.event.EventTarget;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class BetterFightSound extends Module {
    SoundEvent[] sounds = new SoundEvent[]{
        SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE, SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK
    };

    public BetterFightSound() {
        super("BetterFightSound", "\u0417\u0432\u0443\u043a\u0438 \u0443\u0431\u0440\u0430\u0442\u044c \u0434\u0430", Type.Misc);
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
    public void onReceivePacket(EventReceivePacketPre e2) {
        if (e2.getPacket() instanceof PlaySoundS2CPacket p2) {
            for (SoundEvent sound : this.sounds) {
                if (p2.getSound().equals(sound)) {
                    e2.setCancelled(true);
                    break;
                }
            }
        }
    }
}
