package me.happy.warden.spigot.util.conversation.wrapper;

import me.happy.warden.spigot.util.TwoArgumentFunction;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.enforcedpvp.commons.utils.CC;

import java.util.function.Function;

public class NumberPrompt extends StringPrompt {

    private final Function<ConversationContext, String> titleFunction;
    private final TwoArgumentFunction<ConversationContext, Number, Prompt> function;

    public NumberPrompt(Function<ConversationContext, String> titleFunction, TwoArgumentFunction<ConversationContext, Number, Prompt> function) {
        this.titleFunction = titleFunction;
        this.function = function;
    }

    @Override
    public String getPromptText(ConversationContext conversationContext) {
        return titleFunction.apply(conversationContext);
    }

    @Override
    public Prompt acceptInput(ConversationContext conversationContext, String s) {
        Number number;

        if (s.contains(".")) {
            try {
                number = Double.parseDouble(s);
            } catch (NumberFormatException ignored) {
                try {
                    number = Float.parseFloat(s);
                } catch (NumberFormatException e) {
                    conversationContext.getForWhom().sendRawMessage(CC.translate("&cThe number '" + s + "' is an invalid number."));
                    return new NumberPrompt(titleFunction, function);
                }
            }
        } else {
            try {
                number = Integer.parseInt(s);
            } catch (NumberFormatException ignored) {
                try {
                    number = Long.parseLong(s);
                } catch (NumberFormatException e) {
                    conversationContext.getForWhom().sendRawMessage(CC.translate("&cThe number '" + s + "' is an invalid number."));
                    return new NumberPrompt(titleFunction, function);
                }
            }
        }

        return function.apply(conversationContext, number);
    }
}
