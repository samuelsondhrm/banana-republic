package org.bananarepublic.core.game;

public interface Bank {

    void getResource(ResourceType resource, int count);

    void discardResource(ResourceType resource, int count);

    int getBankRate();
}
