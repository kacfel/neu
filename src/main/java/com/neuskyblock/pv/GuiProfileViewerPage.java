package com.neuskyblock.pv;

import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.SkyBlockProfile;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class GuiProfileViewerPage {
    protected final GuiProfileViewer viewer;

    protected GuiProfileViewerPage(GuiProfileViewer viewer) {
        this.viewer = viewer;
    }

    public abstract void render(
            GuiGraphicsExtractor g,
            Font font,
            ProfileBundle bundle,
            SkyBlockProfile profile,
            int guiLeft,
            int guiTop,
            int mouseX,
            int mouseY
    );

    public boolean mouseClicked(int mouseX, int mouseY, int button, int guiLeft, int guiTop) {
        return false;
    }

    public boolean mouseScrolled(int mouseX, int mouseY, double scrollY, int guiLeft, int guiTop) {
        return false;
    }

    public void resetCache() {}
}
