package org.bananarepublic.core.action;

import java.util.Map;

public interface Action {
    Map<Integer, ActionResponse> execute();
}
