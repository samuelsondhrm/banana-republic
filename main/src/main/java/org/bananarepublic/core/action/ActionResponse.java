package org.bananarepublic.core.action;

public class ActionResponse {
    private boolean success;
    private String message;

    @SuppressWarnings("unused")
    private Object data;

    public ActionResponse(boolean succ, String mess, Object d) {
        this.success = succ;
        this.message = mess;
        this.data = d;
    }

    public boolean getSuccess() {
        return this.success;
    }

    public String getMessage() {
        return this.message;
    }
}
