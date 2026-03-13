package base.client.managers;

import base.client.feature.impl.client.ClientSounds;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.registry.Registries;

public class SoundManager {
    public final Identifier dairpods_s = Identifier.of("andromeda:dairpods");
    public SoundEvent dairpods_se = SoundEvent.of(this.dairpods_s);
    public final Identifier eairpods_s = Identifier.of("andromeda:eairpods");
    public SoundEvent eairpods_se = SoundEvent.of(this.eairpods_s);
    public final Identifier dakrien_s = Identifier.of("andromeda:dakrien");
    public SoundEvent dakrien_se = SoundEvent.of(this.dakrien_s);
    public final Identifier eakrien_s = Identifier.of("andromeda:eakrien");
    public SoundEvent eakrien_se = SoundEvent.of(this.eakrien_s);
    public final Identifier dalarm_s = Identifier.of("andromeda:dalarm");
    public SoundEvent dalarm_se = SoundEvent.of(this.dalarm_s);
    public final Identifier ealarm_s = Identifier.of("andromeda:ealarm");
    public SoundEvent ealarm_se = SoundEvent.of(this.ealarm_s);
    public final Identifier daugustus_s = Identifier.of("andromeda:daugustus");
    public SoundEvent daugustus_se = SoundEvent.of(this.daugustus_s);
    public final Identifier eaugustus_s = Identifier.of("andromeda:eaugustus");
    public SoundEvent eaugustus_se = SoundEvent.of(this.eaugustus_s);
    public final Identifier dbaloon_s = Identifier.of("andromeda:dbaloon");
    public SoundEvent dbaloon_se = SoundEvent.of(this.dbaloon_s);
    public final Identifier ebaloon_s = Identifier.of("andromeda:ebaloon");
    public SoundEvent ebaloon_se = SoundEvent.of(this.ebaloon_s);
    public final Identifier dbaloonfast_s = Identifier.of("andromeda:dbaloonfast");
    public SoundEvent dbaloonfast_se = SoundEvent.of(this.dbaloonfast_s);
    public final Identifier ebaloonfast_s = Identifier.of("andromeda:ebaloonfast");
    public SoundEvent ebaloonfast_se = SoundEvent.of(this.ebaloonfast_s);
    public final Identifier dbasic_s = Identifier.of("andromeda:dbasic");
    public SoundEvent dbasic_se = SoundEvent.of(this.dbasic_s);
    public final Identifier ebasic_s = Identifier.of("andromeda:ebasic");
    public SoundEvent ebasic_se = SoundEvent.of(this.ebasic_s);
    public final Identifier dbreak_s = Identifier.of("andromeda:dbreak");
    public SoundEvent dbreak_se = SoundEvent.of(this.dbreak_s);
    public final Identifier ebreak_s = Identifier.of("andromeda:ebreak");
    public SoundEvent ebreak_se = SoundEvent.of(this.ebreak_s);
    public final Identifier dbubble_s = Identifier.of("andromeda:dbubble");
    public SoundEvent dbubble_se = SoundEvent.of(this.dbubble_s);
    public final Identifier ebubble_s = Identifier.of("andromeda:ebubble");
    public SoundEvent ebubble_se = SoundEvent.of(this.ebubble_s);
    public final Identifier ddiscord_s = Identifier.of("andromeda:ddiscord");
    public SoundEvent ddiscord_se = SoundEvent.of(this.ddiscord_s);
    public final Identifier ediscord_s = Identifier.of("andromeda:ediscord");
    public SoundEvent ediscord_se = SoundEvent.of(this.ediscord_s);
    public final Identifier dfrontiers_s = Identifier.of("andromeda:dfrontiers");
    public SoundEvent dfrontiers_se = SoundEvent.of(this.dfrontiers_s);
    public final Identifier efrontiers_s = Identifier.of("andromeda:efrontiers");
    public SoundEvent efrontiers_se = SoundEvent.of(this.efrontiers_s);
    public final Identifier dheavy_s = Identifier.of("andromeda:dheavy");
    public SoundEvent dheavy_se = SoundEvent.of(this.dheavy_s);
    public final Identifier eheavy_s = Identifier.of("andromeda:eheavy");
    public SoundEvent eheavy_se = SoundEvent.of(this.eheavy_s);
    public final Identifier disable_s = Identifier.of("andromeda:disable");
    public SoundEvent disable_se = SoundEvent.of(this.disable_s);
    public final Identifier enable_s = Identifier.of("andromeda:enable");
    public SoundEvent enable_se = SoundEvent.of(this.enable_s);
    public final Identifier dnursultan_s = Identifier.of("andromeda:dnursultan");
    public SoundEvent dnursultan_se = SoundEvent.of(this.dnursultan_s);
    public final Identifier enursultan_s = Identifier.of("andromeda:enursultan");
    public SoundEvent enursultan_se = SoundEvent.of(this.enursultan_s);
    public final Identifier dori_s = Identifier.of("andromeda:dori");
    public SoundEvent dori_se = SoundEvent.of(this.dori_s);
    public final Identifier eori_s = Identifier.of("andromeda:eori");
    public SoundEvent eori_se = SoundEvent.of(this.eori_s);
    public final Identifier dori2_s = Identifier.of("andromeda:dori2");
    public SoundEvent dori2_se = SoundEvent.of(this.dori2_s);
    public final Identifier eori2_s = Identifier.of("andromeda:eori2");
    public SoundEvent eori2_se = SoundEvent.of(this.eori2_s);
    public final Identifier dpiano_s = Identifier.of("andromeda:dpiano");
    public SoundEvent dpiano_se = SoundEvent.of(this.dpiano_s);
    public final Identifier epiano_s = Identifier.of("andromeda:epiano");
    public SoundEvent epiano_se = SoundEvent.of(this.epiano_s);
    public final Identifier dsigma_s = Identifier.of("andromeda:dsigma");
    public SoundEvent dsigma_se = SoundEvent.of(this.dsigma_s);
    public final Identifier esigma_s = Identifier.of("andromeda:esigma");
    public SoundEvent esigma_se = SoundEvent.of(this.esigma_s);
    public final Identifier dspeech_s = Identifier.of("andromeda:dspeech");
    public SoundEvent dspeech_se = SoundEvent.of(this.dspeech_s);
    public final Identifier espeech_s = Identifier.of("andromeda:espeech");
    public SoundEvent espeech_se = SoundEvent.of(this.espeech_s);
    public final Identifier dspeechecho_s = Identifier.of("andromeda:dspeechecho");
    public SoundEvent dspeechecho_se = SoundEvent.of(this.dspeechecho_s);
    public final Identifier espeechecho_s = Identifier.of("andromeda:espeechecho");
    public SoundEvent espeechecho_se = SoundEvent.of(this.espeechecho_s);
    public final Identifier dsweep_s = Identifier.of("andromeda:dsweep");
    public SoundEvent dsweep_se = SoundEvent.of(this.dsweep_s);
    public final Identifier esweep_s = Identifier.of("andromeda:esweep");
    public SoundEvent esweep_se = SoundEvent.of(this.esweep_s);
    public final Identifier dtone_s = Identifier.of("andromeda:dtone");
    public SoundEvent dtone_se = SoundEvent.of(this.dtone_s);
    public final Identifier etone_s = Identifier.of("andromeda:etone");
    public SoundEvent etone_se = SoundEvent.of(this.etone_s);
    public final Identifier dvega_s = Identifier.of("andromeda:dvega");
    public SoundEvent dvega_se = SoundEvent.of(this.dvega_s);
    public final Identifier evega_s = Identifier.of("andromeda:evega");
    public SoundEvent evega_se = SoundEvent.of(this.evega_s);
    public final Identifier dvl_s = Identifier.of("andromeda:dvl");
    public SoundEvent dvl_se = SoundEvent.of(this.dvl_s);
    public final Identifier evl_s = Identifier.of("andromeda:evl");
    public SoundEvent evl_se = SoundEvent.of(this.evl_s);
    public final Identifier dwood_s = Identifier.of("andromeda:dwood");
    public SoundEvent dwood_se = SoundEvent.of(this.dwood_s);
    public final Identifier ewood_s = Identifier.of("andromeda:ewood");
    public SoundEvent ewood_se = SoundEvent.of(this.ewood_s);
    public final Identifier dmouse_s = Identifier.of("andromeda:dmouse");
    public SoundEvent dmouse_se = SoundEvent.of(this.dmouse_s);
    public final Identifier emouse_s = Identifier.of("andromeda:emouse");
    public SoundEvent emouse_se = SoundEvent.of(this.emouse_s);
    public final Identifier dexecution_s = Identifier.of("andromeda:dexecution");
    public SoundEvent dexecution_se = SoundEvent.of(this.dexecution_s);
    public final Identifier eexecution_s = Identifier.of("andromeda:eexecution");
    public SoundEvent eexecution_se = SoundEvent.of(this.eexecution_s);
    public final Identifier skeet_s = Identifier.of("andromeda:skeet");
    public SoundEvent skeet_se = SoundEvent.of(this.skeet_s);
    public final Identifier neverlose_s = Identifier.of("andromeda:neverlose");
    public SoundEvent neverlose_se = SoundEvent.of(this.neverlose_s);

