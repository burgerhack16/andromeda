package base.mixin.client;

import base.client.Client;
import base.client.event.EventManager;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketModify;
import base.client.event.events.impl.packet.EventSendPacketPost;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientConnection.class, priority = 1000)
public abstract class ConnectionMixin {

    @Unique
    private static boolean skippost = false;

    @Unique
    private boolean skip = false;

    // ==================== ОТПРАВКА ПАКЕТОВ ====================

    @Inject(
            method = "send(Lnet/minecraft/network/packet/Packet;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void injectESPC(Packet<?> packet, CallbackInfo ci) {
        if (!this.skip && !Client.instance.packet.noevent) {
            EventSendPacketCancel eventCancel = new EventSendPacketCancel(packet, Client.instance.packet.permissionidstate);
            EventManager.call(eventCancel);
            if (eventCancel.isCancelled()) {
                ci.cancel();
                return;
            }

            EventSendPacketModify eventModify = new EventSendPacketModify(eventCancel.getPacket(), eventCancel.getPermissionidstate());
            EventManager.call(eventModify);

            EventSendPacketBlink eventBlink = new EventSendPacketBlink(eventModify.getPacket(), eventModify.getPermissionidstate());
            EventManager.call(eventBlink);

            if (eventBlink.isCancelled()) {
                ci.cancel();
                return;
            }

            if (packet != eventBlink.getPacket()) {
                this.skip = true;
                MinecraftClient.getInstance().getNetworkHandler().getConnection().send(eventBlink.getPacket());
                this.skip = false;
                ci.cancel();
            }
        }
    }

    @Inject(
            method = "send(Lnet/minecraft/network/packet/Packet;)V",
            at = @At("TAIL")
    )
    private void injectEventSendPacketPost(Packet<?> packet, CallbackInfo ci) {
        EventSendPacketPost eventPost = new EventSendPacketPost(packet);
        EventManager.call(eventPost);
    }

    // ==================== ПОЛУЧЕНИЕ ПАКЕТОВ ====================

    @Shadow
    public abstract boolean isOpen();

    /**
     * Хелпер для вызова apply с правильными generic'ами
     * Делает то же самое что и оригинальный handlePacket
     */
    @Unique
    @SuppressWarnings("unchecked")
    private static <T extends PacketListener> void applyPacket(Packet<T> packet, PacketListener listener) {
        packet.apply((T) listener);
    }

    @Redirect(
            method = "channelRead0",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/ClientConnection;handlePacket(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;)V"
            )
    )
    private static <T extends PacketListener> void redirectHandlePacket(Packet<T> packet, PacketListener listener) {
        // Обработка BundleS2CPacket (пакет-контейнер)
        if (packet instanceof BundleS2CPacket bundlePacket) {
            for (Packet<? super ClientPlayPacketListener> innerPacket : bundlePacket.getPackets()) {
                EventReceivePacketPre event = new EventReceivePacketPre(innerPacket);
                EventManager.call(event);

                if (!event.isCanceled()) {
                    skippost = false;
                    applyPacket(innerPacket, listener);
                } else {
                    skippost = true;
                }
            }
        } else {
            // Обычный пакет
            EventReceivePacketPre event = new EventReceivePacketPre(packet);
            EventManager.call(event);

            if (!event.isCanceled()) {
                skippost = false;
                applyPacket(packet, listener);
            } else {
                skippost = true;
            }
        }
    }

    @Inject(
            method = "channelRead0",
            at = @At("TAIL")
    )
    private void injectReceivePost(ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci) {
        if (!skippost && this.isOpen()) {
            if (packet instanceof BundleS2CPacket bundlePacket) {
                for (Packet<? super ClientPlayPacketListener> innerPacket : bundlePacket.getPackets()) {
                    EventReceivePacketPost eventPost = new EventReceivePacketPost(innerPacket);
                    EventManager.call(eventPost);
                }
            } else {
                EventReceivePacketPost eventPost = new EventReceivePacketPost(packet);
                EventManager.call(eventPost);
            }
        }
    }
}