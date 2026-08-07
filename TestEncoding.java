public class TestEncoding {
    public static void main(String[] args) {
        String str = "动态预判：根据目标当前的移动速度和方向，提前瞄准其下一步的位置。";
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c >= '0' && c <= '9') {
                System.out.println("Digit found: " + c + " at "+i);
            }
        }
        System.out.println(str);
    }
}
