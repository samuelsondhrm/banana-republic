package org.bananarepublic.api.plugin.bot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bananarepublic.api.plugin.bot.command.BotCommand;

/**
 * BotTurnPlan represents the Bot turn plan class.
 */
public final class BotTurnPlan {
    /**
     * The commands.
     */
    private final List<BotCommand> commands;

    /**
     * Constructs a new BotTurnPlan.
     *
     * @param commands the commands
     */
    public BotTurnPlan(List<BotCommand> commands) {
        this.commands = List.copyOf(commands);
    }

    /**
     * Of.
     *
     * @param commands the commands
     * @return the of value
     */
    public static BotTurnPlan of(BotCommand... commands) {
        List<BotCommand> list = new ArrayList<>();
        Collections.addAll(list, commands);
        return new BotTurnPlan(list);
    }

    /**
     * Commands.
     *
     * @return the commands value
     */
    public List<BotCommand> commands() {
        return commands;
    }
}
