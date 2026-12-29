package slimeknights.tconstruct.tables.menu.module;

import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.items.IItemHandler;
import slimeknights.mantle.inventory.SmartItemHandlerSlot;
import slimeknights.tconstruct.shared.inventory.CapabilityContainerMenu;

import javax.annotation.Nullable;

/**
 * {@link slimeknights.mantle.inventory.menu.MultiModuleContainerMenu} submodule holding an inventory from the passed item handler.
 * Optionally holds a position to invalidate the menu when the capability is invalidated. Requires level access via the inventory.
 * If the position is null or its client side, inventory can also be skipped.
 */
@Getter
public class SideInventoryMenu extends CapabilityContainerMenu {
  private final int columns;
  private final int slotCount;
  @Nullable
  private final BlockPos pos;

  public SideInventoryMenu(MenuType<?> containerType, int windowId, IItemHandler itemHandler, int x, int y, int columns) {
    this(containerType, windowId, null, null, itemHandler, x, y, columns);
  }

  public SideInventoryMenu(MenuType<?> containerType, int windowId, @Nullable Inventory inventory, @Nullable BlockPos pos, IItemHandler itemHandler, int x, int y, int columns) {
    super(containerType, windowId, inventory, pos);
    // store the position so client side we can use it to find the title
    this.pos = pos;

    // slot properties
    this.slotCount = itemHandler.getSlots();
    this.columns = columns;
    int rows = this.slotCount / columns;
    if (this.slotCount % columns != 0) {
      rows++;
    }

    // add slots
    int index = 0;
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < columns; c++) {
        if (index >= this.slotCount) {
          break;
        }

        this.addSlot(this.createSlot(itemHandler, index, x + c * 18, y + r * 18));
        index++;
      }
    }
  }

  /**
   * Creates a slot for this inventory
   * @param itemHandler  Item handler
   * @param index        Slot index
   * @param x            Slot X position
   * @param y            Slot Y position
   * @return  Inventory slot
   */
  protected Slot createSlot(IItemHandler itemHandler, int index, int x, int y) {
    return new SmartItemHandlerSlot(itemHandler, index, x, y);
  }
}
