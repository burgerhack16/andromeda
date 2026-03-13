package base.client.files.impl;

import base.client.Client;
import base.client.files.FileManager;
import base.client.friend.Friend;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class FriendConfig extends FileManager.CustomFile {
    public FriendConfig(String name, boolean loadOnStart) {
        super(name, loadOnStart);
    }

    @Override
    public void loadFile() throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(this.getFile()));
        Client.instance.friendManager.getFriends().clear();

        String line;
        while ((line = br.readLine()) != null) {
            String curLine = line.trim();
            String name = curLine.split(":")[0];
            Client.instance.friendManager.addFriend(name);
        }

        br.close();
    }

    @Override
    public void saveFile() throws IOException {
        PrintWriter out = new PrintWriter(new FileWriter(this.getFile()));

        for (Friend friend : Client.instance.friendManager.getFriends()) {
            out.write(friend.getName().replace(" ", ""));
            out.write("\r\n");
        }

        out.close();
    }
}
