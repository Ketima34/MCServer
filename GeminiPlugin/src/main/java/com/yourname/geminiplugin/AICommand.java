package com.yourname.geminiplugin;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import com.google.gson.*;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class AICommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final String apiKey;

    public AICommand(JavaPlugin plugin, String apiKey) {
        this.plugin = plugin;
        this.apiKey = apiKey;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("Usage: /ai <message>");
            return true;
        }

        String prompt = String.join(" ", args);
        player.sendMessage("§7[AI] Thinking...");

        // 🔥 Run async (IMPORTANT)
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

            try {
                String response = callGemini(prompt);

                // Send back to main thread
                Bukkit.getScheduler().runTask(plugin, () -> {
                    player.sendMessage("§a[AI] " + response);
                });

            } catch (Exception e) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    player.sendMessage("§c[AI] Error: " + e.getMessage());
                });
                e.printStackTrace();
            }
        });

        return true;
    }

    private String callGemini(String prompt) throws Exception {

    String endpoint =
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key="
    + apiKey;

    URL url = new URL(endpoint);
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();

    conn.setRequestMethod("POST");
    conn.setRequestProperty("Content-Type", "application/json");
    conn.setDoOutput(true);

    String safePrompt = prompt.replace("\\", "\\\\").replace("\"", "\\\"");

    String jsonInput =
            "{"
          + "\"contents\":[{"
          + "\"parts\":[{"
          + "\"text\":\"" + safePrompt + "\""
          + "}]"
          + "}]"
          + "}";

    try (OutputStream os = conn.getOutputStream()) {
        os.write(jsonInput.getBytes());
    }

    int code = conn.getResponseCode();
    plugin.getLogger().info("Gemini HTTP Code: " + code);

    Scanner scanner = (code >= 200 && code < 300)
            ? new Scanner(conn.getInputStream())
            : new Scanner(conn.getErrorStream());

    StringBuilder response = new StringBuilder();
    while (scanner.hasNext()) {
        response.append(scanner.nextLine());
    }
    scanner.close();
    plugin.getLogger().info("Gemini raw: " + response.toString());
    return extractText(response.toString());
}

  private String extractText(String json) {
    try {
        JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();
        
        // Navigate the JSON: candidates[0] -> content -> parts[0] -> text
        JsonArray candidates = jsonObject.getAsJsonArray("candidates");
        if (candidates != null && candidates.size() > 0) {
            JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
            JsonObject content = firstCandidate.getAsJsonObject("content");
            JsonArray parts = content.getAsJsonArray("parts");
            
            if (parts != null && parts.size() > 0) {
                return parts.get(0).getAsJsonObject().get("text").getAsString();
            }
        }
    } catch (Exception e) {
        plugin.getLogger().warning("Failed to parse Gemini JSON: " + e.getMessage());
    }
    return "§c[Error] Could not parse AI response.";
}

}