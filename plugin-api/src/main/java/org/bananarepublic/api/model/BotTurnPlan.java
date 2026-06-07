package org.bananarepublic.api.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
