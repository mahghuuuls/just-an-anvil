package com.mahghuuuls.justananvil.client;

import com.mahghuuuls.justananvil.interaction.TagEditors;

import com.mahghuuuls.justananvil.Tags;
import com.mahghuuuls.justananvil.naming.NameTagEdit;
import com.mahghuuuls.justananvil.network.TagMessages;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class TagEditorScreen extends GuiScreen {
    private static final ResourceLocation PANEL = new ResourceLocation("textures/gui/container/generic_54.png");
    private final long token;
    private final String original;
    private final ItemStack icon = new ItemStack(Items.NAME_TAG);
    private GuiTextField field;
    private GuiButton save, cancel;
    private String rejected;
    private boolean waiting, serverClosed;
    private int left, top;

    private TagEditorScreen(long token, String original) { this.token = token; this.original = original; }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void use(RightClickItem event) {
        Minecraft game = Minecraft.getMinecraft();
        if (!event.getWorld().isRemote || event.getEntityPlayer() != game.player || game.currentScreen != null
                || !game.player.isSneaking() || event.getItemStack().getItem() != Items.NAME_TAG || game.objectMouseOver == null
                || game.objectMouseOver.typeOfHit != RayTraceResult.Type.MISS) return;
        TagMessages.open(event.getHand());
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void nameTagTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().getItem() == Items.NAME_TAG) {
            event.getToolTip().add(I18n.format("justananvil.tag.gesture"));
        }
    }

    static void reply(long token, TagEditors.State action, int slot) {
        Minecraft game = Minecraft.getMinecraft();
        game.addScheduledTask(() -> {
            if (game.player == null) return;
            if (action == TagEditors.State.OPENED) {
                if (game.currentScreen != null || (slot != 40 && slot != game.player.inventory.currentItem)
                        || game.player.inventory.getStackInSlot(slot).getItem() != Items.NAME_TAG) {
                    TagMessages.cancel(token);
                    return;
                }
                game.displayGuiScreen(new TagEditorScreen(token, NameTagEdit.currentName(game.player.inventory.getStackInSlot(slot))));
            } else if (game.currentScreen instanceof TagEditorScreen) {
                TagEditorScreen screen = (TagEditorScreen) game.currentScreen;
                if (screen.token != token) return;
                screen.waiting = false;
                if (action == TagEditors.State.CLOSED) {
                    screen.serverClosed = true;
                    game.displayGuiScreen(null);
                } else if (action == TagEditors.State.NO_ROOM) {
                    screen.rejected = screen.field.getText();
                }
            }
        });
    }

    @Override public void initGui() {
        Keyboard.enableRepeatEvents(true);
        left = (width - 240) / 2;
        top = (height - 100) / 2;
        boolean first = field == null;
        String draft = first ? original : field.getText();
        field = new GuiTextField(0,fontRenderer,left+12,top+30,216,18);
        field.setMaxStringLength(Math.max(NameTagEdit.MAX_NAME_LENGTH, original.length()));
        field.setText(draft);
        field.setFocused(true);
        if (first) field.setSelectionPos(0);
        buttonList.clear();
        save = new GuiButton(0,left+12,top+68,104,20,tr("save"));
        buttonList.add(save);
        cancel = new GuiButton(1,left+124,top+68,104,20,I18n.format("gui.cancel"));
        buttonList.add(cancel);
        updateSave();
    }

    private static String tr(String key) { return I18n.format("justananvil.tag." + key); }
    private boolean tooLong(String text) { return text.length() > NameTagEdit.MAX_NAME_LENGTH && !text.equals(original); }

    private void updateSave() {
        String text = field.getText();
        cancel.enabled = !waiting;
        save.enabled = !waiting && !text.equals(rejected) && !tooLong(text)
                && text.codePoints().anyMatch(c -> !Character.isWhitespace(c) && !Character.isSpaceChar(c));
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (waiting) return;
        if (button.id == 1) mc.displayGuiScreen(null);
        else if (save.enabled) {
            waiting = true;
            updateSave();
            TagMessages.save(token, field.getText(), original.equals(field.getText()));
        }
    }

    @Override protected void keyTyped(char typed, int key) throws IOException {
        if (waiting) return;
        if (key == Keyboard.KEY_ESCAPE) super.keyTyped(typed,key);
        else if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) actionPerformed(save);
        else {
            field.textboxKeyTyped(typed,key);
            updateSave();
        }
    }
    @Override protected void mouseClicked(int mx,int my,int button) throws IOException {
        field.mouseClicked(mx,my,button);
        super.mouseClicked(mx,my,button);
    }
    @Override public void updateScreen() { field.updateCursorCounter(); }
    @Override public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (!serverClosed && mc.getConnection() != null) TagMessages.cancel(token);
    }
    @Override public boolean doesGuiPauseGame() { return false; }

    @Override public void drawScreen(int mx,int my,float ticks) {
        updateSave();
        drawDefaultBackground();
        GlStateManager.color(1,1,1,1);
        mc.getTextureManager().bindTexture(PANEL);
        for(int dx=0;dx<240;dx+=8){
            int u=dx==0?0:dx==232?168:16;
            drawTexturedModalRect(left+dx,top,u,0,8,7);
            drawTexturedModalRect(left+dx,top+93,u,215,8,7);
        }
        for(int row=7;row<93;row++){
            drawTexturedModalRect(left,top+row,0,6,7,1);
            drawTexturedModalRect(left+233,top+row,169,6,7,1);
        }
        drawRect(left+7,top+7,left+233,top+93,0xffc6c6c6);
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemIntoGUI(icon,left+11,top+8);
        RenderHelper.disableStandardItemLighting();
        fontRenderer.drawString(tr("title"),left+32,top+12,0x404040);
        field.drawTextBox();
        String text = field.getText();
        boolean full = text.equals(rejected);
        if (full) fontRenderer.drawString(tr("full"),left+12,top+53,0x802020);
        super.drawScreen(mx,my,ticks);
        if (save.isMouseOver()) {
            String hint = save.enabled ? "tip" : waiting ? "waiting" : full ? "room" : tooLong(text) ? "long"
                    : text.isEmpty() ? "empty" : "spaces";
            drawHoveringText(tr(hint),mx,full ? save.y+35 : save.y-5);
        }
    }
}
