package base.client.files;

import base.client.files.impl.FriendConfig;
import base.client.files.impl.MacroConfig;
import base.client.files.impl.MainConfig;
import base.client.files.impl.StaffListConfig;
import java.io.File;
import java.util.ArrayList;

public class FileManager {
    public static File directory = new File("Andromeda");
    public static ArrayList<FileManager.CustomFile> files = new ArrayList<>();

    public FileManager() {
        files.add(new MainConfig("MainConfig", true));
        files.add(new FriendConfig("FriendConfig", true));
        files.add(new MacroConfig("MacroConfig", true));
        files.add(new StaffListConfig("StaffListConfig", true));
    }

    public void loadFiles() {
        for (FileManager.CustomFile file : files) {
            try {
                if (file.loadOnStart()) {
                    file.loadFile();
                }
            } catch (Exception var4) {
                var4.printStackTrace();
            }
        }
    }

    public void saveFiles() {
        for (FileManager.CustomFile f : files) {
            try {
                f.saveFile();
            } catch (Exception var4) {
            }
        }
    }

    public FileManager.CustomFile getFile(Class<?> clazz) {
        for (FileManager.CustomFile file : files) {
            if (file.getClass() == clazz) {
                return file;
            }
        }

        return null;
    }

    public abstract static class CustomFile {
        private final File file;
        private final String name;
        private final boolean load;

        public CustomFile(String name, boolean loadOnStart) {
            this.name = name;
            this.load = loadOnStart;
            this.file = new File(FileManager.directory, name + ".json");
            if (!this.file.exists()) {
                try {
                    this.saveFile();
                } catch (Exception var4) {
                }
            }
        }

        public final File getFile() {
            return this.file;
        }

        private boolean loadOnStart() {
            return this.load;
        }

        public final String getName() {
            return this.name;
        }

        public abstract void loadFile() throws Exception;

        public abstract void saveFile() throws Exception;
    }
}
