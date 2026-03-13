package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.game.EventMessage;
import base.client.feature.impl.exploit.NoRotate;
import base.client.feature.impl.info.FlagDetector;
import base.client.helpers.Helper;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public class ClientPacketListenerMixin {
    boolean skip = false;

    public ClientPacketListenerMixin() {
    }

    @Inject(
            method = {"sendChatMessage"}, // Было sendChat
            at = {@At("HEAD")},
            cancellable = true
    )
    private void injectmes(String content, CallbackInfo ci) {
        if (!PacketHelper.Values.chatnoevent && !ChatHelper.noevent) {
            EventMessage event = new EventMessage(content);
            EventManager.call(event);
            if (event.isCancelled()) {
                ci.cancel();
            } else {
                if (content != event.getMessage()) {
                    PacketHelper.Values.chatnoevent = true;
                    MinecraftClient.getInstance().getNetworkHandler().sendChatMessage(event.getMessage());
                    PacketHelper.Values.chatnoevent = false;
                    ci.cancel();
                }
            }
        }
    }

    @Inject(
            method = {"onPlayerPositionLook"}, // Было handleMovePlayer
            at = {@At("HEAD")},
            cancellable = true
    )
    private void injectonppl(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        if (!this.skip) {
            FlagHelper.Flags fh = Client.instance.flagsch;
            if (fh.getFlags().size() > 0) {
                FlagHelper.SkippedFlag sf = fh.getFlags().pollLast();
                if ((
                        !sf.isBreakifbadpos()
                                || sf.getPosX() == packet.change().position().x
                                && sf.getPosY() == packet.change().position().y
                                && sf.getPosZ() == packet.change().position().z
                )
                        && (!sf.isBreakifbadteleport() || sf.getTpid() == packet.teleportId())) {
                    ci.cancel();
                    return;
                }

                fh.getFlags().clear();
            }
        }
    }

    @Inject(
            method = {"onPlayerPositionLook"}, // Было handleMovePlayer
            at = {@At("TAIL")},
            cancellable = true
    )
    private void injectonpplpost(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        if (NoRotate.TpOnS08) {
            if (!NoRotate.S08ChangeRot) {
                Helper.mc.player.setYaw(NoRotate.lastyaw);
                Helper.mc.player.setPitch(NoRotate.lastpitch);
                Helper.mc.player.lastYaw = NoRotate.lastpyaw;
                Helper.mc.player.lastPitch = NoRotate.lastppitch;
            }
        } else if (!NoRotate.S08ChangeRot) {
            Helper.mc.player.setYaw(NoRotate.lastyaw);
            Helper.mc.player.setPitch(NoRotate.lastpitch);
            Helper.mc.player.lastYaw = NoRotate.lastpyaw;
            Helper.mc.player.lastPitch = NoRotate.lastppitch;
        }

        if (Client.instance.featureManager.getModuleByClass(FlagDetector.class).getState() && FlagDetector.HideSkippedFlags.isEnabled()) {
            ChatHelper.addChatMessage(FlagDetector.generatemessage(packet));
        }
    }
}