package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

public class Harbor {
    public enum HarborType{
        GENERAL,
        KAYU,
        BATU_BATA,
        GANDUM,
        BIJIH,
        PISANG
    }
    private final HarborType type;
    /**
     * harbors only exist if there are two adjacent vertices
     */
    private Vertex v0;
    private Vertex v1;

    public Harbor(HarborType type, Vertex v0, Vertex v1 ) {
        this.type = type;
        if (this.v0 == null) this.v0 = v0;
        if (this.v1 == null) this.v1 = v1;
        v0.setCoastal(true);
        v1.setCoastal(true);
    }

    public int getTradeRatio(ResourceType resource) {
        if (type == HarborType.GENERAL) return 3;
        if (type.name().matches(resource.name())) return 2;

        return 4;
    }

    public boolean accessibleByPlayer(Player p){
        return !v0.isEmpty() && v0.getStructure().getOwner() == p &&
                !v1.isEmpty() && v1.getStructure().getOwner() == p;
    }

    public HarborType getType() {
        return type;
    }

    public Vertex getV0() {
        return v0;
    }

    public Vertex getV1() {
        return v1;
    }
}
