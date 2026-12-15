import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.*;

public class JarBuilder {

    public static void vytvorJar() {
        File projectDir = new File(".");
        File extDir = new File(projectDir, "rumor");
        if (!extDir.exists()) {
            extDir.mkdir();
        }
        File jarFile = new File(extDir, "rumor.jar");

        // 1. Nájdenie iba tvojich .java súborov (ignoruje JarBuilder.java a __SHELL*.java)
        File[] javaFiles = projectDir.listFiles((dir, name) -> 
            name.endsWith(".java") && 
            !name.equals("JarBuilder.java") && 
            !name.startsWith("__SHELL")
        );

        if (javaFiles == null || javaFiles.length == 0) {
            System.out.println("Nenašli sa žiadne .java súbory!");
            return;
        }

        // 2. Cesta ku knižnici NetLogo 7.0.4
        String netlogoJar = "C:\\Program Files\\NetLogo 7.0.4\\app\\netlogo-7.0.4.jar";
        String classPath = System.getProperty("java.class.path") + File.pathSeparator + netlogoJar;

        // 3. Kompilácia presne pre Javu 17 (--release 17)
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        List<String> args = new ArrayList<>();
        args.add("--release");
        args.add("17");
        args.add("-cp");
        args.add(classPath);

        for (File f : javaFiles) {
            args.add(f.getName());
        }

        int result = compiler.run(null, null, null, args.toArray(new String[0]));
        if (result != 0) {
            System.err.println("Chyba pri kompilácii pre Javu 17!");
            return;
        }

        // 4. Zabalenie skompilovaných .class súborov do rumor.jar (tiež bez __SHELL)
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().putValue("Extension-Name", "rumor");
        manifest.getMainAttributes().putValue("Class-Manager", "RumorExtension");

        try (JarOutputStream jos = new JarOutputStream(new FileOutputStream(jarFile), manifest)) {
            File[] classFiles = projectDir.listFiles((dir, name) -> 
                name.endsWith(".class") && 
                !name.equals("JarBuilder.class") && 
                !name.startsWith("__SHELL")
            );

            for (File file : classFiles) {
                JarEntry entry = new JarEntry(file.getName());
                entry.setTime(file.lastModified());
                jos.putNextEntry(entry);

                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        jos.write(buffer, 0, bytesRead);
                    }
                }
                jos.closeEntry();
            }

            System.out.println("HOTOVO! Rozšírenie skompilované pre Javu 17 a uložené tu:");
            System.out.println(jarFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
