import java.io.File;
import java.nio.file.Files;
import static java.net.URLEncoder.encode;
import static java.nio.charset.StandardCharsets.UTF_8;
public class Tools {
    public static String run(String name, String arg) {
        try {
            switch (name) {
                case "open_url":
                    return openUrl(arg);
                case "open_app":
                    return openApp(arg);
                case "close_app":
                    return closeApp(arg);
                case "create_file":
                    return createFile(arg);
                case "delete_file":
                    return deleteFile(arg);
                case "read_file":
                    return readFile(arg);
                case "say":
                    return sayText(arg);
                case "cmd":
                    return runCmd(arg);
                case "draft_mail":
                    String[] mail = arg.split("\\|", 3);
                    if (mail.length < 3 || !mail[0].trim().matches("[^\\s@,;<>]+@[^\\s@,;<>]+\\.[^\\s@,;<>]+")) return "Please provide one recipient email address, a subject, and a message.";
                    String compose = "https://mail.google.com/mail/?view=cm&fs=1&to=" + encode(mail[0].trim(), UTF_8)
                        + "&su=" + encode(mail[1].trim(), UTF_8) + "&body=" + encode(mail[2].trim(), UTF_8);
                    Process browser = new ProcessBuilder("open", compose).start();
                    return browser.waitFor() == 0 ? "Gmail draft opened." : "Could not open Gmail.";
                default:
                    return "Tool not found: " + name;
            }
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
    static String openUrl(String url) throws Exception {
        if (!url.startsWith("http")) {
            url = "https://" + url;
        }
        new ProcessBuilder("open", url).start();
        return "Opened " + url;
    }
    static String openApp(String app) throws Exception {
        Process p = new ProcessBuilder("open", "-a", app).start();
        if (p.waitFor() != 0) {
            new ProcessBuilder("open", "-a", app + " Browser").start();
        }
        return "Opened " + app;
    }
    static String closeApp(String app) throws Exception {
        new ProcessBuilder("pkill", "-f", "-i", app).start();
        return "Closed " + app;
    }
    static String createFile(String path) throws Exception {
        File file = new File(path);
        file.createNewFile();
        return "Created " + file.getName();
    }

    static String deleteFile(String path) throws Exception {
        File file = new File(path);
        if (file.delete()) {
            return "Deleted " + file.getName();
        }
        return "File not found";
    }

    static String readFile(String path) throws Exception {
        File file = new File(path);
        if (file.exists()) {
            return Files.readString(file.toPath());
        }
        return "File not found";
    }

    static String sayText(String text) throws Exception {
        new ProcessBuilder("say", text).start();
        return "Speaking: " + text;
    }
    static String runCmd(String cmd) throws Exception {
        Process p = new ProcessBuilder("zsh", "-c", cmd).start();
        return new String(p.getInputStream().readAllBytes()).trim();
    }
}
//okokok
