package zomrat.clientother.management;

import zomrat.clientmisc.enums.ChatColors;

import java.awt.*;
import java.io.File;

public class FriendManager extends PlayerFileManager {
    public FriendManager() {
        super(new File("./config/Zomrat/", "friends.txt"), new Color(ChatColors.DARK_GREEN.toAwtColor()));
    }
}
