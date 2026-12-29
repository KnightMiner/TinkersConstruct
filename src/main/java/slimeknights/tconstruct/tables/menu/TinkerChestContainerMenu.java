package slimeknights.tconstruct.tables.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tables.block.entity.chest.AbstractChestBlockEntity;
import slimeknights.tconstruct.tables.menu.module.SideInventoryContainer;

import javax.annotation.Nullable;

public class TinkerChestContainerMenu extends TabbedContainerMenu<AbstractChestBlockEntity> {
  protected SideInventoryContainer<AbstractChestBlockEntity> inventory;
  public TinkerChestContainerMenu(int id, Inventory inv, @Nullable AbstractChestBlockEntity blockEntity) {
    super(TinkerTables.tinkerChestContainer.get(), id, inv, blockEntity);
    // columns don't matter since they get set by gui
    if (blockEntity != null) {
      this.inventory = new DynamicChestInventory(TinkerTables.tinkerChestContainer.get(), this.containerId, blockEntity, 8, 18, 8);
      this.addSubmodule(inventory, true);
    }
    this.addInventorySlots(inv, 102);
  }

  public TinkerChestContainerMenu(int id, Inventory inv, @Nullable FriendlyByteBuf buf) {
    this(id, inv, getBlockEntity(buf, AbstractChestBlockEntity.class));
  }

  /** Resizable inventory */
  public static class DynamicChestInventory extends SideInventoryContainer<AbstractChestBlockEntity> {
    public DynamicChestInventory(MenuType<?> containerType, int windowId, AbstractChestBlockEntity tile, int x, int y, int columns) {
      super(containerType, windowId, tile, x, y, columns);
    }
  }
}
