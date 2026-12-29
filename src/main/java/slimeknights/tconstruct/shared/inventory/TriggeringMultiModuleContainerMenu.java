package slimeknights.tconstruct.shared.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import slimeknights.mantle.inventory.menu.MultiModuleContainerMenu;
import slimeknights.tconstruct.library.advancement.TinkerAdvancements;

import javax.annotation.Nullable;

/** Container that triggers the criteria instance */
public class TriggeringMultiModuleContainerMenu<BE extends BlockEntity> extends MultiModuleContainerMenu<BE> {
  public TriggeringMultiModuleContainerMenu(MenuType<?> type, int id, Inventory inv, @Nullable BE blockEntity) {
    super(type, id, blockEntity);
    TinkerAdvancements.blockContainerOpened.value().trigger(blockEntity, inv);
  }
}
