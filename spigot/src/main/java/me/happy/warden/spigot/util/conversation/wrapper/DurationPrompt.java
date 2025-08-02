package me.happy.warden.spigot.util.conversation.wrapper;

import me.happy.warden.spigot.util.TimeUtil;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Player;
import org.enforcedpvp.commons.utils.CC;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class DurationPrompt extends StringPrompt {

    private final Function<ConversationContext, String> titleFunction;
    private final BiConsumer<Player, Long> durationCallback;

    public DurationPrompt(Function<ConversationContext, String> titleFunction, BiConsumer<Player, Long> durationCallback) {
        this.titleFunction = titleFunction;
        this.durationCallback = durationCallback;
    }

    @Override
    public String getPromptText(ConversationContext conversationContext) {
        return titleFunction.apply(conversationContext);
    }

    @Override
    public Prompt acceptInput(ConversationContext conversationContext, String s) {
        long time = s.toLowerCase(Locale.ROOT).contains("perm") ? Long.MAX_VALUE : TimeUtil.parseTime(s);

        if (time <= 0) {
            conversationContext.getForWhom().sendRawMessage(CC.translate("&aThe duration you entered was &cinvalid&a."));
            return new DurationPrompt(titleFunction, durationCallback);
        }

        durationCallback.accept((Player) conversationContext.getForWhom(), time); // If not player than something has already gone wrong
        return Prompt.END_OF_CONVERSATION;
    }
}