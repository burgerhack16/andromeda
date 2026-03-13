package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.TimerHelper;
import base.mixin.client.accessors.ServerboundInteractPacketAccesor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.AxeItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractTypeHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;

public class ShieldBreaker extends Module {
    double xf2;
    double yf2;
    double zf2;
    public TimerHelper timerr = new TimerHelper();
    int index1;
    int index2;
    int index3;
    int state = 0;
    int axeslot = 0;
    int prevslot = 0;
    float yawf2;
    float pitchf2;
    public static NumberSetting relodams;
    public static NumberSetting tickstochange;
    int slpacketsd = -1;
    public static BooleanSetting InvCheck;
    public static ModeSetting Mode;

    public ShieldBreaker() {
        super("ShieldBreaker", "\u041b\u043e\u043c\u0430\u0435\u0442 \u0449\u0438\u0442\u044b", Type.Combat);
        Mode = new ModeSetting("Mode", "Always", () -> true, "Check", "Always");
        relodams = new NumberSetting("Reload ms", 200.0F, 0.0F, 2000.0F, 100.0F, () -> true);
        tickstochange = new NumberSetting("Change Time Ticks", 2.0F, 0.0F, 5.0F, 1.0F, () -> true);
        InvCheck = new BooleanSetting("Check Inventory", false, () -> true);
        this.addSettings(new Setting[]{Mode, tickstochange, relodams, InvCheck});
    }

    @Override
    public void onEnable() {
        this.index1 = 100;
        this.index2 = 0;
        this.index3 = 0;
        this.axeslot = 0;
        this.prevslot = 0;
        this.state = 0;
        this.xf2 = 0.0;
        this.yf2 = 0.0;
        this.zf2 = 0.0;
        this.yawf2 = 0.0F;
        this.pitchf2 = 0.0F;
        this.slpacketsd = -1;
        this.timerr.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onPrePacket(EventSendPacketCancel event) {
        if (!event.isCancelled()) {
            Packet<?> packetp = event.getPacket();
            if (packetp instanceof UpdateSelectedSlotC2SPacket && (float)this.index1 < tickstochange.getValue() && this.index2 != 0) {
                event.setCancelled(true);
            }

            if (packetp instanceof PlayerInteractEntityC2SPacket) {
                PacketHelper.Values pc = Client.instance.packet;
                PlayerInteractEntityC2SPacket c02 = (PlayerInteractEntityC2SPacket)packetp;
                if (packetp instanceof PlayerInteractEntityC2SPacket) {
                    ServerboundInteractPacketAccesor ac2 = (ServerboundInteractPacketAccesor)c02;
                    InteractTypeHandler action = ac2.getAction();
                    if (action.getType().equals(InteractType.ATTACK)) {
                        Entity ent = mc.world.getEntityById(ac2.getEntityId());
                        boolean needreason = true;
                        boolean check = Mode.getCurrentMode().equals("Check");
                        if ((ent != null && ent instanceof PlayerEntity && (((PlayerEntity)ent).isBlocking() || !check) || !needreason)
                            && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)
                            && this.timerr.hasTimeElapsed((long)relodams.getValue(), false)
                            && this.state == 0) {
                            boolean hasaxeinhotbar = false;
                            boolean hasaxeininventory = false;
                            this.prevslot = mc.player.getInventory().getSelectedSlot();

                            for (int i = 0; i < 9; i++) {
                                if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                                    this.index1 = 0;
                                    this.axeslot = i;
                                    PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                                    hasaxeinhotbar = true;
                                    this.state = 1;
                                    break;
                                }
                            }

                            if (!hasaxeinhotbar && InvCheck.isEnabled()) {
                                for (int ix = 0; ix < mc.player.currentScreenHandler.slots.size(); ix++) {
                                    if (mc.player.currentScreenHandler.getSlot(ix).getStack().getItem() instanceof AxeItem) {
                                        this.index1 = 0;
                                        this.axeslot = ix;
                                        hasaxeininventory = true;
                                        mc.interactionManager
                                            .clickSlot(
                                                mc.player.currentScreenHandler.syncId,
                                                ix,
                                                mc.player.getInventory().getSelectedSlot(),
                                                SlotActionType.SWAP,
                                                mc.player
                                            );
                                        mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                                        this.slpacketsd = ix;
                                        this.index3 = this.axeslot;
                                        this.state = 2;
                                        break;
                                    }
                                }
                            }

                            if (!hasaxeinhotbar && hasaxeininventory) {
                            }
                        }
                    }
                }
            }
        }
    }

    @EventTarget
    public void onPostPacket(EventPreMotion event) {
        if (this.state == 1) {
            PacketHelper.Values pc = Client.instance.packet;
            if ((float)this.index1 >= tickstochange.getValue()) {
                PacketHelper.Values.sendPacket(new UpdateSelectedSlotC2SPacket(this.prevslot));
                this.timerr.reset();
                this.state = 0;
                this.index1 = 0;
            }

            this.index1++;
        } else if (this.state == 2) {
            PacketHelper.Values pc = Client.instance.packet;
            if ((float)this.index1 >= tickstochange.getValue()) {
                mc.interactionManager
                    .clickSlot(
                        mc.player.currentScreenHandler.syncId, this.slpacketsd, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player
                    );
                mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                this.timerr.reset();
                this.state = 0;
                this.index1 = 0;
            }

            this.index1++;
        }
    }

    public float[] getRotationsNoMot2(Entity e) {
        float deltaX = (float)(e.getX() - mc.player.getX());
        float deltaY = (float)(e.getY() + 1.0 - (mc.player.getY() + (double)mc.player.getStandingEyeHeight()));
        float deltaZ = (float)(e.getZ() - mc.player.getZ());
        float getDistance = (float)(Math.sqrt(Math.pow((double)deltaX, 2.0)) + Math.sqrt(Math.pow((double)deltaZ, 2.0)));
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
        if (deltaX < 0.0F && deltaZ < 0.0F) {
            yaw = (float)(90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        } else if (deltaX > 0.0F && deltaZ < 0.0F) {
            yaw = (float)(-90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        }

        if (yaw < -360.0F) {
            yaw += 360.0F;
        }

        if (yaw > 360.0F) {
            yaw -= 360.0F;
        }

        return new float[]{yaw, pitch};
    }
}
