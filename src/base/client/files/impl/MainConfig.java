package base.client.files.impl;

import base.client.Client;
import base.client.files.FileManager;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStreamReader;

public class MainConfig extends FileManager.CustomFile {
    public MainConfig(String name, boolean loadOnStart) {
        super(name, loadOnStart);
    }

    @Override
    public void loadFile() {
        try {
            FileInputStream fileInputStream = new FileInputStream(this.getFile().getAbsolutePath());
            DataInputStream in = new DataInputStream(fileInputStream);
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            String line = br.readLine();
            if (line == null) {
                return;
            }

            Client.instance.configname = line.trim();
            Client.instance.configManager.loadConfig(Client.instance.configname);
            line = br.readLine();
            if (line == null) {
                return;
            }

            Client.instance.langname = line.trim();
            Client.instance.langManager.loadLang(Client.instance.langname);
            br.close();
        } catch (Exception var5) {
            var5.printStackTrace();
        }
    }

    @Override
    public void saveFile() {
        try {
            BufferedWriter out = new BufferedWriter(new FileWriter(this.getFile()));
            out.write(Client.instance.configname);
            out.write("\r\n");
            out.write(Client.instance.langname);
            out.write("\r\n");
            out.write(Client.clientName);
            out.write("\r\n");
            out.close();
        } catch (Exception var2) {
        }
    }
}
