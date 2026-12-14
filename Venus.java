import java.net.URI;
import java.net.http.*;
import java.util.Scanner;
public class Venus {
    HttpClient client = HttpClient.newHttpClient();
    String ask(String msg) throws Exception {
        String history = Database.lastMessages(10);
        Database.save(msg);
        String sys = "You are Venus, a desktop assistant created by Mathely. Answer in short and simple words. "
            + "When user wants an action or task, reply with ONLY ONE LINE in format: TOOL: tool_name | argument. "
            + "Tools: "
            + "open_app | app_name (opens Mac app) "
            + "close_app | app_name (closes Mac app) "
            + "open_url | url (opens website in browser) "
            + "create_file | path or path|content (creates file) "
            + "delete_file | path (deletes file) "
            + "read_file | path (reads file content) "
            + "say | text (speaks text out loud) "
            + "cmd | command (runs shell command) "
            + "draft_mail | email address | subject | body (opens a prefilled Gmail draft for the user to send) "
            + "Examples: "
            + "User: open brave -> TOOL: open_app | Brave "
            + "User: close brave -> TOOL: close_app | Brave "
            + "User: say hello -> TOOL: say | hello "
            + "User: say i am ok -> TOOL: say | I am ok "
            + "User: open youtube -> TOOL: open_url | https://youtube.com "
            + "User: open settings -> TOOL: open_app | System Settings "
            + "User: create file test.txt -> TOOL: create_file | Desktop/test.txt "
            + "For an email request, use only draft_mail. Copy the recipient address exactly, write a subject and body, and include all requested details. "
            + "If the address is missing, ask for it. The draft_mail body may contain paragraph breaks. "
            + "User: Draft an email to teacher@example.com asking for an extension until Friday -> TOOL: draft_mail | teacher@example.com | Assignment extension | Dear Professor, could I please have an extension until Friday? "
            + "When the user asks you to remember a fact, reply with one line in the format REMEMBER: fact. "
            + "For normal conversation, reply in 1-2 friendly sentences without any TOOL format. "
            + "\nSaved facts:\n" + Database.memories()
            + "\nUse saved facts when the user asks about them.\n"
            + "Old chat: " + history;
        String json = "{\"model\":\"qwen2.5-coder:7b\",\"system\":\"" + escape(sys)
            + "\",\"prompt\":\"" + escape(msg) + "\",\"stream\":false}";
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:11434/api/generate"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();
        String key = "\"response\":\"";
        int s = body.indexOf(key);
        int e = s >= 0 ? body.indexOf("\",\"done\"", s + key.length()) : -1;
        if (e < 0) return "Ollama error: " + body;
        return body.substring(s + key.length(), e).replace("\\n", "\n").replace("\\\"", "\"").trim();
    }
    static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
            .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        Venus bot = new Venus();
        Database.init();
        while (true) {
            System.out.print("You: ");
            if (!sc.hasNextLine()) break;
            String msg = sc.nextLine();
            if (msg.equalsIgnoreCase("bye") || msg.equalsIgnoreCase("exit")) break;
            String reply = bot.ask(msg);
            String r = reply.toLowerCase();
            if (r.startsWith("remember:")) {
                String fact = reply.substring(reply.indexOf(':') + 1).trim().split("\n", 2)[0];
                boolean saved = !fact.isBlank() && Database.remember(fact);
                System.out.println("Venus: " + (saved ? "I will remember that: " + fact : "I couldn't save that memory."));
            } else if (r.startsWith("tool") && reply.contains(":")) {
                String clean = reply.substring(reply.indexOf(":") + 1).trim();
                String[] parts = clean.split("\\|", 2);
                System.out.println("Venus: " + Tools.run(parts[0].trim(), parts.length > 1 ? parts[1].trim() : ""));
            } else {
                System.out.println("Venus: " + reply.replace("normal_chat |", "").trim());
            }
        }
    }
}
