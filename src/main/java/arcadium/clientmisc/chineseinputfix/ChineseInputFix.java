package arcadium.clientmisc.chineseinputfix;

import org.lwjgl.input.Keyboard;

public class ChineseInputFix {
    
    /**
     * 判断当前键盘事件是否为有效字符输入（解决原版丢弃 IME 组合键/宽字符合成输入的问题）
     * 
     * @param c 当前事件字符
     * @param k 当前事件键码
     * @return 如果是有效字符或普通按键按下则返回 true
     */
    public static boolean isCharacterInputEvent(char c, int k) {
        return Keyboard.getEventKeyState() || (k == 0 && Character.isDefined(c));
    }
}
