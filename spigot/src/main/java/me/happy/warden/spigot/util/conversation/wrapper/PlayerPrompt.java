package me.happy.warden.spigot.util.conversation.wrapper;

import me.happy.warden.spigot.util.TwoArgumentFunction;
import org.bukkit.Bukkit;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Player;
import org.enforcedpvp.commons.utils.CC;

import java.util.function.Function;

public class PlayerPrompt extends StringPrompt {

    private final Function<ConversationContext, String> titleFunction;
    private final TwoArgumentFunction<ConversationContext, Player, Prompt> function;

    public PlayerPrompt(Function<ConversationContext, String> titleFunction, TwoArgumentFunction<ConversationContext, Player, Prompt> function) {
        this.titleFunction = titleFunction;
        this.function = function;
    }

    @Override
    public String getPromptText(ConversationContext conversationContext) {
        return titleFunction.apply(conversationContext);
    }

    @Override
    public Prompt acceptInput(ConversationContext conversationContext, String s) {
        Player player = Bukkit.getPlayer(s);

        if (player == null) {
            conversationContext.getForWhom().sendRawMessage(CC.translate("&cThe player '" + s + "' is not online."));
            return new PlayerPrompt(titleFunction, function);
        }

        return function.apply(conversationContext, player);
    }
}