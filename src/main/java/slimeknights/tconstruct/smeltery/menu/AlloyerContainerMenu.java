package slimeknights.tconstruct.smeltery.menu;

import lombok.Getter;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferDirection;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferResult;
import slimeknights.mantle.inventory.SmartItemHandlerSlot;
import slimeknights.mantle.util.sync.ValidZeroDataSlot;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.shared.inventory.TriggeringBaseContainerMenu;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.controller.AlloyerBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.SolidFuelModule;
import slimeknights.tconstruct.smeltery.block.entity.module.alloying.MixerAlloyRecipeInput;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/** Menu for {@link AlloyerBlockEntity} */
public class AlloyerContainerMenu extends TriggeringBaseContainerMenu<AlloyerBlockEntity> {
  public static final ResourceLocation TOOLTIP_FORMAT = TConstruct.getResource("alloyer");

  @Getter
  private boolean hasFuelSlot = false;
  public AlloyerContainerMenu(int id, Inventory inv, @Nullable AlloyerBlockEntity alloyer) {
    super(TinkerSmeltery.alloyerContainer.get(), id, inv, alloyer);

    // create slots
    if (alloyer != null) {
      // refresh cache of neighboring tanks
      Level world = inv.player.level();
      SolidFuelModule fuel = alloyer.getFuelModule();
      if (world.isClientSide) {
        MixerAlloyRecipeInput alloyTank = alloyer.getAlloyTank();
        for (Direction direction : Direction.values()) {
          if (direction != Direction.DOWN) {
            alloyTank.refresh(direction, true);
          }
        }
        // refresh cache of fuel info
        fuel.resetHandlers();
      }

      // add fuel slot if present
      if (world.getBlockState(alloyer.getBlockPos().below()).is(TinkerTags.Blocks.FUEL_TANKS)) {
        IItemHandler handler = fuel.getItemHandler();
        if (handler != EmptyItemHandler.INSTANCE) {
          this.addSlot(new SmartItemHandlerSlot(handler, 0, 151, 32));
          hasFuelSlot = true;
        }
      }

      this.addInventorySlots(inv);

      // syncing
      Consumer<DataSlot> referenceConsumer = this::addDataSlot;
      ValidZeroDataSlot.trackIntArray(referenceConsumer, alloyer.getFuelModule());
    }
  }

  public AlloyerContainerMenu(int id, Inventory inv, @Nullable FriendlyByteBuf buf) {
    this(id, inv, getBlockEntity(buf, AlloyerBlockEntity.class));
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    ItemStack held = getCarried();
    if (id >= 0 && !held.isEmpty() && !player.isSpectator()) {
      if (!player.level().isClientSide && blockEntity != null) {
        int index = id / 2;
        IFluidHandler handler;
        // first index is the internal tank
        if (index == 0) {
          handler = blockEntity.getTank();
        } else if (index == 1) {
          handler = blockEntity.getFuelModule().getFluidHandler();
        } else {
          // index 2 and onwards is a handler tank
          handler = blockEntity.getAlloyTank().getFluidHandler(index - 2);
        }
        // invalid index would make the handler empty through the alloy tank
        if (handler != EmptyFluidHandler.INSTANCE) {
          // even numbers are fill, odd are drain
          TransferResult result = FluidTransferHelper.interactWithStack(handler, held, (id & 1) == 0 ? TransferDirection.FILL_ITEM : TransferDirection.EMPTY_ITEM);
          setCarried(FluidTransferHelper.handleUIResult(player, held, result));
        }
      }
      return true;
    }
    return false;
  }
}
