package slimeknights.tconstruct.shared.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;
import slimeknights.mantle.inventory.menu.InventoryContainerMenu;

import javax.annotation.Nullable;

/**
 * Menu that remains valid as long as capabilities are not invalidated at the given position.
 * Does not do any other checks at the position as most will end up redundant.
 */
public class CapabilityContainerMenu extends InventoryContainerMenu implements ICapabilityInvalidationListener {
  protected boolean capabilityValid = true;
  protected boolean menuValid = true;

  protected CapabilityContainerMenu(MenuType<?> type, int id, @Nullable Inventory inventory, @Nullable BlockPos pos) {
    super(type, id);
    if (inventory != null && pos != null && inventory.player.level() instanceof ServerLevel level) {
      level.registerCapabilityListener(pos, this);
    }
  }

  @Override
  public boolean onInvalidate() {
    capabilityValid = false;
    return menuValid;
  }

  @Override
  public void removed(Player player) {
    super.removed(player);
    menuValid = false;
  }

  @Override
  public boolean stillValid(Player player) {
    return capabilityValid;
  }
}
