package zomrat.clientother.management;

import zomrat.clientmisc.enums.ChatColors;

import java.awt.*;
import java.io.File;

public class TargetManager extends PlayerFileManager {
    public TargetManager() {
        super(new File("./config/Zomrat/", "enemies.txt"), new Color(ChatColors.DARK_RED.toAwtColor()));
    }
}
