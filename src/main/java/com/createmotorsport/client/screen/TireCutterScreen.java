package com.createmotorsport.client.screen;

import com.createmotorsport.menu.TireCutterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class TireCutterScreen extends AbstractContainerScreen<TireCutterMenu> {
    private static final ResourceLocation BG =
            ResourceLocation.withDefaultNamespace("textures/gui/container/stonecutter.png");
    private static final ResourceLocation SCROLLER = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller");
    private static final ResourceLocation SCROLLER_OFF = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller_disabled");
    private static final ResourceLocation SELECTED = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_selected");
    private static final ResourceLocation HIGHLIGHT = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_highlighted");
    private static final ResourceLocation NORMAL = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe");

    private float scroll;
    private boolean scrolling;
    private int startIndex;

    public TireCutterScreen(TireCutterMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        titleLabelY--;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        if (menu.hasInput()) {
            int x = leftPos + 52, y = topPos + 14;
            int end = Math.min(startIndex + 12, menu.getIds().size());
            for (int i = startIndex; i < end; i++) {
                int k = i - startIndex;
                int bx = x + k % 4 * 16, by = y + k / 4 * 18 + 2;
                if (mx >= bx && mx < bx + 16 && my >= by && my < by + 18) {
                    ResourceLocation id = menu.getIds().get(i);
                    g.renderTooltip(font, Component.translatableWithFallback(
                            "tire." + id.getNamespace() + "." + id.getPath(), id.getPath()), mx, my);
                }
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        g.blit(BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int k = (int) (41.0F * scroll);
        g.blitSprite(active() ? SCROLLER : SCROLLER_OFF, leftPos + 119, topPos + 15 + k, 12, 15);
        if (!menu.hasInput()) return;

        int x = leftPos + 52, y = topPos + 14;
        int end = Math.min(startIndex + 12, menu.getIds().size());
        for (int i = startIndex; i < end; i++) {
            int n = i - startIndex;
            int bx = x + n % 4 * 16, by = y + n / 4 * 18 + 2;
            ResourceLocation sprite = i == menu.getSelectedIndex() ? SELECTED
                    : (mx >= bx && my >= by && mx < bx + 16 && my < by + 18 ? HIGHLIGHT : NORMAL);
            g.blitSprite(sprite, bx, by - 1, 16, 18);
        }
        for (int i = startIndex; i < end; i++) {
            int n = i - startIndex;
            g.renderItem(menu.getPreviews().get(i), x + n % 4 * 16, y + n / 4 * 18 + 2);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        scrolling = false;
        if (menu.hasInput()) {
            int x = leftPos + 52, y = topPos + 14;
            int end = Math.min(startIndex + 12, menu.getIds().size());
            for (int i = startIndex; i < end; i++) {
                int n = i - startIndex;
                double dx = mx - (x + n % 4 * 16), dy = my - (y + n / 4 * 18);
                if (dx >= 0 && dy >= 0 && dx < 16 && dy < 18 && menu.clickMenuButton(minecraft.player, i)) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                    return true;
                }
            }
            if (mx >= leftPos + 119 && mx < leftPos + 131 && my >= topPos + 9 && my < topPos + 63) scrolling = true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (scrolling && active()) {
            int top = topPos + 14, bottom = top + 54;
            scroll = Mth.clamp(((float) my - top - 7.5F) / (bottom - top - 15.0F), 0.0F, 1.0F);
            startIndex = (int) (scroll * rows() + 0.5) * 4;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (active()) {
            scroll = Mth.clamp(scroll - (float) sy / rows(), 0.0F, 1.0F);
            startIndex = (int) (scroll * rows() + 0.5) * 4;
        }
        return true;
    }

    private boolean active() { return menu.hasInput() && menu.getIds().size() > 12; }
    private int rows() { return (menu.getIds().size() + 3) / 4 - 3; }
}