package com.kizil.kizilmod;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class CannerScreen extends AbstractContainerScreen<CannerMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(KizilMod.MODID, "textures/gui/canner.png");
    private static final int PANEL_W = 88;
    private boolean showBook;

    public CannerScreen(CannerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 176;
    }

    @Override
    protected void init() {
        super.init();
        this.inventoryLabelY = this.imageHeight - 94;
        addRenderableWidget(Button.builder(Component.translatable("gui.kizil.canner.start"),
                        b -> Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, 0))
                .bounds(leftPos + 90, topPos + 70, 82, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.kizil.canner.book"),
                        b -> showBook = !showBook)
                .bounds(leftPos + 6, topPos + 17, 44, 18).build());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        // бак с водой: x=112..121, y=17..60
        int water = menu.getWater();
        int fill = water * 42 / CannerBlockEntity.WATER_CAPACITY;
        if (fill > 0) {
            g.fill(leftPos + 113, topPos + 59 - fill, leftPos + 121, topPos + 59, 0xFF3F76E4);
        }
        if (menu.isWorking()) {
            int h = menu.getProgress() * 14 / CannerBlockEntity.PROCESS_TIME;
            g.blit(TEXTURE, leftPos + 66, topPos + 54, 176, 0, 9, h);
        }
    }

    private List<CanningRecipe> recipes() {
        if (Minecraft.getInstance().level == null) {
            return List.of();
        }
        return Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipes.CANNING_TYPE.get());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        if (showBook) {
            int x0 = leftPos - PANEL_W - 2;
            int y0 = topPos;
            g.fill(x0, y0, x0 + PANEL_W, y0 + imageHeight, 0xFFC6C6C6);
            g.fill(x0 + 2, y0 + 2, x0 + PANEL_W - 2, y0 + imageHeight - 2, 0xFF8B8B8B);
            g.drawString(font, Component.translatable("gui.kizil.canner.book_title"), x0 + 6, y0 + 6, 0x202020, false);
            List<CanningRecipe> list = recipes();
            List<Component> tooltip = null;
            for (int i = 0; i < list.size(); i++) {
                int x = x0 + 6 + (i % 4) * 20;
                int y = y0 + 20 + (i / 4) * 20;
                if (y + 18 > y0 + imageHeight - 2) {
                    break;
                }
                g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF555555);
                g.fill(x, y, x + 16, y + 16, 0xFFC6C6C6);
                CanningRecipe r = list.get(i);
                ItemStack icon = r.getResult();
                g.renderItem(icon, x, y);
                g.renderItemDecorations(font, icon, x, y);
                if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                    tooltip = new ArrayList<>();
                    tooltip.add(icon.getHoverName());
                    for (Ingredient ing : r.getIngredients()) {
                        ItemStack[] stacks = ing.getItems();
                        if (stacks.length > 0) {
                            tooltip.add(Component.literal("  + ").append(stacks[0].getHoverName()));
                        }
                    }
                    tooltip.add(Component.translatable("gui.kizil.canner.redstone", r.getRedstone()));
                }
            }
            if (list.isEmpty()) {
                g.drawString(font, Component.translatable("gui.kizil.canner.empty"), x0 + 6, y0 + 22, 0x404040, false);
            }
            if (tooltip != null) {
                g.renderComponentTooltip(font, tooltip, mouseX, mouseY);
            }
        }
        if (mouseX >= leftPos + 112 && mouseX < leftPos + 122 && mouseY >= topPos + 16 && mouseY < topPos + 60) {
            g.renderTooltip(font, Component.translatable("gui.kizil.canner.water",
                    menu.getWater(), CannerBlockEntity.WATER_CAPACITY), mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
