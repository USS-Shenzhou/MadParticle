package cn.ussshenzhou.madparticle.designer.gui;

import cn.ussshenzhou.madparticle.designer.gui.panel.HelperModePanel;
import cn.ussshenzhou.madparticle.designer.gui.panel.SettingPanel;
import cn.ussshenzhou.madparticle.designer.gui.panel.TadaModePanel;
import cn.ussshenzhou.madparticle.util.CameraHelper;
import cn.ussshenzhou.t88.gui.container.TTabPageContainer;
import cn.ussshenzhou.t88.gui.event.ResizeHudEvent;
import cn.ussshenzhou.t88.gui.screen.TScreen;
import cn.ussshenzhou.t88.gui.util.RecordHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;

import javax.annotation.Nullable;

/**
 * @author USS_Shenzhou
 */
public class DesignerScreen extends TScreen {
    public static final int GAP = 4;
    private static DesignerScreen designerScreen = null;

    private final TTabPageContainer tabPageContainer = new TTabPageContainer();

    private final HelperModePanel helperModePanel = new HelperModePanel();
    private final SettingPanel settingPanel = new SettingPanel();
    private final TadaModePanel tadaModePanel = new TadaModePanel();
    private CameraType prevCameraType;

    private DesignerScreen(CameraType prevCameraType) {
        super(Component.translatable("gui.mp.designer.title"));
        tabPageContainer.newTab(Component.translatable("gui.mp.de.mode.helper"), helperModePanel).setCloseable(false);
        tabPageContainer.newTab(Component.translatable("gui.mp.de.mode.tada"), tadaModePanel).setCloseable(false);
        tabPageContainer.newTab(Component.translatable("gui.mp.de.mode.setting"), settingPanel).setCloseable(false);
        this.add(tabPageContainer);

        if (designerScreen == null) {
            designerScreen = this;
        }
        this.prevCameraType = prevCameraType;
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void inworldResize(ResizeHudEvent resizeHudEvent) {
        var window = Minecraft.getInstance().getWindow();
        this.resize(window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }

    public static @Nullable DesignerScreen getInstance(CameraType prevCameraType) {
        if (designerScreen != null) {
            designerScreen.prevCameraType = prevCameraType;
        }
        return designerScreen;
    }

    public static DesignerScreen newInstance(CameraType prevCameraType) {
        if (designerScreen != null) {
            designerScreen.onClose(true);
        }
        designerScreen = new DesignerScreen(prevCameraType);
        return designerScreen;
    }

    public void initFromCommand(String command) {
        this.helperModePanel.getCommandEditBox().getEditBox().setValue(command);
        this.helperModePanel.unwrap();
    }

    @Override
    public void layout() {
        tabPageContainer.setBounds(0, 0, width, height);
        super.layout();
    }

    public TTabPageContainer getTabPageContainer() {
        return tabPageContainer;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE && this.shouldCloseOnEsc()) {
            this.onClose(false);
            return true;
        } else {
            return this.getFocused() != null && this.getFocused().keyPressed(event);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return tabPageContainer.getSelectedTab() == tabPageContainer.getTabs().getLast();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        var mc = Minecraft.getInstance();
        if (mc.mouseHandler.mouseGrabbed) {
            var x = mc.getWindow().getScreenWidth() / 2;
            var y = mc.getWindow().getScreenHeight() / 2;
            super.extractRenderState(graphics, x, y, pPartialTick);
        } else {
            super.extractRenderState(graphics, pMouseX, pMouseY, pPartialTick);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        var mc = Minecraft.getInstance();
        if (mc.mouseHandler.mouseGrabbed) {
            var x = mc.getWindow().getScreenWidth() / 2;
            var y = mc.getWindow().getScreenHeight() / 2;
            return super.mouseClicked(RecordHelper.reset(event, x, y), doubleClick);
        } else {
            return super.mouseClicked(event, doubleClick);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        var mc = Minecraft.getInstance();
        if (mc.mouseHandler.mouseGrabbed) {
            var x = mc.getWindow().getScreenWidth() / 2;
            var y = mc.getWindow().getScreenHeight() / 2;
            return super.mouseReleased(RecordHelper.reset(event, x, y));
        } else {
            return super.mouseReleased(event);
        }
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        var mc = Minecraft.getInstance();
        if (mc.mouseHandler.mouseGrabbed) {
            var x = mc.getWindow().getScreenWidth() / 2;
            var y = mc.getWindow().getScreenHeight() / 2;
            return super.mouseDragged(RecordHelper.reset(event, x, y), dx, dy);
        } else {
            return super.mouseDragged(event, dx, dy);
        }
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double deltaX, double deltaY) {
        var mc = Minecraft.getInstance();
        if (mc.mouseHandler.mouseGrabbed) {
            var x = mc.getWindow().getScreenWidth() / 2;
            var y = mc.getWindow().getScreenHeight() / 2;
            return super.mouseScrolled(x, y, deltaX, deltaY);
        } else {
            return super.mouseScrolled(pMouseX, pMouseY, deltaX, deltaY);
        }
    }

    @Override
    public void onClose(boolean isFinal) {
        super.onClose(isFinal);
        CameraHelper.setCameraType(prevCameraType);
        if (isFinal) {
            NeoForge.EVENT_BUS.unregister(this);
        }
    }
}
