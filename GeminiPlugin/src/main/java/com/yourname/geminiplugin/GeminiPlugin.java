package com.yourname.geminiplugin;

import org.bukkit.plugin.java.JavaPlugin;

public class GeminiPlugin extends JavaPlugin {

    private String geminiApiKey;

   @Override
public void onEnable() {
    saveDefaultConfig();
    geminiApiKey = getConfig().getString("gemini-api-key", "YOUR_KEY_HERE");

    getServer().getPluginManager().registerEvents(new GeminiListener(this, geminiApiKey), this);

    if (getCommand("ai") == null) {
        getLogger().severe("Command 'ai' not found in plugin.yml!");
    } else {
        getCommand("ai").setExecutor(new AICommand());
    }

    getLogger().info("GeminiPlugin enabled!");
}
}