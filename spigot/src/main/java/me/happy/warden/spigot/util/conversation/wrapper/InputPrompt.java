package me.happy.warden.spigot.util.conversation.wrapper;

import me.happy.warden.spigot.util.TwoArgumentFunction;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;

import java.util.function.Function;

public class InputPrompt extends StringPrompt {

    private final Function<ConversationContext, String> titleFunction;
    private final TwoArgumentFunction<ConversationContext, String, Prompt> function;

    public InputPrompt(Function<ConversationContext, String> titleFunction, TwoArgumentFunction<ConversationContext, String, Prompt> function) {
        this.titleFunction = titleFunction;
        this.function = function;
    }

    @Override
    public String getPromptText(ConversationContext conversationContext) {
        return titleFunction.apply(conversationContext);
    }

    @Override
    public Prompt acceptInput(ConversationContext conversationContext, String s) {
        return function.apply(conversationContext, s);
    }
}
