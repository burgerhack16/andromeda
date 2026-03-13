package base.client.feature.impl.info;

import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.hud.Notifications;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.utils.TimerHelper;
import base.client.ui.notification.NotificationManager;
import base.client.ui.notification.NotificationType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Formatting;
import net.minecraft.client.network.PlayerListEntry;

public class StaffDetector extends Module {
    private int index = 0;
    private int lastAdmCount = 0;
    private final Set<String> map = new HashSet<>();
    private static List<String> shotbowadmins = new ArrayList<>(
        Arrays.asList(
            "0xCAFEFE",
            "Mistri",
            "Axyy",
            "lazertester",
            "Robertthegoat",
            "97WaterPolo",
            "aet2505",
            "Galap",
            "McJeffr",
            "Mistri",
            "halowars91",
            "Hilevi",
            "Pyachi2002",
            "Rafiki2085",
            "Red_Epicness",
            "_Silver",
            "InstantLightning",
            "JACOBSMILE",
            "JonnyDvE",
            "kbsfe",
            "ru555e11",
            "Selictove",
            "wmn",
            "sellejz",
            "Agypagy",
            "BasicAly",
            "Carrots386",
            "DJ_Pedro",
            "FullAdmin",
            "ImbC",
            "JTGangsterLP6",
            "M4bi",
            "Mistri",
            "MrJack",
            "GunOverdose",
            "pigplayer",
            "Pyachi2002",
            "Outra",
            "Rinjani",
            "Sevy13",
            "SnowVi1liers",
            "naqare",
            "ACrispyTortilla",
            "Hughzaz",
            "Moshyn",
            "Navarr",
            "ShadowLAX",
            "Brxnton",
            "ImAbbyy",
            "lPirlo",
            "Jarool",
            "Bupin",
            "Xhat",
            "EnderMCx",
            "LangScott",
            "WTDpuddles",
            "Daggez",
            "TurtleCobra",
            "OrcaHedral"
        )
    );
    private static List<String> forsadmins = new ArrayList<>(
        Arrays.asList(
            "TimoG03",
            "MelodicBlaze",
            "interlina",
            "002zrxs9fq",
            "kot_1220",
            "xentrazwq",
            "69shymx7nq",
            "kairaqqw",
            "quedasae",
            "P0dp1vaSn1kkk",
            "sdfqqqqee_df",
            "Zaximiiss",
            "quedasae",
            "seqwissehell",
            "sausagge_OMG228",
            "Mikasaaz",
            "holyrevived",
            "qwertaim",
            "BestMark",
            "VapeShelf_",
            "1gn0re",
            "recentinfusion",
            "skyqwwrrs",
            "shxmure",
            "Jewaxskava",
            "\u0447\u0443\u0440\u043a\u0430",
            "murdesst",
            "sycxphant",
            "BestDan",
            "1Kynntydynpkynby",
            "aweings",
            "wernerut",
            "saydexxs_",
            "01Artes_",
            "Sauron1385",
            "auf_Papiros",
            "liwyToo",
            "Emma",
            "KA-R-GA",
            "Blada",
            "Lerbim",
            "afina",
            "Mr_Kilir",
            "_Ambiguity_",
            "ItsRazum",
            "Rodion8920",
            "quelis_X",
            "l0nd0nmcc",
            "_BaNanaaaaaaaa_",
            "timofeybigdickov",
            "xueta5k",
            "kasai555",
            "dumplingmutit",
            "interdsciplinary",
            "delaytheeruption",
            "frvctal",
            "Cold_RemToxic",
            "your__tyanka___",
            "ego1liv",
            "4eRHa9I_CMeRTb",
            "06phasmophobia6",
            "AQW_ygaHVVAzkxk",
            "Aquariiuss",
            "vsolws",
            "TITANS",
            "131202",
            "bredz",
            "Lunuyac",
            "bloodcompetition",
            "_BLoOd_DeMoN_",
            "countesspainrose",
            "Reverine",
            "Whitte112",
            "6ENZZZO",
            "agitazya",
            "~WarDen~",
            "Uglystephan_loh",
            "broodmxther",
            "youshimura",
            "YOUTOP",
            "DeliciousCandy77",
            "deepintrusion",
            "PROFESIONAL2014",
            "potoke_smex",
            "yoniXD",
            "Zeoltsider",
            "myrieals",
            "778800"
        )
    );
    private static List<String> mladmins = new ArrayList<>(Arrays.asList("TimoG03", "mirwiqon", "vano123", "_BuRdAlAk_"));
    public static final List<String> stafflist = new ArrayList<>();
    private TimerHelper timer = new TimerHelper();
    static ModeSetting ListMode = new ModeSetting("List Mode", "ShotBow", () -> true, "Saved", "ShotBow", "ForsCraft", "MLegacy");
    ModeSetting UpdateMode = new ModeSetting("Update Mode", "OnUpdate", () -> true, "Delay", "OnUpdate", "None");
    NumberSetting Delay = new NumberSetting("Delay", 1000.0F, 0.0F, 10000.0F, 100.0F, () -> this.UpdateMode.getCurrentMode().equals("Delay"));
    BooleanSetting AlertNickNames = new BooleanSetting("Alert NickNames", true, () -> !this.UpdateMode.getCurrentMode().equals("None"));
    BooleanSetting AlertDecreasing = new BooleanSetting("Alert Decreasing", true, () -> this.UpdateMode.getCurrentMode().equals("OnUpdate"));
    BooleanSetting Sound = new BooleanSetting("Sound Alert", false, () -> !this.UpdateMode.getCurrentMode().equals("None"));
    BooleanSetting Notification = new BooleanSetting("Notification Alert", false, () -> !this.UpdateMode.getCurrentMode().equals("None"));
    BooleanSetting Chat = new BooleanSetting("Chat Alert", true, () -> !this.UpdateMode.getCurrentMode().equals("None"));

