package org.bananarepublic.ui.controller.base;

/**
 * BaseController represents the Base controller class.
 */
public abstract class BaseController {
    /**
     * Play click sfx.
     */
    protected void playClickSfx() {
        org.bananarepublic.ui.util.AudioManager.getInstance()
                .playSfx("/audio/click-sfx.mp3");
    }
}
