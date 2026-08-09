package arcadium.clientother.management;

import arcadium.clientmisc.enums.ChatColors;

import java.awt.*;
import java.io.File;

public class TargetManager extends PlayerFileManager {
    public TargetManager() {
        super(new File("./config/Arcadium/", "enemies.txt"), new Color(ChatColors.DARK_RED.toAwtColor()));
    }
}
