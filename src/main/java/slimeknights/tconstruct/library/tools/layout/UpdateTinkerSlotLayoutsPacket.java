package slimeknights.tconstruct.library.tools.layout;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.data.loadable.Streamable;
import slimeknights.mantle.network.ISimplePacket;
import slimeknights.mantle.network.codec.NamedCollectionSteamCodec;
import slimeknights.tconstruct.TConstruct;

import java.util.Collection;

/**
 * Packet to update the slot layouts for the tinker station
 */
@Internal
public record UpdateTinkerSlotLayoutsPacket(Collection<StationSlotLayout> layouts) implements ISimplePacket {
  public static final Type<UpdateTinkerSlotLayoutsPacket> TYPE = new Type<>(TConstruct.getResource("update_tinker_slot_layouts"));
  public static final StreamCodec<RegistryFriendlyByteBuf,UpdateTinkerSlotLayoutsPacket> CODEC = new NamedCollectionSteamCodec<StationSlotLayout>() {
    @Override
    public String debugName() {
      return "Station Slot Layout";
    }

    @Override
    public Streamable<StationSlotLayout> streamable() {
      return StationSlotLayout.LOADER;
    }
  }.map(UpdateTinkerSlotLayoutsPacket::new, UpdateTinkerSlotLayoutsPacket::layouts);

  @Override
  public Type<UpdateTinkerSlotLayoutsPacket> type() {
    return TYPE;
  }

  @Override
  public void handle(IPayloadContext context) {
    StationSlotLayoutLoader.getInstance().setSlots(layouts);
  }
}
