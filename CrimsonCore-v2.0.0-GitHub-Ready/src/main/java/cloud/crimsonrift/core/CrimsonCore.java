package cloud.crimsonrift.core;

import cloud.crimsonrift.core.command.CoreCommand;
import cloud.crimsonrift.core.command.CoreTabCompleter;
import cloud.crimsonrift.core.db.DatabaseManager;
import cloud.crimsonrift.core.listener.LobbyListener;
import cloud.crimsonrift.core.listener.RankListener;
import cloud.crimsonrift.core.manager.AutomationManager;
import cloud.crimsonrift.core.manager.LobbyManager;
import cloud.crimsonrift.core.manager.RankManager;
import cloud.crimsonrift.core.manager.RedeemPoller;
import org.bukkit.plugin.java.JavaPlugin;

public final class CrimsonCore extends JavaPlugin {
    private DatabaseManager databaseManager;
    private RankManager rankManager;
    private LobbyManager lobbyManager;
    private AutomationManager automationManager;
    private RedeemPoller redeemPoller;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        databaseManager = new DatabaseManager(this);
        rankManager = new RankManager(this);
        lobbyManager = new LobbyManager(this);
        automationManager = new AutomationManager(this);
        redeemPoller = new RedeemPoller(this);

        getServer().getPluginManager().registerEvents(new LobbyListener(this), this);
        getServer().getPluginManager().registerEvents(new RankListener(this), this);

        var exec = new CoreCommand(this);
        var tab = new CoreTabCompleter(this);
        for (String name : new String[]{"core", "selector", "rank", "clearlag", "announce"}) {
            var cmd = getCommand(name);
            if (cmd != null) { cmd.setExecutor(exec); cmd.setTabCompleter(tab); }
        }

        automationManager.startAll();
        redeemPoller.start();
        getLogger().info("CrimsonCore v2.0.0 enabled! (SQLite + Temp Ranks + Lobby + Automation)");
    }

    @Override
    public void onDisable() {
        if (rankManager != null) rankManager.stopExpiryTask();
        if (automationManager != null) automationManager.stopAll();
        if (redeemPoller != null) redeemPoller.stop();
        if (databaseManager != null) databaseManager.close();
        getLogger().info("CrimsonCore v2.0.0 disabled.");
    }

    public DatabaseManager db() { return databaseManager; }
    public RankManager ranks() { return rankManager; }
    public LobbyManager lobby() { return lobbyManager; }
    public AutomationManager automation() { return automationManager; }
    public RedeemPoller redeemPoller() { return redeemPoller; }
    public String prefix() { return getConfig().getString("prefix", "&#FF1E42&l✦ ᴄʀɪᴍꜱᴏɴᴄᴏʀᴇ &#A0A0B0» &r"); }
}
