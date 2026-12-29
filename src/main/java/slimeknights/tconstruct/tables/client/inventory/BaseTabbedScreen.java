package slimeknights.tconstruct.tables.client.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import slimeknights.mantle.client.screen.MultiModuleScreen;
import slimeknights.mantle.client.screen.element.ScreenElement;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.GuiUtil;
import slimeknights.tconstruct.library.client.Icons;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.tables.client.inventory.module.SideInventoryScreen;
import slimeknights.tconstruct.tables.client.inventory.widget.TinkerTabsWidget;
import slimeknights.tconstruct.tables.menu.TabbedContainerMenu;
import slimeknights.tconstruct.tables.menu.module.SideInventoryMenu;

import javax.annotation.Nullable;
import java.util.List;

public class BaseTabbedScreen<TILE extends BlockEntity, CONTAINER extends TabbedContainerMenu<TILE>> extends MultiModuleScreen<CONTAINER> {
  protected static final Component COMPONENT_WARNING = TConstruct.makeTranslation("gui", "warning");
  protected static final Component COMPONENT_ERROR = TConstruct.makeTranslation("gui", "error");

  public static final ResourceLocation BLANK_BACK = TConstruct.getResource("textures/gui/blank.png");
  public static final ResourceLocation BLANK_BACK_PLUS_1 = TConstruct.getResource("textures/gui/blank_extra_row.png");

  @Nullable
  protected final TILE tile;
  protected TinkerTabsWidget tabsScreen;

  public BaseTabbedScreen(CONTAINER container, Inventory playerInventory, Component title) {
    super(container, playerInventory, title);
    this.tile = container.getBlockEntity();
  }

  @Override
  protected void init() {
    super.init();

    this.tabsScreen = addRenderableWidget(new TinkerTabsWidget(this));
  }

  @Nullable
  public TILE getTileEntity() {
    return this.tile;
  }

  protected void drawIcon(GuiGraphics graphics, Slot slot, ScreenElement element) {
    RenderSystem.setShaderTexture(0, Icons.ICONS);
    element.draw(graphics, slot.x + this.cornerX - 1, slot.y + this.cornerY - 1);
  }

  protected void drawIconEmpty(GuiGraphics graphics, Slot slot, ScreenElement element) {
    if (slot.hasItem()) {
      return;
    }

    this.drawIcon(graphics, slot, element);
  }

  protected void drawIconEmpty(GuiGraphics graphics, Slot slot, Pattern pattern) {
    if (!slot.hasItem()) {
      GuiUtil.renderPattern(graphics, pattern, slot.x + this.cornerX, slot.y + this.cornerY);
    }
  }

  public void error(Component message) {
  }

  public void warning(Component message) {
  }

  public void updateDisplay() {
  }

  /** Adds the chest screen, returning true if it was added */
  protected boolean addChestSideInventory(Inventory inventory) {
    SideInventoryMenu sideInventoryMenu = getMenu().getFirstModule(SideInventoryMenu.class);
    if (sideInventoryMenu != null) {
      // determine title from the position
      Level level = inventory.player.level();
      BlockPos pos = sideInventoryMenu.getPos();
      Component title;
      if (pos != null) {
        if (level.getBlockEntity(pos) instanceof MenuProvider menuProvider) {
          title = menuProvider.getDisplayName();
        } else {
          title = level.getBlockState(pos).getBlock().getName();
        }
      } else {
        // no position? no useful title
        // generally means the side inventory is for the same block as the parent
        title = Component.empty();
      }
      this.addModule(new SideInventoryScreen<>(this, sideInventoryMenu, inventory, title, sideInventoryMenu.getSlotCount(), sideInventoryMenu.getColumns()));
      return true;
    }
    return false;
  }

  @Override
  public List<Rect2i> getModuleAreas() {
    List<Rect2i> areas = super.getModuleAreas();
    if (tabsScreen != null) {
      areas.add(tabsScreen.getArea());
    } else {
      TConstruct.LOG.error("Someone is trying to access module areas before the screen is initialized. This usually indicates a recipe viewer badly implementing the JEI API. Report this issue to your recipe viewer.");
    }
    return areas;
  }

  @Override
  protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
    return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton)
      && !tabsScreen.isMouseOver(mouseX, mouseY);
  }
}
