package me.happy.warden.spigot;

import lombok.Getter;
import me.happy.warden.commons.WardenHook;
import me.happy.warden.spigot.chat.ChatListener;
import me.happy.warden.spigot.chat.ChatManager;
import me.happy.warden.spigot.commands.chat.ClearChatCommand;
import me.happy.warden.spigot.commands.chat.MuteChatCommand;
import me.happy.warden.spigot.commands.punishments.*;
import me.happy.warden.spigot.commands.staff.*;
import me.happy.warden.spigot.config.MessageConfig;
import me.happy.warden.spigot.config.WebhookConfig;
import me.happy.warden.spigot.listener.ProfileListener;
import me.happy.warden.spigot.listener.PunishmentListener;
import me.happy.warden.spigot.packet.PunishmentExecutePacket;
import me.happy.warden.spigot.packet.PunishmentSyncPacket;
import me.happy.warden.spigot.packet.StaffCustomMessagePacket;
import me.happy.warden.spigot.util.config.ConfigManager;
import me.happy.warden.spigot.util.conversation.ConversationManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.enforcedpvp.commons.CommonsPlugin;
import org.enforcedpvp.commons.database.redis.JedisManager;
import org.enforcedpvp.commons.utils.CC;
import org.enforcedpvp.commons.utils.StringUtil;

import java.util.Arrays;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

@Getter
public class Warden extends JavaPlugin {

    private ConfigManager configManager;
    private ChatManager chatManager;
    private ConversationManager conversationManager;

    @Override
    public void onEnable() {
        new WardenHook().init(getLogger());
        this.configManager = new ConfigManager();
        this.chatManager = new ChatManager();
        this.conversationManager = new ConversationManager(this);

        this.configManager.load(MessageConfig.class, null);
        this.configManager.load(WebhookConfig.class, null);

        JedisManager.registerPacket(new PunishmentExecutePacket());
        JedisManager.registerPacket(new PunishmentSyncPacket());
        JedisManager.registerPacket(new StaffCustomMessagePacket());

        getServer().getPluginManager().registerEvents(new ProfileListener(), this);
        getServer().getPluginManager().registerEvents(new PunishmentListener(), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        registerCommands();

        getLogger().addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                if (record.getLevel() == Level.SEVERE) {
                    Bukkit.broadcast(CC.RedB + "[Severe] " + record.getMessage(), "warden.staff");
                }

                if (record.getLevel() == Level.WARNING) {
                    Bukkit.broadcast(CC.Gold + "[Warning] " + record.getMessage(), "warden.staff");
                }

                if (record.getLevel() == Level.INFO) {
                    Bukkit.broadcast(CC.Aqua + "[Info] " + record.getMessage(), "warden.staff");
                }
            }

            @Override
            public void flush() {

            }

            @Override
            protected void reportError(String msg, Exception ex, int code) {
                super.reportError(msg, ex, code);

                if (ex != null) {
                    Bukkit.broadcast(CC.RedB + "[Severe] An exception has been thrown: " + ex.getMessage() + " (Code=" + code + ")", "warden.staff");
                }
            }

            @Override
            public void close() throws SecurityException {

            }
        });
    }

    @Override
    public void onDisable() {
    }

    private void registerCommands() {
        Arrays.asList(
                new BanCommand(), new UnBanCommand(),
                new BlacklistCommand(), new UnBlacklistCommand(),
                new MuteCommand(), new UnMuteCommand(),
                new WarnCommand(),
                new KickCommand(),
                new ClearChatCommand(),
                new MuteChatCommand(),
                new AltsCommand(),
                new ExemptionCommand(),
                new CheckCommand(),
                new StaffHistoryCommand(),
                new StaffRollBackCommand(),
                new LookupCommand(),
                new WipePunishmentsCommand(),
                new TestCommand()
        ).forEach(command -> CommonsPlugin.getInstance().getCommandManager().registerCommand(command));
    }

    public static String prefix(String string, Object... arguments) {
        return CC.translate(MessageConfig.PREFIX + "&8⤖ &c" + StringUtil.colorFormat(string, arguments));
    }
}
