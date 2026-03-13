package base.client.managers;

import base.client.Client;
import base.client.feature.Module;
import base.client.feature.settings.config.Config;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import org.apache.commons.io.FilenameUtils;

public final class ConfigManager extends Manager<Config> {
    public static final File configDirectory = new File("Andromeda", "configs");
    private static final ArrayList<Config> loadedConfigs = new ArrayList<>();

    public ConfigManager() {
        this.setContents(loadConfigs());
        configDirectory.mkdirs();
    }

    private static ArrayList<Config> loadConfigs() {
        File[] files = configDirectory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (FilenameUtils.getExtension(file.getName()).equals("json")) {
                    loadedConfigs.add(new Config(FilenameUtils.removeExtension(file.getName())));
                }
            }
        }

        return loadedConfigs;
    }

    public static ArrayList<Config> getLoadedConfigs() {
        return loadedConfigs;
    }

    public void load() {
        if (!configDirectory.exists()) {
            configDirectory.mkdirs();
        }

        if (configDirectory != null) {
            File[] files = configDirectory.listFiles(fx -> !fx.isDirectory() && FilenameUtils.getExtension(fx.getName()).equals("json"));

            for (File f : files) {
                Config config = new Config(FilenameUtils.removeExtension(f.getName()).replace(" ", ""));
                loadedConfigs.add(config);
            }
        }
    }

    public void create(String configName) {
        if (!configDirectory.exists()) {
            configDirectory.mkdirs();
        }

        if (configDirectory != null) {
            File[] files = configDirectory.listFiles(fx -> !fx.isDirectory() && FilenameUtils.getExtension(fx.getName()).equals("json"));

            for (File f : files) {
                Config config = new Config(FilenameUtils.removeExtension(f.getName()).replace(" ", ""));
                loadedConfigs.add(config);
            }
        }

        for (Module module : Client.instance.featureManager.getModuleList()) {
            module.clear();
        }
    }

    public boolean loadConfig(String configName) {
        if (configName == null) {
            return false;
        } else {
            Config config = this.findConfig(configName);
            if (config == null) {
                return false;
            } else {
                try {
                    FileReader reader = new FileReader(config.getFile());
                    JsonParser parser = new JsonParser();
                    JsonObject object = (JsonObject)parser.parse(reader);
                    config.load(object);
                    return true;
                } catch (FileNotFoundException var6) {
                    return false;
                }
            }
        }
    }

    public boolean saveConfig(String configName) {
        if (configName == null) {
            return false;
        } else {
            Config config;
            if ((config = this.findConfig(configName)) == null) {
                Config newConfig = config = new Config(configName);
                this.getContents().add(newConfig);
            }

            String contentPrettyPrint = new GsonBuilder().setPrettyPrinting().create().toJson(config.save());

            try {
                FileWriter writer = new FileWriter(config.getFile());
                writer.write(contentPrettyPrint);
                writer.close();
                return true;
            } catch (IOException var5) {
                return false;
            }
        }
    }

    public Config findConfig(String configName) {
        if (configName == null) {
            return null;
        } else {
            for (Config config : this.getContents()) {
                if (config.getName().equalsIgnoreCase(configName)) {
                    return config;
                }
            }

            return new File(configDirectory, configName + ".json").exists() ? new Config(configName) : null;
        }
    }

    public boolean deleteConfig(String configName) {
        if (configName == null) {
            return false;
        } else {
            Config config;
            if ((config = this.findConfig(configName)) == null) {
                return false;
            } else {
                File f = config.getFile();
                this.getContents().remove(config);
                return f.exists() && f.delete();
            }
        }
    }
}
