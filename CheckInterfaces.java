import java.net.URL;
import java.net.URLClassLoader;
import java.io.File;

public class CheckInterfaces {
    public static void main(String[] args) throws Exception {
        File jarFile = new File("build/libs/Arcadium.jar");
        URLClassLoader loader = new URLClassLoader(new URL[]{jarFile.toURI().toURL()});
        Class<?> clazz = loader.loadClass("arcadium.init.FMLLoadingPlugin");
        System.out.println("Class: " + clazz.getName());
        Class<?>[] interfaces = clazz.getInterfaces();
        System.out.println("Interfaces length: " + interfaces.length);
        for (Class<?> i : interfaces) {
            System.out.println("- " + i.getName());
        }
    }
}
