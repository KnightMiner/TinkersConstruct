package slimeknights.tconstruct.smeltery.block.entity.module;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.recipe.TinkerRecipes;
import slimeknights.tconstruct.library.recipe.fuel.MeltingFuel;
import slimeknights.tconstruct.library.recipe.fuel.MeltingFuelLookup;

import javax.annotation.Nullable;
import java.util.Objects;

/** Fuel module variant that supports both item and fluid fuels. Only supports a single fluid position which should not change. */
public class SolidFuelModule extends FuelModule {
  /** Location of the fuel tank */
  private final BlockPos fuelPos;
  /** Last item handler where items were extracted. Will be {@link net.neoforged.neoforge.items.wrapper.EmptyItemHandler#INSTANCE} if absent */
  @Nullable
  private IItemHandler itemHandler;

  public SolidFuelModule(MantleBlockEntity parent, BlockPos fuelPos) {
    super(parent);
    this.fuelPos = fuelPos;
  }

  @Override
  public void resetHandlers() {
    super.resetHandlers();
    itemHandler = null;
  }

  /** Gets the cached fluid handler, or finds it if absent. Returns {@link EmptyFluidHandler#INSTANCE} if absent. */
  public IFluidHandler getFluidHandler() {
    if (fluidHandler == null) {
      fluidHandler = Objects.requireNonNullElse(getLevel().getCapability(Capabilities.FluidHandler.BLOCK, fuelPos, null), EmptyFluidHandler.INSTANCE);
    }
    return fluidHandler;
  }

  /** Gets the cached item handler, or finds it if absent. Returns {@link EmptyItemHandler#INSTANCE} if absent. */
  public IItemHandler getItemHandler() {
    if (itemHandler == null) {
      itemHandler = Objects.requireNonNullElse(getLevel().getCapability(Capabilities.ItemHandler.BLOCK, fuelPos, null), EmptyItemHandler.INSTANCE);
    }
    return itemHandler;
  }

  /* Fuel updating */

  /**
   * Tries to consume fuel from the given fluid handler
   * @param handler  Handler to consume fuel from
   * @return   Temperature of the consumed fuel, 0 if none found
   */
  private int trySolidFuel(IItemHandler handler, boolean consume) {
    for (int i = 0; i < handler.getSlots(); i++) {
      ItemStack stack = handler.getStackInSlot(i);
      int time = stack.getBurnTime(TinkerRecipes.fuelType.get()) / 4;
      if (time > 0) {
        MeltingFuel solid = MeltingFuelLookup.getSolid();
        if (consume) {
          ItemStack extracted = handler.extractItem(i, 1, false);
          if (ItemStack.isSameItem(extracted, stack)) {
            fuel += time;
            fuelQuality = time;
            temperature = solid.getTemperature();
            rate = solid.getRate();
            parent.setChangedFast();
            // return the container
            ItemStack container = extracted.getCraftingRemainingItem();
            if (!container.isEmpty()) {
              // if we cannot insert the container back, spit it on the ground
              ItemStack notInserted = ItemHandlerHelper.insertItem(handler, container, false);
              if (!notInserted.isEmpty()) {
                Level world = getLevel();
                double x = (world.random.nextFloat() * 0.5F) + 0.25D;
                double y = (world.random.nextFloat() * 0.5F) + 0.25D;
                double z = (world.random.nextFloat() * 0.5F) + 0.25D;
                ItemEntity itementity = new ItemEntity(world, fuelPos.getX() + x, fuelPos.getY() + y, fuelPos.getZ() + z, container);
                itementity.setDefaultPickUpDelay();
                world.addFreshEntity(itementity);
              }
            }
          } else {
            TConstruct.LOG.error("Invalid item removed from solid fuel handler");
          }
        }
        return solid.getTemperature();
      }
    }
    return 0;
  }

  @Override
  public int findFuel(boolean consume) {
    // prioritize liquid fuel - it usually goes hotter
    IFluidHandler fluidHandler = getFluidHandler();
    if (fluidHandler != EmptyFluidHandler.INSTANCE) {
      int temperature = tryLiquidFuel(fluidHandler, consume);
      if (temperature != 0) {
        return temperature;
      }
    }
    // next, try solid fuel
    IItemHandler itemHandler = getItemHandler();
    if (itemHandler != EmptyItemHandler.INSTANCE) {
      int temperature = trySolidFuel(itemHandler, consume);
      if (temperature != 0) {
        return temperature;
      }
    }
    // no handler found, tell client of the lack of fuel
    if (consume) {
      this.temperature = 0;
      this.rate = 0;
    }
    return 0;
  }


  /* UI Syncing */

  @Override
  public FuelInfo getFuelInfo() {
    // TODO: should resolve the cache here?
    getFluidHandler();
    FuelInfo info = super.getFuelInfo();
    if (!info.isEmpty()) {
      return info;
    }
    IItemHandler itemHandler = getItemHandler();
    if (itemHandler != EmptyItemHandler.INSTANCE) {
      return FuelInfo.ITEM;
    }
    return FuelInfo.EMPTY;
  }
}
