package com.yourname.geminiplugin;

import org.bukkit.plugin.java.JavaPlugin;

public class GeminiPlugin extends JavaPlugin {

    private String geminiApiKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        geminiApiKey = getConfig().getString("gemini-api-key", "YOUR_KEY_HERE");

        // ✅ No args — matches the actual constructor
        getServer().getPluginManager().registerEvents(new GeminiListener(), this);

        if (getCommand("ai") == null) {
            getLogger().severe("Command 'ai' not found in plugin.yml!");
        } else {
            getCommand("ai").setExecutor(new AICommand(this, geminiApiKey));
        }

        getLogger().info("GeminiPlugin enabled!");
    }
}