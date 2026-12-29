package slimeknights.tconstruct.smeltery.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.mantle.inventory.SmartItemHandlerSlot;
import slimeknights.mantle.inventory.menu.BlockEntityContainerMenu;

import javax.annotation.Nullable;

/**
 * Container for a block with a single item inventory, such as {@link slimeknights.tconstruct.smeltery.block.entity.component.DuctBlockEntity} or {@link slimeknights.tconstruct.smeltery.block.entity.HeaterBlockEntity}.
 */
public class SingleItemContainerMenu extends BlockEntityContainerMenu<BlockEntity> {
  public SingleItemContainerMenu(MenuType<?> menuType, int id, Inventory inv, @Nullable BlockEntity blockEntity, IItemHandler itemHandler) {
    super(menuType, id, blockEntity);
    this.addSlot(new SmartItemHandlerSlot(itemHandler, 0, 80, 20));
    this.addInventorySlots(inv, 51);
  }

  /** Creates a new menu instance client side */
  public static SingleItemContainerMenu forClient(MenuType<?> menuType, int id, Inventory inv, @Nullable FriendlyByteBuf buffer) {
    // block entity is used for validation to ensure the menu is still valid, though strictly speaking its not necessary client side
    BlockEntity be = null;
    IItemHandler itemHandler = null;
    if (buffer != null) {
      BlockPos pos = buffer.readBlockPos();
      Level level = SafeClientAccess.getLevel();
      if (level != null) {
        itemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        be = level.getBlockEntity(pos);
      }
    }
    // if we didn't find an item handler, better to have something
    if (itemHandler == null) {
      itemHandler = new ItemStackHandler(1);
    }
    return new SingleItemContainerMenu(menuType, id, inv, be, itemHandler);
  }
}
