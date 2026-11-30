package zomrat.clientvisual.ui.accountmanager.utils;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.net.URI;

/*
 * This file is derived from https://github.com/ksyzov/AccountManager.
 * Originally licensed under the GNU LGPL.
 *
 * This modified version is licensed under the GNU GPL v3.
 */
public class SystemUtils {
    public static void openWebLink(URI url) {
        // Browser launches are disabled in offline builds.
    }

    public static void setClipboard(String text) {
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        } catch (Exception exception) {
            //
        }
    }
}
