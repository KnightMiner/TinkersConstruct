package slimeknights.tconstruct.smeltery.menu;

import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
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
import slimeknights.tconstruct.smeltery.block.entity.controller.MelterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.smeltery.block.entity.module.SolidFuelModule;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/** Menu for {@link MelterBlockEntity} */
@Getter
public class MelterContainerMenu extends TriggeringBaseContainerMenu<MelterBlockEntity> {
  public static final ResourceLocation TOOLTIP_FORMAT = TConstruct.getResource("melter");

  @SuppressWarnings("MismatchedReadAndWriteOfArray")
  private final Slot[] inputs;
  private boolean hasFuelSlot = false;
  public MelterContainerMenu(int id, Inventory inv, @Nullable MelterBlockEntity melter) {
    super(TinkerSmeltery.melterContainer.get(), id, inv, melter);

    // create slots
    if (melter != null) {
      MeltingModuleInventory inventory = melter.getItemHandler();
      inputs = new Slot[inventory.getSlots()];
      for (int i = 0; i < inputs.length; i++) {
        inputs[i] = this.addSlot(new SmartItemHandlerSlot(inventory, i, 22, 16 + (i * 18)));
      }

      // add fuel slot if present, we only add for the melter though
      SolidFuelModule fuel = melter.getFuelModule();
      // reset handlers clientside as it may have changed since we last opened the UI; only properly invalidates serverside
      Level world = inv.player.level();
      if (world.isClientSide) {
        fuel.resetHandlers();
      }
      if (world.getBlockState(melter.getBlockPos().below()).is(TinkerTags.Blocks.FUEL_TANKS)) {
        IItemHandler handler = fuel.getItemHandler();
        if (handler != EmptyItemHandler.INSTANCE) {
          this.addSlot(new SmartItemHandlerSlot(handler, 0, 151, 32));
          hasFuelSlot = true;
        }
      }

      this.addInventorySlots(inv);

      // syncing
      Consumer<DataSlot> referenceConsumer = this::addDataSlot;
      ValidZeroDataSlot.trackIntArray(referenceConsumer, melter.getFuelModule());
      inventory.trackInts(array -> ValidZeroDataSlot.trackIntArray(referenceConsumer, array));
    } else {
      inputs = new Slot[0];
    }
  }

  public MelterContainerMenu(int id, Inventory inv, @Nullable FriendlyByteBuf buf) {
    this(id, inv, getBlockEntity(buf, MelterBlockEntity.class));
  }

  @Override
  public boolean clickMenuButton(Player player, int id) {
    if (0 <= id && id <= 3 && !player.isSpectator()) {
      ItemStack held = getCarried();
      if (!held.isEmpty()) {
        if (!player.level().isClientSide && blockEntity != null) {
          IFluidHandler tank = id < 2 ? blockEntity.getTank() : blockEntity.getFuelModule().getFluidHandler();
          TransferResult result;
          // even means drain fluid, odd means fill
          if ((id & 1) == 0) {
            result = FluidTransferHelper.fillStack(tank, held, tank.getFluidInTank(0));
          } else {
            result = FluidTransferHelper.interactWithStack(tank, held, TransferDirection.EMPTY_ITEM);
          }
          setCarried(FluidTransferHelper.handleUIResult(player, held, result));
        }
        return true;
      }
    }
    return false;
  }
}
