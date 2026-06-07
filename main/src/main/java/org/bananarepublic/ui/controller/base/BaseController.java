package org.bananarepublic.ui.controller.base;

public abstract class BaseController {
    protected void playClickSfx() {
        org.bananarepublic.ui.util.AudioManager.getInstance()
                .playSfx("/audio/click-sfx.mp3");
    }
}
