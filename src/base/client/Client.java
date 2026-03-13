package base.client;

import base.client.cmd.CommandManager;
import base.client.effekseer.installer.LoadNatives;
import base.client.event.EventManager;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventShutdownClient;
import base.client.event.events.impl.input.EventKeyPress;
import base.client.feature.Module;
import base.client.files.FileManager;
import base.client.files.impl.FriendConfig;
import base.client.files.impl.MacroConfig;
import base.client.files.impl.MainConfig;
import base.client.helpers.Helper;
import base.client.helpers.impl.misc.ChatHelper;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.impl.render.render3d.RenderPresets;
import base.client.macro.Macro;
import base.client.managers.ConfigManager;
import base.client.managers.FriendManager;
import base.client.managers.LangManager;
import base.client.managers.MacroManager;
import base.client.managers.ModuleManager;
import base.client.managers.SoundManager;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

public class Client implements Helper {
    public static Client instance = new Client();
    public static boolean isghost = false;
    public static final String name = "Andromeda";
    public static String clientName = "Andromeda";
    public String type = "Fabric";
    public String version = "0.13";
    public String status = "Release";
    public String configname = "StartConfig";
    public String langname = "ru";
    public Queue<String> devs = new LinkedList<>();
    public CommandManager commandManager;
    public ModuleManager featureManager = new ModuleManager();
    public MacroManager macroManager;
    public PacketHelper.Values packet = new PacketHelper.Values();
    public SoundManager soundManager;
    public FileManager fileManager;
    public FriendManager friendManager;
    public ConfigManager configManager;
    public LangManager langManager;
    public FlagHelper.Flags flagsch = new FlagHelper.Flags();
    public static LoadNatives loadNatives;
    public static float timerspeed = 1.0F;
    public static boolean running = false;
    public static Map<String, String> langmap = new HashMap<>();

    public Client() {
    }

    public void load() throws IOException {
        this.configname = "StartConfig";
        RenderPresets.init();
        loadNatives = new LoadNatives();
        this.fileManager = new FileManager();
        this.configManager = new ConfigManager();
        this.friendManager = new FriendManager();
        this.langManager = new LangManager();
        this.soundManager = new SoundManager();
        this.featureManager = new ModuleManager();
        this.macroManager = new MacroManager();
        this.commandManager = new CommandManager();
        this.packet = new PacketHelper.Values();
        this.flagsch = new FlagHelper.Flags();
        this.fileManager.loadFiles();

        try {
            this.fileManager.getFile(FriendConfig.class).loadFile();
        } catch (Exception var4) {
        }

        try {
            this.fileManager.getFile(MacroConfig.class).loadFile();
        } catch (Exception var3) {
        }

        try {
            this.fileManager.getFile(MainConfig.class).loadFile();
        } catch (Exception var2) {
        }

        this.soundManager.registerSounds();
        EventManager.register(this.packet);
        EventManager.register(this);
        running = true;
    }

    public static String translate(String label) {
        return langmap.get(label) == null ? label : langmap.get(label);
    }

    public static void clear() {
        langmap.clear();
    }

    public static LoadNatives getNativeLoader() {
        return loadNatives;
    }

    @EventTarget
    public void shutDown(EventShutdownClient event) {
        EventManager.unregister(this);
        instance.configManager.saveConfig(instance.configname);
        (this.fileManager = new FileManager()).saveFiles();
    }

    @EventTarget
    public void onInputKey(EventKeyPress event) {
        for (Module feature : this.featureManager.getModuleList()) {
            if (feature.getBind() == event.getKey()) {
                feature.toggle();
            }
        }

        for (Macro macro : this.macroManager.getMacros()) {
            if (macro.getKey() == event.getKey() && mc.player != null && mc.player.getHealth() > 0.0F) {
                ChatHelper.addChatMessage(macro.getValue());
            }
        }
    }
}
