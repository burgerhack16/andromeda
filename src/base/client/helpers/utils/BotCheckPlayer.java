package base.client.helpers.utils;

import com.mojang.authlib.GameProfile;

public class BotCheckPlayer {
    public GameProfile profile = null;
    public long RequiredMs = 0L;

    public long getRequiredMs() {
        return this.RequiredMs;
    }

    public void setRequiredMs(long requiredMs) {
        this.RequiredMs = requiredMs;
    }

    public BotCheckPlayer(GameProfile packet2, long requiredMs2) {
        this.profile = packet2;
        this.RequiredMs = requiredMs2;
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public void setProfile(GameProfile profile) {
        this.profile = profile;
    }
}
