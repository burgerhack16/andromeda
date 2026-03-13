package base.client.helpers.impl.packet;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.exploit.PacketFixer;
import base.client.helpers.Helper;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerHelper;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class PacketHelper {
    public PacketHelper() {
    }

    public static class Values implements Helper {
        public int ticknotusingitem = 0;
        public int permissionidstate = 0;
        public boolean noevent = false;
        public static boolean chatnoevent = false;
        public static Mode lastaction = null;
        static MinecraftClient mc = MinecraftClient.getInstance();
        public TimerHelper lastTptimer = new TimerHelper();
        public TimerHelper lastVeltimer = new TimerHelper();
        public TimerHelper lastC02timer = new TimerHelper();
        public TimerHelper lastPlacementtimer = new TimerHelper();
        public int airpackets = 0;
        public int attackticks = 0;
        public int LastTpNum = 0;
        public double LastTpPosX = 0.0;
        public double LastTpPosY = 0.0;
        public double LastTpPosZ = 0.0;
        public double LastPosX = 0.0;
        public double LastPosY = 0.0;
        public double LastPosZ = 0.0;
        public double LastMotX = 0.0;
        public double LastMotY = 0.0;
        public double LastMotZ = 0.0;
        public float LastYaw = 0.0F;
        public float LastPitch = 0.0F;
        public boolean LastGround = false;
        public double LastGPosX = 0.0;
        public double LastGPosY = 0.0;
        public double LastGPosZ = 0.0;
        public double LastGMotX = 0.0;
        public double LastGMotY = 0.0;
        public double LastGMotZ = 0.0;
        public float LastGYaw = 0.0F;
        public float LastGPitch = 0.0F;
        public double LastNoGPosX = 0.0;
        public double LastNoGPosY = 0.0;
        public double LastNoGPosZ = 0.0;
        public double LastNoGMotX = 0.0;
        public double LastNoGMotY = 0.0;
        public double LastNoGMotZ = 0.0;
        public float LastNoGYaw = 0.0F;
        public float LastNoGPitch = 0.0F;
        public int prevslotid = 0;
        public Entity lastattackentity = null;
        public Box lastaabb = null;

        public Values() {
        }

        @EventTarget
        private void onReceivePacket(EventReceivePacketPre event) {
            Packet packetp = event.getPacket();
            if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
                PlayerPositionLookS2CPacket s08 = (PlayerPositionLookS2CPacket)event.getPacket();
                this.LastTpPosX = s08.change().position().x;
                this.LastTpPosY = s08.change().position().y;
                this.LastTpPosZ = s08.change().position().z;
                this.LastTpNum = s08.teleportId();
                this.lastTptimer.reset();
            }

            if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                EntityVelocityUpdateS2CPacket s12 = (EntityVelocityUpdateS2CPacket)event.getPacket();
                if (s12.getEntityId() == mc.player.getId() && !event.isCanceled()) {
                    this.lastVeltimer.reset();
                }
            }

            if (event.getPacket() instanceof GameJoinS2CPacket) {
                Client.instance.flagsch.flags.clear();
                this.ticknotusingitem = 999;
            }
        }

        @EventTarget
        private void onSendPacketPost(EventSendPacketBlink event) {
            if (!event.isCancelled()) {
                Packet<?> packetp = event.getPacket();
                if (event.getPermissionidstate() > 9) {
                    return;
                }

                if (packetp instanceof PlayerInteractBlockC2SPacket c08) {
                    this.lastPlacementtimer.reset();
                }

                if (packetp instanceof UpdateSelectedSlotC2SPacket c09) {
                    this.prevslotid = c09.getSelectedSlot();
                }

                if (packetp instanceof PlayerInteractEntityC2SPacket c02) {
                    ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
                    InteractTypeHandler action = ac2.getAction();
                    if (action.getType().equals(InteractType.ATTACK)) {
                        this.lastC02timer.reset();
                        this.attackticks = 0;
                        this.lastattackentity = mc.world.getEntityById(ac2.getEntityId());
                    }
                }

                if (packetp instanceof PlayerMoveC2SPacket c03) {
                    if (packetp instanceof PositionAndOnGround c04) {
                        if (c04.isOnGround()) {
                            this.LastGPosX = c04.getX(0.0);
                            this.LastGPosY = c04.getY(0.0);
                            this.LastGPosZ = c04.getZ(0.0);
                            this.LastGMotX = mc.player.getVelocity().getX();
                            this.LastGMotY = mc.player.getVelocity().getY();
                            this.LastGMotZ = mc.player.getVelocity().getZ();
                        } else {
                            this.LastNoGPosX = c04.getX(0.0);
                            this.LastNoGPosY = c04.getY(0.0);
                            this.LastNoGPosZ = c04.getZ(0.0);
                            this.LastNoGMotX = mc.player.getVelocity().getX();
                            this.LastNoGMotY = mc.player.getVelocity().getY();
                            this.LastNoGMotZ = mc.player.getVelocity().getZ();
                        }

                        this.lastaabb = mc.player.getBoundingBox();
                        this.LastPosX = c04.getX(0.0);
                        this.LastPosY = c04.getY(0.0);
                        this.LastPosZ = c04.getZ(0.0);
                        this.LastMotX = mc.player.getVelocity().getX();
                        this.LastMotY = mc.player.getVelocity().getY();
                        this.LastMotZ = mc.player.getVelocity().getZ();
                        this.LastGround = c04.isOnGround();
                    } else if (packetp instanceof Full c06) {
                        if (c06.isOnGround()) {
                            this.LastGPosX = c06.getX(0.0);
                            this.LastGPosY = c06.getY(0.0);
                            this.LastGPosZ = c06.getZ(0.0);
                            this.LastGMotX = mc.player.getVelocity().getX();
                            this.LastGMotY = mc.player.getVelocity().getY();
                            this.LastGMotZ = mc.player.getVelocity().getZ();
                            this.LastGYaw = c06.getYaw(0.0F);
                            this.LastGPitch = c06.getPitch(0.0F);
                        } else {
                            this.LastNoGPosX = c06.getX(0.0);
                            this.LastNoGPosY = c06.getY(0.0);
                            this.LastNoGPosZ = c06.getZ(0.0);
                            this.LastNoGMotX = mc.player.getVelocity().getX();
                            this.LastNoGMotY = mc.player.getVelocity().getY();
                            this.LastNoGMotZ = mc.player.getVelocity().getZ();
                            this.LastNoGYaw = c06.getYaw(0.0F);
                            this.LastNoGPitch = c06.getPitch(0.0F);
                        }

                        this.lastaabb = mc.player.getBoundingBox();
                        this.LastPosX = c06.getX(0.0);
                        this.LastPosY = c06.getY(0.0);
                        this.LastPosZ = c06.getZ(0.0);
                        this.LastMotX = mc.player.getVelocity().getX();
                        this.LastMotY = mc.player.getVelocity().getY();
                        this.LastMotZ = mc.player.getVelocity().getZ();
                        this.LastYaw = c06.getYaw(0.0F);
                        this.LastPitch = c06.getPitch(0.0F);
                        this.LastGround = c06.isOnGround();
                    } else if (packetp instanceof LookAndOnGround c05) {
                        if (c05.isOnGround()) {
                            this.LastGYaw = c05.getYaw(0.0F);
                            this.LastGPitch = c05.getPitch(0.0F);
                        } else {
                            this.LastNoGYaw = c05.getYaw(0.0F);
                            this.LastNoGPitch = c05.getPitch(0.0F);
                        }

                        this.LastYaw = c05.getYaw(0.0F);
                        this.LastPitch = c05.getPitch(0.0F);
                        this.LastGround = c05.isOnGround();
                    } else {
                        this.LastGround = c03.isOnGround();
                    }

                    if (this.LastGround) {
                        this.airpackets = 0;
                    } else {
                        this.airpackets++;
                    }
                }
            }
        }

        @EventTarget
        private void onTick(EventTick event) {
        }

        @EventTarget
        private void onUpdate(EventPreMotion event) {
            this.attackticks++;
            this.ticknotusingitem++;
            if (mc.player.isUsingItem()) {
                this.ticknotusingitem = 0;
            }
        }

        @EventTarget
        private void onSendPacket(EventSendPacketCancel event) {
            if (!event.isCancelled() && event.getPermissionidstate() < 3) {
                Packet<?> packetp = event.getPacket();
                if (packetp instanceof PlayerMoveC2SPacket c03) {
                    double deviation = 1.0E-6;
                    boolean needcancelump = Client.instance.featureManager.getModuleByClass(Disabler.class).getState()
                            && Disabler.MatrixTA188.isVisible()
                            && Disabler.MatrixTA188.isEnabled()
                        || Client.instance.featureManager.getModuleByClass(PacketFixer.class).getState() && PacketFixer.UselessMovePacket.isEnabled();
                    if (Client.instance.featureManager.getModuleByClass(PacketFixer.class).getState()
                        && PacketFixer.C06OnItemUseFix.isEnabled()
                        && packetp instanceof Full) {
                        boolean yandpspoof = false;
                        boolean xyzspoof = false;
                        Full c06 = (Full)packetp;
                        if (Math.abs(c06.getX(0.0) - this.LastPosX) < deviation
                            && Math.abs(c06.getY(0.0) - this.LastPosY) < deviation
                            && Math.abs(c06.getZ(0.0) - this.LastPosZ) < deviation) {
                            xyzspoof = true;
                        }

                        if ((double)RotationUtils.pitchdiff(mc.player.getPitch(), c06.getPitch(0.0F)) < deviation
                            && (double)RotationUtils.yawdiff(mc.player.getYaw(), c06.getYaw(0.0F)) < deviation) {
                            yandpspoof = true;
                        }

                        if (xyzspoof && yandpspoof && c06.isOnGround() == this.LastGround) {
                            event.setCancelled(true);
                        }
                    }

                    if (needcancelump && !event.isCanceled()) {
                        boolean nomove = Client.instance.featureManager.getModuleByClass(Disabler.class).getState()
                                && Disabler.MatrixTA188.isVisible()
                                && Disabler.MatrixTA188.isEnabled()
                            || Client.instance.featureManager.getModuleByClass(PacketFixer.class).getState() && PacketFixer.NoMove.isEnabled();
                        if (packetp instanceof OnGroundOnly) {
                            PlayerMoveC2SPacket c03st = (PlayerMoveC2SPacket)packetp;
                            if (c03st.isOnGround() == this.LastGround) {
                                event.setCancelled(true);
                            }
                        } else if (packetp instanceof PositionAndOnGround c04) {
                            if (Math.abs(c04.getX(0.0) - this.LastPosX) < deviation
                                && Math.abs(c04.getY(0.0) - this.LastPosY) < deviation
                                && Math.abs(c04.getZ(0.0) - this.LastPosZ) < deviation
                                && (nomove || MoveUtil.getspeed3() > deviation)) {
                                event.setCancelled(true);
                                if (c04.isOnGround() != this.LastGround) {
                                    sendPacket(new OnGroundOnly(c04.isOnGround(), c04.horizontalCollision()));
                                }
                            }
                        } else if (packetp instanceof LookAndOnGround c05) {
                            if ((double)RotationUtils.pitchdiff(this.LastPitch, c05.getPitch(0.0F)) < deviation
                                && (double)RotationUtils.yawdiff(this.LastYaw, c05.getYaw(0.0F)) < deviation) {
                                event.setCancelled(true);
                                if (c05.isOnGround() != this.LastGround) {
                                    sendPacket(new OnGroundOnly(c05.isOnGround(), c05.horizontalCollision()));
                                }
                            }
                        } else if (packetp instanceof Full) {
                            boolean yandpspoofx = false;
                            boolean xyzspoofx = false;
                            Full c06x = (Full)packetp;
                            if ((double)RotationUtils.pitchdiff(this.LastPitch, c06x.getPitch(0.0F)) < deviation
                                && (double)RotationUtils.yawdiff(this.LastYaw, c06x.getYaw(0.0F)) < deviation) {
                                yandpspoofx = true;
                            }

                            if (Math.abs(c06x.getX(0.0) - this.LastPosX) < deviation
                                && Math.abs(c06x.getY(0.0) - this.LastPosY) < deviation
                                && Math.abs(c06x.getZ(0.0) - this.LastPosZ) < deviation
                                && (nomove || MoveUtil.getspeed3() > deviation)) {
                                xyzspoofx = true;
                            }

                            if (!yandpspoofx && xyzspoofx) {
                                event.setCancelled(true);
                                sendPacket(new LookAndOnGround(c06x.getYaw(0.0F), c06x.getPitch(0.0F), c06x.isOnGround(), c06x.horizontalCollision()));
                            } else if (yandpspoofx && !xyzspoofx) {
                                event.setCancelled(true);
                                sendPacket(
                                    new PositionAndOnGround(
                                        c06x.getX(0.0), c06x.getY(0.0), c06x.getZ(0.0), c06x.isOnGround(), c06x.horizontalCollision()
                                    )
                                );
                            } else if (yandpspoofx && xyzspoofx) {
                                event.setCancelled(true);
                                if (c06x.isOnGround() != this.LastGround) {
                                    sendPacket(new OnGroundOnly(c06x.isOnGround(), c06x.horizontalCollision()));
                                }
                            }
                        }
                    }

                    if (!event.isCancelled()
                        && event.getPermissionidstate() < 3
                        && PacketFixer.InvalidMovePacketFix.isEnabled()
                        && Client.instance.featureManager.getModuleByClass(PacketFixer.class).getState()) {
                        if (packetp instanceof PositionAndOnGround c04x) {
                            new PositionAndOnGround(
                                this.isInvalid(c04x.getX(0.0)) ? this.LastPosX : c04x.getX(0.0),
                                this.isInvalid(c04x.getY(0.0)) ? this.LastPosY : c04x.getY(0.0),
                                this.isInvalid(c04x.getZ(0.0)) ? this.LastPosZ : c04x.getZ(0.0),
                                c04x.isOnGround(),
                                c04x.horizontalCollision()
                            );
                        } else if (packetp instanceof Full c06xx) {
                            new Full(
                                this.isInvalid(c06xx.getX(0.0)) ? this.LastPosX : c06xx.getX(0.0),
                                this.isInvalid(c06xx.getY(0.0)) ? this.LastPosY : c06xx.getY(0.0),
                                this.isInvalid(c06xx.getZ(0.0)) ? this.LastPosZ : c06xx.getZ(0.0),
                                this.isInvalid(c06xx.getYaw(0.0F)) ? this.LastYaw : c06xx.getYaw(0.0F),
                                this.isInvalid(c06xx.getPitch(0.0F)) ? this.LastPitch : c06xx.getPitch(0.0F),
                                c06xx.isOnGround(),
                                c06xx.horizontalCollision()
                            );
                        } else if (packetp instanceof LookAndOnGround c05x) {
                            new LookAndOnGround(
                                this.isInvalid(c05x.getYaw(0.0F)) ? this.LastYaw : c05x.getYaw(0.0F),
                                this.isInvalid(c05x.getPitch(0.0F)) ? this.LastPitch : c05x.getPitch(0.0F),
                                c05x.isOnGround(),
                                c05x.horizontalCollision()
                            );
                        }
                    }
                }
            }

            if (Client.instance.featureManager.getModuleByClass(PacketFixer.class).getState()) {
                event = PacketFixer.proccesevent(event);
            }

            if (!event.isCancelled()) {
                if (event.getPacket() instanceof ClientCommandC2SPacket) {
                    ClientCommandC2SPacket c0b = (ClientCommandC2SPacket)event.getPacket();
                    lastaction = c0b.getMode();
                }
            }
        }

        public static void sendCloseInventoryPacket() {
            MinecraftClient.getInstance().getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(MinecraftClient.getInstance().player.currentScreenHandler.syncId));
        }

        public static void sendSilentChat(String message) {
            chatnoevent = true;
            MinecraftClient.getInstance().getNetworkHandler().sendChatMessage(message);
            chatnoevent = false;
        }

        public static void sendPacket(Packet<?> packet) {
            sendPacket(packet, 0, false);
        }

        public static void sendPacket(Packet<?> packet, int permissionidstate) {
            sendPacket(packet, permissionidstate, false);
        }

        public static void sendPacket(Packet<?> packet, boolean noevent) {
            sendPacket(packet, noevent);
        }

        public static void sendPacket(Packet<?> packet, int permissionidstate, boolean noevent) {
            Client.instance.packet.permissionidstate = permissionidstate;
            Client.instance.packet.noevent = noevent;
            MinecraftClient.getInstance().getNetworkHandler().sendPacket(packet);
            Client.instance.packet.permissionidstate = 0;
            Client.instance.packet.noevent = false;
        }

        boolean isInvalid(float val) {
            return Float.isNaN(val) ? true : Float.isInfinite(val);
        }

        boolean isInvalid(double val) {
            return Double.isNaN(val) ? true : Double.isInfinite(val);
        }
    }
}