    public SoundManager() {
    }

    public void registerSounds() {
        Registry.register(Registries.SOUND_EVENT, this.dairpods_s, this.dairpods_se);
        Registry.register(Registries.SOUND_EVENT, this.eairpods_s, this.eairpods_se);
        Registry.register(Registries.SOUND_EVENT, this.dakrien_s, this.dakrien_se);
        Registry.register(Registries.SOUND_EVENT, this.eakrien_s, this.eakrien_se);
        Registry.register(Registries.SOUND_EVENT, this.dalarm_s, this.dalarm_se);
        Registry.register(Registries.SOUND_EVENT, this.ealarm_s, this.ealarm_se);
        Registry.register(Registries.SOUND_EVENT, this.daugustus_s, this.daugustus_se);
        Registry.register(Registries.SOUND_EVENT, this.eaugustus_s, this.eaugustus_se);
        Registry.register(Registries.SOUND_EVENT, this.dbaloon_s, this.dbaloon_se);
        Registry.register(Registries.SOUND_EVENT, this.ebaloon_s, this.ebaloon_se);
        Registry.register(Registries.SOUND_EVENT, this.dbaloonfast_s, this.dbaloonfast_se);
        Registry.register(Registries.SOUND_EVENT, this.ebaloonfast_s, this.ebaloonfast_se);
        Registry.register(Registries.SOUND_EVENT, this.dbasic_s, this.dbasic_se);
        Registry.register(Registries.SOUND_EVENT, this.ebasic_s, this.ebasic_se);
        Registry.register(Registries.SOUND_EVENT, this.dbreak_s, this.dbreak_se);
        Registry.register(Registries.SOUND_EVENT, this.ebreak_s, this.ebreak_se);
        Registry.register(Registries.SOUND_EVENT, this.dbubble_s, this.dbubble_se);
        Registry.register(Registries.SOUND_EVENT, this.ebubble_s, this.ebubble_se);
        Registry.register(Registries.SOUND_EVENT, this.ddiscord_s, this.ddiscord_se);
        Registry.register(Registries.SOUND_EVENT, this.ediscord_s, this.ediscord_se);
        Registry.register(Registries.SOUND_EVENT, this.dfrontiers_s, this.dfrontiers_se);
        Registry.register(Registries.SOUND_EVENT, this.efrontiers_s, this.efrontiers_se);
        Registry.register(Registries.SOUND_EVENT, this.dheavy_s, this.dheavy_se);
        Registry.register(Registries.SOUND_EVENT, this.eheavy_s, this.eheavy_se);
        Registry.register(Registries.SOUND_EVENT, this.disable_s, this.disable_se);
        Registry.register(Registries.SOUND_EVENT, this.enable_s, this.enable_se);
        Registry.register(Registries.SOUND_EVENT, this.dnursultan_s, this.dnursultan_se);
        Registry.register(Registries.SOUND_EVENT, this.enursultan_s, this.enursultan_se);
        Registry.register(Registries.SOUND_EVENT, this.dori_s, this.dori_se);
        Registry.register(Registries.SOUND_EVENT, this.eori_s, this.eori_se);
        Registry.register(Registries.SOUND_EVENT, this.dori2_s, this.dori2_se);
        Registry.register(Registries.SOUND_EVENT, this.eori2_s, this.eori2_se);
        Registry.register(Registries.SOUND_EVENT, this.dpiano_s, this.dpiano_se);
        Registry.register(Registries.SOUND_EVENT, this.epiano_s, this.epiano_se);
        Registry.register(Registries.SOUND_EVENT, this.dsigma_s, this.dsigma_se);
        Registry.register(Registries.SOUND_EVENT, this.esigma_s, this.esigma_se);
        Registry.register(Registries.SOUND_EVENT, this.dspeech_s, this.dspeech_se);
        Registry.register(Registries.SOUND_EVENT, this.espeech_s, this.espeech_se);
        Registry.register(Registries.SOUND_EVENT, this.dspeechecho_s, this.dspeechecho_se);
        Registry.register(Registries.SOUND_EVENT, this.espeechecho_s, this.espeechecho_se);
        Registry.register(Registries.SOUND_EVENT, this.dsweep_s, this.dsweep_se);
        Registry.register(Registries.SOUND_EVENT, this.esweep_s, this.esweep_se);
        Registry.register(Registries.SOUND_EVENT, this.dtone_s, this.dtone_se);
        Registry.register(Registries.SOUND_EVENT, this.etone_s, this.etone_se);
        Registry.register(Registries.SOUND_EVENT, this.dvega_s, this.dvega_se);
        Registry.register(Registries.SOUND_EVENT, this.evega_s, this.evega_se);
        Registry.register(Registries.SOUND_EVENT, this.dvl_s, this.dvl_se);
        Registry.register(Registries.SOUND_EVENT, this.evl_s, this.evl_se);
        Registry.register(Registries.SOUND_EVENT, this.dwood_s, this.dwood_se);
        Registry.register(Registries.SOUND_EVENT, this.ewood_s, this.ewood_se);
        Registry.register(Registries.SOUND_EVENT, this.dmouse_s, this.dmouse_se);
        Registry.register(Registries.SOUND_EVENT, this.emouse_s, this.emouse_se);
        Registry.register(Registries.SOUND_EVENT, this.dexecution_s, this.dexecution_se);
        Registry.register(Registries.SOUND_EVENT, this.eexecution_s, this.eexecution_se);
        Registry.register(Registries.SOUND_EVENT, this.skeet_s, this.skeet_se);
        Registry.register(Registries.SOUND_EVENT, this.neverlose_s, this.neverlose_se);
    }