    public StaffDetector() {
        super("StaffDetector", "\u0418\u0441\u043a\u0430\u0442\u044c \u0430\u0434\u043c\u0438\u043d\u043e\u0432", Type.Info);
        this.addSettings(
            new Setting[]{ListMode, this.UpdateMode, this.Delay, this.AlertDecreasing, this.AlertNickNames, this.Sound, this.Notification, this.Chat}
        );
    }

    @EventTarget
    public void onReceivePacket(EventTick event) {
        if (mc.player != null) {
            List<String> checklist = getStaffList();
            this.map.clear();

            for (PlayerListEntry playerListEntry : mc.getNetworkHandler().getPlayerList()) {
                for (String admin : checklist) {
                    if (admin != null && playerListEntry.getProfile().getName().contains(admin)) {
                        this.map.add(admin);
                    }
                }
            }

            String ss = "";
            if (this.AlertNickNames.isEnabled() && this.map.size() > 0) {
                for (String adminx : this.map) {
                    ss = ss + Formatting.LIGHT_PURPLE + adminx + Formatting.RESET;
                    ss = ss + " | ";
                }

                ss = ss.substring(0, ss.length() - 2);
            }

            if (this.UpdateMode.getCurrentMode().equals("OnUpdate")
                && (this.AlertDecreasing.isEnabled() ? this.lastAdmCount != this.map.size() : this.lastAdmCount < this.map.size())) {
                if (this.Chat.isEnabled()) {
                    ChatHelper.addChatMessage("Admin count: " + this.map.size());
                }

                if (this.Notification.isEnabled() && Notifications.state.isEnabled()) {
                    NotificationManager.publicity(
                        "Admin count:", this.map.size() + "", 2, this.map.size() == 0 ? NotificationType.WARNING : NotificationType.SUCCESS
                    );
                }

                if (this.AlertNickNames.isEnabled() && this.map.size() > 0) {
                    if (this.Chat.isEnabled()) {
                        ChatHelper.addChatMessage("Admins: " + ss);
                    }

                    if (this.Notification.isEnabled() && Notifications.state.isEnabled()) {
                        NotificationManager.publicity("Admins detected: ", ss, 2, this.map.size() == 0 ? NotificationType.WARNING : NotificationType.SUCCESS);
                    }
                }
            }

            if (this.UpdateMode.getCurrentMode().equals("Delay") && this.timer.hasTimeElapsed((long)this.Delay.getValue(), false)) {
                this.index++;
                if (this.index >= checklist.size()) {
                    if (this.map.isEmpty()) {
                        if (this.Chat.isEnabled()) {
                            ChatHelper.addChatMessage("Admin checker found no admins at the moment");
                        }

                        if (this.Notification.isEnabled() && Notifications.state.isEnabled()) {
                            NotificationManager.publicity("No Admins", "", 2, NotificationType.SUCCESS);
                        }
                    } else {
                        if (this.Chat.isEnabled()) {
                            ChatHelper.addChatMessage("Admin count: " + this.map.size());
                        }

                        if (this.Notification.isEnabled() && Notifications.state.isEnabled()) {
                            NotificationManager.publicity("Admin count: ", this.map.size() + "", 2, NotificationType.SUCCESS);
                        }

                        if (this.AlertNickNames.isEnabled()) {
                            if (this.Chat.isEnabled()) {
                                ChatHelper.addChatMessage("Admins: " + ss);
                            }

                            if (this.Notification.isEnabled() && Notifications.state.isEnabled()) {
                                NotificationManager.publicity(
                                    "Admins detected: ", ss, 2, this.map.size() == 0 ? NotificationType.WARNING : NotificationType.SUCCESS
                                );
                            }
                        }
                    }

                    this.map.clear();
                    this.index = 0;
                }

                this.timer.reset();
            }

            this.lastAdmCount = this.map.size();
        }
    }

    public static List<String> getStaffList() {
        List<String> checklist = new ArrayList<>();
        String var1 = ListMode.getCurrentMode();
        switch (var1) {
            case "ShotBow":
                checklist = shotbowadmins;
                break;
            case "ForsCraft":
                checklist = forsadmins;
                break;
            case "MLegacy":
                checklist = mladmins;
                break;
            case "Saved":
                checklist = stafflist;
        }

        return checklist;
    }

    public static boolean isPlayerStaff(String name) {
        List<String> list = getStaffList();
        return list.contains(name);
    }
}
