package base.client.managers;

import base.client.Client;
import base.client.feature.Module;
import base.client.lang.Lang;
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

public final class LangManager extends Manager<Lang> {
    public static final File langDirectory = new File("Andromeda", "langs");
    private static final ArrayList<Lang> loadedLangs = new ArrayList<>();

    public LangManager() {
        this.setContents(loadLangs());
        langDirectory.mkdirs();
    }

    private static ArrayList<Lang> loadLangs() {
        File[] files = langDirectory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (FilenameUtils.getExtension(file.getName()).equals("json")) {
                    loadedLangs.add(new Lang(FilenameUtils.removeExtension(file.getName())));
                }
            }
        }

        return loadedLangs;
    }

    public static ArrayList<Lang> getLoadedLangs() {
        return loadedLangs;
    }

    public void load() {
        if (!langDirectory.exists()) {
            langDirectory.mkdirs();
        }

        if (langDirectory != null) {
            File[] files = langDirectory.listFiles(fx -> !fx.isDirectory() && FilenameUtils.getExtension(fx.getName()).equals("json"));

            for (File f : files) {
                Lang lang = new Lang(FilenameUtils.removeExtension(f.getName()).replace(" ", ""));
                loadedLangs.add(lang);
            }
        }
    }

    public void create(String langName) {
        if (!langDirectory.exists()) {
            langDirectory.mkdirs();
        }

        if (langDirectory != null) {
            File[] files = langDirectory.listFiles(fx -> !fx.isDirectory() && FilenameUtils.getExtension(fx.getName()).equals("json"));

            for (File f : files) {
                Lang lang = new Lang(FilenameUtils.removeExtension(f.getName()).replace(" ", ""));
                loadedLangs.add(lang);
            }
        }

        for (Module module : Client.instance.featureManager.getModuleList()) {
            module.clear();
        }
    }

    public boolean loadLang(String langName) {
        if (langName == null) {
            return false;
        } else {
            Lang lang = this.findLang(langName);
            if (lang == null) {
                return false;
            } else {
                try {
                    FileReader reader = new FileReader(lang.getFile());
                    JsonParser parser = new JsonParser();
                    JsonObject object = (JsonObject)parser.parse(reader);
                    lang.load(object);
                    return true;
                } catch (FileNotFoundException var6) {
                    return false;
                }
            }
        }
    }

    public boolean saveLang(String langName) {
        if (langName == null) {
            return false;
        } else {
            Lang lang;
            if ((lang = this.findLang(langName)) == null) {
                Lang newLang = lang = new Lang(langName);
                this.getContents().add(newLang);
            }

            String contentPrettyPrint = new GsonBuilder().setPrettyPrinting().create().toJson(lang.save());

            try {
                FileWriter writer = new FileWriter(lang.getFile());
                writer.write(contentPrettyPrint);
                writer.close();
                return true;
            } catch (IOException var5) {
                return false;
            }
        }
    }

    public Lang findLang(String langName) {
        if (langName == null) {
            return null;
        } else {
            for (Lang lang : this.getContents()) {
                if (lang.getName().equalsIgnoreCase(langName)) {
                    return lang;
                }
            }

            return new File(langDirectory, langName + ".json").exists() ? new Lang(langName) : null;
        }
    }

    public boolean deleteLang(String langName) {
        if (langName == null) {
            return false;
        } else {
            Lang lang;
            if ((lang = this.findLang(langName)) == null) {
                return false;
            } else {
                File f = lang.getFile();
                this.getContents().remove(lang);
                return f.exists() && f.delete();
            }
        }
    }
}
