package base.client.files.impl;

import base.client.feature.impl.info.StaffDetector;
import base.client.files.FileManager;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class StaffListConfig extends FileManager.CustomFile {
    public StaffListConfig(String name, boolean loadOnStart) {
        super(name, loadOnStart);
    }

    @Override
    public void loadFile() throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(this.getFile()));
        StaffDetector.stafflist.clear();

        String line;
        while ((line = br.readLine()) != null) {
            String curLine = line.trim();
            String name = curLine.split(":")[0];
            StaffDetector.stafflist.add(name);
        }

        br.close();
    }

    @Override
    public void saveFile() throws IOException {
        PrintWriter out = new PrintWriter(new FileWriter(this.getFile()));

        for (String staff : StaffDetector.stafflist) {
            out.write(staff.replace(" ", ""));
            out.write("\r\n");
        }

        out.close();
    }
}
