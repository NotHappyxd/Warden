package me.happy.warden.spigot.util.conversation;

import lombok.Getter;
import me.happy.warden.spigot.Warden;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.conversations.Prompt;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

@Getter
public class ConversationManager {

    private final ConversationFactory factory;

    public ConversationManager(Warden warden) {
        this.factory = new ConversationFactory(warden);
    }

    public void startConversation(Player player, Prompt prompt) {
        startConversation(player, prompt, null);
    }

    public void startConversation(Player player, Prompt prompt, Consumer<ConversationAbandonedEvent> abandonedEventConsumer) {
        factory.withFirstPrompt(prompt)
                .withLocalEcho(false)
                .withEscapeSequence("exit")
                .withEscapeSequence("close")
                .addConversationAbandonedListener(event -> {
                    if (abandonedEventConsumer != null)
                        abandonedEventConsumer.accept(event);
                })
                .buildConversation(player)
                .begin();
    }
}
