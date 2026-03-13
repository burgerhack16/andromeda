package base.client.managers;

import base.client.friend.Friend;
import java.util.ArrayList;
import java.util.List;

public class FriendManager {
    private final List<Friend> friends = new ArrayList<>();

    public FriendManager() {
    }

    public void addFriend(Friend friend) {
        this.friends.add(friend);
    }

    public void addFriend(String name) {
        this.friends.add(new Friend(name));
    }

    public boolean isFriend(String friend) {
        return this.friends.stream().anyMatch(isFriend -> isFriend.getName().equals(friend));
    }

    public void removeFriend(String name) {
        this.friends.removeIf(friend -> friend.getName().equalsIgnoreCase(name));
    }

    public List<Friend> getFriends() {
        return this.friends;
    }

    public Friend getFriend(String friend) {
        return this.friends.stream().filter(isFriend -> isFriend.getName().equals(friend)).findFirst().get();
    }
}
