package slimeknights.tconstruct.tables.menu;

import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.util.sync.LambdaDataSlot;
import slimeknights.tconstruct.library.tools.definition.ArmorDefinition;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tables.block.entity.table.ModifierWorktableBlockEntity;
import slimeknights.tconstruct.tables.menu.slot.ArmorSlot;
import slimeknights.tconstruct.tables.menu.slot.LazyResultSlot;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class ModifierWorktableContainerMenu extends TabbedContainerMenu<ModifierWorktableBlockEntity> {
  // slots
  private final List<Slot> inputSlots;
  private final LazyResultSlot outputSlot;

  public ModifierWorktableContainerMenu(int windowIdIn, Inventory inv, @Nullable ModifierWorktableBlockEntity blockEntity) {
    super(TinkerTables.modifierWorktableContainer.get(), windowIdIn, inv, blockEntity);

    // unfortunately, nothing works with no tile
    if (blockEntity != null) {
      // send the player the current recipe, as we only sync to open containers
//      tile.syncRecipe(inv.player);
      // slots
      // inputs
      inputSlots = new ArrayList<>();
      inputSlots.add(this.addSlot(new WorktableSlot(this, blockEntity, ModifierWorktableBlockEntity.TINKER_SLOT, 8, 21)));
      for (int index = 0; index < blockEntity.getContainerSize() - 1; index++) {
        inputSlots.add(this.addSlot(new WorktableSlot(this, blockEntity, index + ModifierWorktableBlockEntity.INPUT_START, 8, 45 + 22*index)));
      }
      // result
      this.addSlot(this.outputSlot = new LazyResultSlot(blockEntity.getCraftingResult(), 125, 42));

      // listen for the button to change in the tile
      this.addDataSlot(new LambdaDataSlot(-1, blockEntity::getSelectedIndex, i -> {
        blockEntity.selectModifier(i);
        this.updateScreen();
      }));
      // update for the first time
      this.updateScreen();
    } else {
      this.inputSlots = Collections.emptyList();
      this.outputSlot = null;
    }

    // add armor and offhand slots, for convenience
    for (ArmorItem.Type slotType : ArmorDefinition.HUMANOID_ARMOR) {
      this.addSlot(new ArmorSlot(inv, slotType.getSlot(), 152, 16 + slotType.ordinal() * 18));
    }
    this.addSlot(new Slot(inv, 40, 132, 70).setBackground(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD));

    // other inventories
    this.addChestSideInventory(inv);
    this.addInventorySlots(inv, 102);
  }

  public ModifierWorktableContainerMenu(int id, Inventory inv, @Nullable FriendlyByteBuf buf) {
    this(id, inv, getBlockEntity(buf, ModifierWorktableBlockEntity.class));
  }

  @Override
  public void slotsChanged(Container container) {}

  /**
   * Called when a pattern button is pressed
   */
  @Override
  public boolean clickMenuButton(Player playerIn, int id) {
    // no letting ghosts choose modifiers
    if (playerIn.isSpectator()) {
      return false;
    }
    if (id >= 0 && blockEntity != null) {
      blockEntity.selectModifier(id);
    }
    return true;
  }

  @Override
  public boolean canTakeItemForPickAll(ItemStack stack, Slot slotIn) {
    return slotIn != this.outputSlot && super.canTakeItemForPickAll(stack, slotIn);
  }

  /** Slot to update recipe on change */
  private static class WorktableSlot extends Slot {

    private final TabbedContainerMenu<?> menu;
    private final ModifierWorktableBlockEntity blockEntity;
    public WorktableSlot(TabbedContainerMenu<?> menu, ModifierWorktableBlockEntity blockEntity, int index, int xPosition, int yPosition) {
      super(blockEntity, index, xPosition, yPosition);
      this.menu = menu;
      this.blockEntity = blockEntity;
    }

    @Override
    public void setChanged() {
      blockEntity.onSlotChanged(index);
      super.setChanged();
      menu.updateScreen();
    }
  }
}
