package base;

import base.client.Client;
import java.io.IOException;
import net.fabricmc.api.ModInitializer;

public class Andromeda implements ModInitializer {
    public Andromeda() {
    }

    public void onInitialize() {
        try {
            Client.instance.load();
        } catch (IOException var2) {
            throw new RuntimeException(var2);
        }
    }
}