    public void playSound(SoundEvent sound) {
        if (MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
            MinecraftClient.getInstance()
                .world
                .playSound(MinecraftClient.getInstance().player, MinecraftClient.getInstance().player.getBlockPos(), sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    public void playEnable() {
        String var1 = ClientSounds.Mode.getCurrentMode().toLowerCase();
        switch (var1) {
            case "airpods":
                this.playSound(this.eairpods_se);
                break;
            case "akrien":
                this.playSound(this.eakrien_se);
                break;
            case "wood":
                this.playSound(this.ewood_se);
                break;
            case "alarm":
                this.playSound(this.ealarm_se);
                break;
            case "augustus":
                this.playSound(this.eaugustus_se);
                break;
            case "baloon":
                this.playSound(this.ebaloon_se);
                break;
            case "baloonfast":
                this.playSound(this.ebaloonfast_se);
                break;
            case "basic":
                this.playSound(this.ebasic_se);
                break;
            case "break":
                this.playSound(this.ebreak_se);
                break;
            case "bubble":
                this.playSound(this.ebubble_se);
                break;
            case "frontiers":
                this.playSound(this.efrontiers_se);
                break;
            case "vega":
                this.playSound(this.evega_se);
                break;
            case "vl":
                this.playSound(this.evl_se);
                break;
            case "nursultan":
                this.playSound(this.enursultan_se);
                break;
            case "ori2":
                this.playSound(this.eori2_se);
                break;
            case "ori":
                this.playSound(this.eori_se);
                break;
            case "discord":
                this.playSound(this.ediscord_se);
                break;
            case "piano":
                this.playSound(this.epiano_se);
                break;
            case "heavy":
                this.playSound(this.eheavy_se);
                break;
            case "sigma":
                this.playSound(this.esigma_se);
                break;
            case "speech":
                this.playSound(this.espeech_se);
                break;
            case "speechecho":
                this.playSound(this.espeechecho_se);
                break;
            case "sweep":
                this.playSound(this.esweep_se);
                break;
            case "tone":
                this.playSound(this.etone_se);
                break;
            case "mouse":
                this.playSound(this.emouse_se);
                break;
            case "execution":
                this.playSound(this.eexecution_se);
        }
    }

    public void playDisable() {
        String var1 = ClientSounds.Mode.getCurrentMode().toLowerCase();
        switch (var1) {
            case "airpods":
                this.playSound(this.dairpods_se);
                break;
            case "akrien":
                this.playSound(this.dakrien_se);
                break;
            case "wood":
                this.playSound(this.dwood_se);
                break;
            case "alarm":
                this.playSound(this.dalarm_se);
                break;
            case "augustus":
                this.playSound(this.daugustus_se);
                break;
            case "baloon":
                this.playSound(this.dbaloon_se);
                break;
            case "baloonfast":
                this.playSound(this.dbaloonfast_se);
                break;
            case "basic":
                this.playSound(this.dbasic_se);
                break;
            case "break":
                this.playSound(this.dbreak_se);
                break;
            case "bubble":
                this.playSound(this.dbubble_se);
                break;
            case "frontiers":
                this.playSound(this.dfrontiers_se);
                break;
            case "vega":
                this.playSound(this.dvega_se);
                break;
            case "vl":
                this.playSound(this.dvl_se);
                break;
            case "nursultan":
                this.playSound(this.dnursultan_se);
                break;
            case "ori2":
                this.playSound(this.dori2_se);
                break;
            case "ori":
                this.playSound(this.dori_se);
                break;
            case "discord":
                this.playSound(this.ddiscord_se);
                break;
            case "piano":
                this.playSound(this.dpiano_se);
                break;
            case "heavy":
                this.playSound(this.dheavy_se);
                break;
            case "sigma":
                this.playSound(this.dsigma_se);
                break;
            case "speech":
                this.playSound(this.dspeech_se);
                break;
            case "speechecho":
                this.playSound(this.dspeechecho_se);
                break;
            case "sweep":
                this.playSound(this.dsweep_se);
                break;
            case "tone":
                this.playSound(this.dtone_se);
                break;
            case "mouse":
                this.playSound(this.dmouse_se);
                break;
            case "execution":
                this.playSound(this.dexecution_se);
        }
    }
}
