package arcadium.clientother.management;

import arcadium.clientmisc.enums.ChatColors;

import java.awt.*;
import java.io.File;

public class FriendManager extends PlayerFileManager {
    public FriendManager() {
        super(new File("./config/Arcadium/", "friends.txt"), new Color(ChatColors.DARK_GREEN.toAwtColor()));
    }
}
