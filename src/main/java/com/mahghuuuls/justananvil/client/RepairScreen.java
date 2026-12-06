package com.mahghuuuls.justananvil.client;

import com.mahghuuuls.justananvil.interaction.RepairContainer;
import com.mahghuuuls.justananvil.network.RepairPress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.*;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;

final class RepairScreen extends GuiContainer {
    private static final ResourceLocation PANEL = new ResourceLocation("textures/gui/container/generic_54.png");
    private final RepairContainer window;
    private RepairButton one, all;

    RepairScreen(RepairContainer window) {
        super(window);
        this.window = window;
        xSize = 196;
        ySize = 165;
    }

    @Override public void initGui() {
        super.initGui();
        buttonList.clear();
        one = new RepairButton(false, guiLeft+100, guiTop+25);
        all = new RepairButton(true, one.x, one.y+22);
        buttonList.add(one);
        buttonList.add(all);
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (button.enabled) {
            RepairPress.send(window,button == all);
        }
    }

    @Override public void drawScreen(int mx,int my,float partialTicks) {
        drawDefaultBackground();
        one.enabled = window.available(false);
        all.enabled = window.available(true);
        super.drawScreen(mx,my,partialTicks);
        renderHoveredToolTip(mx,my);
        RepairButton hovered = one.isMouseOver() ? one : all.isMouseOver() ? all : null;
        if (hovered != null) {
            String key = hovered.all ? "justananvil.all" : "justananvil.one";
            List<String> lines = new ArrayList<>();
            lines.add(I18n.format(key));
            lines.add(I18n.format(key+".tip"));
            if (!hovered.enabled) {
                String reason = hovered.all ? "all.disabled" : window.staged().isEmpty() ? "one.empty" : "one.disabled";
                lines.add(I18n.format("justananvil."+reason));
            }
            drawHoveringText(lines,mx,my);
        }
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks,int mx,int my) {
        int x = guiLeft, y = guiTop;
        GlStateManager.color(1,1,1,1);
        mc.getTextureManager().bindTexture(PANEL);
        drawTexturedModalRect(x,y,0,0,88,7);
        drawTexturedModalRect(x+88,y,32,0,20,7);
        drawTexturedModalRect(x+108,y,88,0,88,7);
        for (int row=7;row<159;row++) {
            drawTexturedModalRect(x,y+row,0,6,7,1);
            drawTexturedModalRect(x+189,y+row,169,6,7,1);
        }
        drawRect(x+7,y+7,x+189,y+159,0xffc6c6c6);
        GlStateManager.color(1,1,1,1);
        drawTexturedModalRect(x,y+159,0,216,98,6);
        drawTexturedModalRect(x+98,y+159,78,216,98,6);
        drawTexturedModalRect(x+17,y+69,7,126,162,89);
        drawTexturedModalRect(x+76,y+26,7,17,18,18);
        RepairIcons.draw(x+8,y+5,false,true);
        fontRenderer.drawString(I18n.format("justananvil.title"),x+28,y+10,0x404040);
        fontRenderer.drawString(I18n.format("container.inventory"),x+18,y+72,0x404040);
    }

    private static final class RepairButton extends GuiButton {
        final boolean all;
        RepairButton(boolean all,int x,int y) {
            super(all ? 1 : 0,x,y,20,20,"");
            this.all = all;
        }
        @Override public void drawButton(Minecraft mc,int mx,int my,float ticks) {
            super.drawButton(mc,mx,my,ticks);
            GlStateManager.enableDepth();
            RepairIcons.draw(x+2,y+2,all,enabled);
            GlStateManager.disableDepth();
            int cx=x+16, cy=y+15;
            int outline=enabled ? 0xff553e1b : 0xff383838;
            int fill=enabled ? 0xffffe59b : 0xff888888;
            drawRect(cx-1,cy-3,cx+2,cy+4,outline);
            drawRect(cx-3,cy-1,cx+4,cy+2,outline);
            drawRect(cx,cy-2,cx+1,cy+3,fill);
            drawRect(cx-2,cy,cx+3,cy+1,fill);
            GlStateManager.color(1,1,1,1);
        }
        @Override public void playPressSound(SoundHandler sound) {
            sound.playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.BLOCK_ANVIL_USE,1));
        }
    }
}
