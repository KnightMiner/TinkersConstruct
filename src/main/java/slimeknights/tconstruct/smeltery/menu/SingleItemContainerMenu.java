package slimeknights.tconstruct.smeltery.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.capabilities.ForgeCapabilities;
import slimeknights.mantle.inventory.SmartItemHandlerSlot;
import slimeknights.tconstruct.shared.inventory.TriggeringBaseContainerMenu;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

import javax.annotation.Nullable;

/**
 * Container for a block with a single item inventory, such as {@link slimeknights.tconstruct.smeltery.block.entity.component.DuctBlockEntity} or {@link slimeknights.tconstruct.smeltery.block.entity.HeaterBlockEntity}.
 */
public class SingleItemContainerMenu extends TriggeringBaseContainerMenu<BlockEntity> {
  public SingleItemContainerMenu(int id, Inventory inv, @Nullable BlockEntity te) {
    super(TinkerSmeltery.singleItemContainer.get(), id, inv, te);
    if (te != null) {
      te.getCapability(ForgeCapabilities.ITEM_HANDLER)
        .ifPresent(handler -> this.addSlot(new SmartItemHandlerSlot(handler, 0, 80, 20)));
      this.addInventorySlots(inv, 51);
    }
  }

  public SingleItemContainerMenu(int id, Inventory inv, @Nullable FriendlyByteBuf buf) {
    this(id, inv, getBlockEntity(buf, BlockEntity.class));
  }
}
