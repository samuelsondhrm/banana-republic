package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

import java.util.Map;

public interface Building {
    Map<Integer, Map<ResourceType, Integer>> collectResource(ResourceType resource);
}
