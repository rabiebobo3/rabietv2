package com.rabie.tv2.core.navigation;
import com.rabie.tv2.features.main.runtime.*;

/** Back navigation never chooses Home, backgrounding or exit without confirmation. */
public final class BackRoute154 {
    public enum Action { HIDE_SIDE_PANEL, HIDE_CONTROLS, LEAVE_FULLSCREEN, PARENT_FOLDER, CONFIRM_NAVIGATION }
    private BackRoute154() {}
    public static Action choose(boolean sidePanel, boolean fullscreen, boolean controls, boolean parentFolder) {
        if (sidePanel) return Action.HIDE_SIDE_PANEL;
        if (fullscreen && controls) return Action.HIDE_CONTROLS;
        if (fullscreen) return Action.LEAVE_FULLSCREEN;
        if (parentFolder) return Action.PARENT_FOLDER;
        return Action.CONFIRM_NAVIGATION;
    }
}
