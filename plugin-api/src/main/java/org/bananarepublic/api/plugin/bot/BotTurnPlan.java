package org.bananarepublic.api.plugin.bot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bananarepublic.api.plugin.bot.command.BotCommand;

public final class BotTurnPlan {
    private final List<BotCommand> commands;

    public BotTurnPlan(List<BotCommand> commands) {
        this.commands = List.copyOf(commands);
    }

    public static BotTurnPlan of(BotCommand... commands) {
        List<BotCommand> list = new ArrayList<>();
        Collections.addAll(list, commands);
        return new BotTurnPlan(list);
    }

    public List<BotCommand> commands() {
        return commands;
    }
}
