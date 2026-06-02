package org.bananarepublic.controller;

public abstract class BaseController {
    protected void playClickSfx() {
        org.bananarepublic.viewmodel.AudioManager.getInstance()
                .playSfx("/audio/click-sfx.mp3");
    }
}
