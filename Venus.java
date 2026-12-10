import java.net.URI;
import java.net.http.*;
import java.util.Scanner;
public class Venus {
    HttpClient client = HttpClient.newHttpClient();
    String ask(String msg) throws Exception {
        String history = Database.lastMessages(10).replace("\\", "\\\\").replace("\"", "\\\"");
        Database.save(msg);
        
        String sys = "You are Venus, a desktop assistant created by Mathely. Answer in short and simple words. "
            + "When user wants an action or task, reply with ONLY ONE LINE in format: TOOL: tool_name | argument. "
            + "Identity facts: assistant = Venus, human user = Mathely, creator = Mathely. "
            + "For 'Who are you?' or 'Who r u?', reply 'I am Venus, your desktop assistant.' "
            + "For 'Who am I?', reply 'You are Mathely.' "
            + "For 'Who made you?', reply 'Mathely created me.' "
            + "For actions, give the tool instruction instead of saying 'I will do it'. "
            + "For normal conversation, give short, clear answers in friendly Hinglish unless asked otherwise. "
            + "Tools: "
            + "open_app | app_name (opens Mac app) "
            + "close_app | app_name (closes Mac app) "
            + "open_url | url (opens website in browser) "
            + "create_file | path or path|content (creates file) "
            + "delete_file | path (deletes file) "
            + "read_file | path (reads file content) "
            + "write_file | path|content (writes content, replacing old text) "
            + "say | text (speaks text out loud) "
            + "cmd | command (runs shell command) "
            + "Examples: "
            + "User: open brave -> TOOL: open_app | Brave "
            + "User: close brave -> TOOL: close_app | Brave "
            + "User: say hello -> TOOL: say | hello "
            + "User: say i am ok -> TOOL: say | I am ok "
            + "User: open youtube -> TOOL: open_url | https://youtube.com "
            + "User: open settings -> TOOL: open_app | System Settings "
            + "User: create file test.txt -> TOOL: create_file | Desktop/test.txt "
            + "User: write hello in test.txt at desktop -> TOOL: write_file | Desktop/test.txt|hello "
            + "For normal conversation, reply in 1-2 friendly sentences without any TOOL format. "
            + "Old chat: " + history;
        String json = "{\"model\":\"qwen3:latest\"," + "\"system\":\"" + sys + "\"," + "\"prompt\":"
            + "\"" + msg.replace("\\", "\\\\").replace("\"", "\\\"") + "\",\"stream\":false,\"think\":false}";
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:11434/api/generate"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();
        String key = "\"response\":\"";
        int s = body.indexOf(key) + key.length();
        int e = body.indexOf("\",\"done\"", s);
        return body.substring(s, e).replace("\\n", "\n").trim();
    }
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        Venus bot = new Venus();
        Database.init();
        if (args.length == 1 && args[0].equals("--chat")) {
            if (sc.hasNextLine()) {
                try {
                    String reply = bot.ask(sc.nextLine());
                    System.out.println(reply.toLowerCase().startsWith("tool:")
                        ? "Desktop actions are available in the Venus terminal."
                        : reply);
                } catch (Exception ex) {
                    System.err.println("Could not get a reply from Ollama. Check that it is running and qwen3:latest is installed.");
                    System.exit(1);
                }
            }
            return;
        }
        System.out.println("\n\u001B[1;36m=== V E N U S ===\u001B[0m");
        while (true) {
            System.out.print("\u001B[1mYou:\u001B[0m ");
            String msg = sc.nextLine();
            // if (msg.equalsIgnoreCase("bye")) break;
            if (msg.startsWith("bye")) break;
            if (msg.startsWith("read file ")) {
            String path = msg.substring(10).trim();
            Database.save(msg);
            
            System.out.println(
                "\u001B[1;35mVenus:\u001B[0m " + Tools.run("read_file", path)
            );
            continue;
            }

            String reply;
            try {
                reply = bot.ask(msg);
            } catch (Exception ex) {
                System.out.println("\u001B[1;35mVenus:\u001B[0m Oops, kuch problem aayi: " + ex.getMessage());
                continue;
            }
            String r = reply.toLowerCase();
            if (r.startsWith("tool") && reply.contains(":")) {
                String clean = reply.substring(reply.indexOf(":") + 1).trim();
                String[] parts = clean.split("\\|", 2);
                System.out.println("\u001B[1;35mVenus:\u001B[0m " + Tools.run(parts[0].trim(), parts.length > 1 ? parts[1].trim() : ""));
            } else {
                System.out.println("\u001B[1;35mVenus:\u001B[0m " + reply.replace("normal_chat |", "").trim());
            }
        }
    }
}
