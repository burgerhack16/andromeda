package base.client.feature.impl.misc;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventRunGameLoop;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPostMotion;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.packet.EventSendPacketModify;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.event.events.impl.render.EventRenderGui;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.KeyBindSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.LatePacket;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import java.util.ArrayDeque;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public class TestModule extends Module {
    int index1;
    int index2;
    int index3;
    int index4;
    int index5;
    int index6;
    int index7;
    int index8;
    double indexd1;
    double indexd2;
    double indexd3;
    double indexd4;
    double indexd5;
    double indexd6;
    double indexd7;
    double indexd8;
    long lastpong = 0L;
    ArrayDeque<LatePacket> C00s = new ArrayDeque<>();
    ArrayDeque<Packet> C0Fs = new ArrayDeque<>();
    TimerHelper timerr = new TimerHelper();
    float prevYaw;
    float prevPitch;
    float newYaw;
    float newPitch;
    KeyBindSetting testkey = new KeyBindSetting("testkey", 0, () -> true);

    public TestModule() {
        super("Test", "\u0427\u0442\u043e\u0431\u044b \u0442\u0435\u0441\u0442\u0438\u0442\u044c \u0447\u0442\u043e-\u0442\u043e", Type.Misc);
        this.addSettings(new Setting[]{this.testkey});
    }

    @Override
    public void onEnable() {
        PacketHelper.Values pc = Client.instance.packet;
        this.index1 = 0;
        this.index2 = 0;
        this.index3 = 0;
        this.index4 = 0;
        this.index5 = 0;
        this.index6 = 0;
        this.index7 = 0;
        this.index8 = 0;
        this.indexd1 = 0.0;
        this.indexd2 = 0.0;
        this.indexd3 = 0.0;
        this.indexd4 = 0.0;
        this.indexd5 = 0.0;
        this.indexd6 = 0.0;
        this.indexd7 = 0.0;
        this.indexd8 = 0.0;
        this.prevYaw = pc.LastYaw;
        this.prevPitch = pc.LastPitch;
        this.newYaw = pc.LastYaw;
        this.newPitch = pc.LastPitch;
        this.lastpong = 0L;
        this.C0Fs.clear();
        this.C00s.clear();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        Client.instance.flagsch.getFlags().clear();
        this.timerr.reset();
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void eom(EventOnMovePost e) {
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            yawt = Math.toRadians((double)mc.player.getYaw());
            xt = -Math.sin(yawt);
            zt = Math.cos(yawt);
        }

        double nx = pc.LastPosX + 1000.0 + Math.random() * 10000.0;
        double nz = pc.LastPosZ + 1000.0 + Math.random() * 10000.0;
        PlayerInput ff = mc.player.input.playerInput;
        if (this.index1 % 2 == 0) {
            PacketHelper.Values.sendPacket(
                new Full(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    pc.LastYaw,
                    pc.LastPitch,
                    pc.LastGround,
                    mc.player.horizontalCollision
                ),
                10,
                true
            );
            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
            PacketHelper.Values.sendPacket(
                new Full(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    pc.LastYaw,
                    pc.LastPitch,
                    pc.LastGround,
                    mc.player.horizontalCollision
                ),
                10,
                true
            );
            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
            EntityUtil.dtp(0.0, 0.01, 0.0);
            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
            PacketHelper.Values.sendPacket(
                new Full(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    pc.LastYaw,
                    pc.LastPitch,
                    pc.LastGround,
                    mc.player.horizontalCollision
                ),
                10,
                true
            );
            PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10);
        }

        this.index1++;
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof PlayerPositionLookS2CPacket) {
            PlayerPositionLookS2CPacket var3 = (PlayerPositionLookS2CPacket)e.getPacket();
        }

        if (e.getPacket() instanceof GameJoinS2CPacket) {
            this.C0Fs.clear();
            this.C00s.clear();
        }
    }

    @EventTarget
    public void onReceivePacketPre(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (packetp instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)e.getPacket()).getEntityId() == mc.player.getId()) {
            EntityVelocityUpdateS2CPacket var4 = (EntityVelocityUpdateS2CPacket)e.getPacket();
        }

        if (packetp instanceof PlayerPositionLookS2CPacket) {
            PlayerPositionLookS2CPacket var5 = (PlayerPositionLookS2CPacket)e.getPacket();
        }
    }

    @EventTarget
    public void onTad(EventRunGameLoop e) {
        PacketHelper.Values pc = Client.instance.packet;
    }

    @EventTarget
    public void onTick(EventTick e) {
        if (this.index8 == 1) {
            mc.player.setOnGround(false);
            this.index8 = 0;
        } else if (this.index8 == 2) {
            mc.player.setOnGround(true);
            this.index8 = 0;
        }
    }

    @EventTarget
    public void onUpdatee(EventPostMotion e) {
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getdir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        if (MoveUtil.getdir() == -1.0F) {
            yawt = Math.toRadians((double)mc.player.getYaw());
            xt = -Math.sin(yawt);
            zt = Math.cos(yawt);
        }

        PacketHelper.Values pc = Client.instance.packet;
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        double yawt = Math.toRadians((double)mc.player.getYaw());
        yawt = Math.toRadians((double)MoveUtil.getmovedir());
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        PacketHelper.Values pc = Client.instance.packet;
        if (this.index1 == 2) {
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketCancel e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (e.getPacket() instanceof CommonPongC2SPacket && e.getPermissionidstate() < 9) {
            CommonPongC2SPacket c0f = (CommonPongC2SPacket)packetp;
            this.lastpong = (long)c0f.getParameter();
        }

        if (e.getPacket() instanceof KeepAliveC2SPacket && e.getPermissionidstate() < 9) {
            KeepAliveC2SPacket var8 = (KeepAliveC2SPacket)packetp;
        }

        if (e.getPacket() instanceof PlayerMoveC2SPacket) {
            PlayerMoveC2SPacket c03 = (PlayerMoveC2SPacket)packetp;
            if (!e.isCanceled() && e.permissionidstate < 10 && this.index5 == 1) {
                this.index5 = 0;
                e.cancel();
            }

            if (!(c03 instanceof Full)) {
            }
        }

        if (e.getPacket() instanceof PlayerActionC2SPacket) {
            PlayerActionC2SPacket c07 = (PlayerActionC2SPacket)packetp;
            if (c07.getAction().equals(Action.RELEASE_USE_ITEM) && e.permissionidstate < 5) {
            }
        }

        if (e.getPacket() instanceof PlayerInteractItemC2SPacket) {
            PlayerInteractItemC2SPacket c0u = (PlayerInteractItemC2SPacket)packetp;
            if (e.permissionidstate < 5) {
            }
        }

        if (e.getPacket() instanceof PlayerInteractBlockC2SPacket) {
            if (e.getPermissionidstate() > 0) {
                return;
            }

            PlayerInteractBlockC2SPacket var12 = (PlayerInteractBlockC2SPacket)packetp;
        }

        if (packetp instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            if (action.getType().equals(InteractType.ATTACK)) {
                PlayerInput var7 = mc.player.input.playerInput;
            }
        }
    }

    @EventTarget
    public void onmodify(EventSendPacketModify e) {
    }

    @EventTarget
    public void onmodify(EventSendPacketPost e) {
        Packet<?> packetp = e.getPacket();
        PacketHelper.Values pc = Client.instance.packet;
        if (packetp instanceof PlayerInteractEntityC2SPacket c02) {
            ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
            InteractTypeHandler action = ac2.getAction();
            if (action.getType().equals(InteractType.ATTACK)) {
            }
        }

        if (e.getPacket() instanceof PlayerMoveC2SPacket) {
            PlayerMoveC2SPacket var7 = (PlayerMoveC2SPacket)packetp;
        }
    }

    @EventTarget
    public void onre(EventRenderGui e) {
        DrawContext dc = e.dc();
    }

    public void sendAllC00s() {
        if (this.C00s.size() != 0) {
            PacketHelper.Values pc = Client.instance.packet;

            while (this.C00s.size() > 0) {
                PacketHelper.Values.sendPacket(this.C00s.pollFirst().getPacket(), 10);
            }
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
                        && entity instanceof PlayerEntity
                        && EntityUtil.getMinDistanceToEntity(entity, mc.player) < 2.0
                        && entity.isAlive()
            )
            .collect(Collectors.toList());
    }
}
