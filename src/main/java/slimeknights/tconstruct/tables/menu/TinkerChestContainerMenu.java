package slimeknights.tconstruct.tables.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.items.IItemHandler;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tables.block.entity.chest.AbstractChestBlockEntity;
import slimeknights.tconstruct.tables.menu.module.SideInventoryMenu;

import javax.annotation.Nullable;

public class TinkerChestContainerMenu extends TabbedContainerMenu<AbstractChestBlockEntity> {
  protected SideInventoryMenu inventory;
  public TinkerChestContainerMenu(int id, Inventory inv, @Nullable AbstractChestBlockEntity blockEntity) {
    super(TinkerTables.tinkerChestContainer.get(), id, inv, blockEntity);
    // columns don't matter since they get set by gui
    if (blockEntity != null) {
      this.inventory = new DynamicChestInventory(TinkerTables.tinkerChestContainer.get(), this.containerId, blockEntity.getItemHandler(), 8, 18, 8);
      this.addSubmodule(inventory, true);
    }
    this.addInventorySlots(inv, 102);
  }

  public TinkerChestContainerMenu(int id, Inventory inv, @Nullable FriendlyByteBuf buf) {
    this(id, inv, getBlockEntity(buf, AbstractChestBlockEntity.class));
  }

  /** Resizable inventory */
  public static class DynamicChestInventory extends SideInventoryMenu {
    public DynamicChestInventory(MenuType<?> containerType, int windowId, IItemHandler itemHandler, int x, int y, int columns) {
      // same block entity as the parent menu, so no need for extra validation
      super(containerType, windowId, itemHandler, x, y, columns);
    }
  }
}
