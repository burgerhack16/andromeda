package base.client.lang;

import base.client.Client;
import base.client.managers.LangManager;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.util.Map.Entry;

public class Lang implements LangUpdater {
    private final String name;
    private final File file;

    public Lang(String name) {
        this.name = name;
        this.file = new File(LangManager.langDirectory, name + ".json");
        if (!this.file.exists()) {
            try {
                this.file.createNewFile();
            } catch (Exception var3) {
            }
        }
    }

    public File getFile() {
        return this.file;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public JsonObject save() {
        JsonObject jsonObject = new JsonObject();

        for (Entry<String, String> entry : Client.langmap.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            jsonObject.addProperty(key, value);
        }

        return jsonObject;
    }

    @Override
    public void load(JsonObject object) {
        if (object == null) {
            throw new IllegalArgumentException("JsonObject cannot be null");
        } else {
            Client.langmap.clear();

            for (Entry<String, JsonElement> entry : object.entrySet()) {
                String key = entry.getKey();
                JsonElement jsonElement = entry.getValue();
                if (!jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString()) {
                    throw new IllegalArgumentException("Value for key '" + key + "' is not a string");
                }

                String value = jsonElement.getAsString();
                Client.langmap.put(key, value);
            }
        }
    }
}
