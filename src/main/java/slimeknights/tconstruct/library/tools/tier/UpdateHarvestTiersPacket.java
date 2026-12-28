package slimeknights.tconstruct.library.tools.tier;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.network.ISimplePacket;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.codec.TinkerStreamCodecs;

import java.util.Map;

/** Packet to sync the map of resource location to block tag for harvest tiers. */
@Internal
public record UpdateHarvestTiersPacket(Map<ResourceLocation, TagKey<Block>> tiers) implements ISimplePacket {
  public static final Type<UpdateHarvestTiersPacket> TYPE = new Type<>(TConstruct.getResource("update_harvest_tiers"));
  public static final StreamCodec<ByteBuf, UpdateHarvestTiersPacket> CODEC = TinkerStreamCodecs.map(ResourceLocation.STREAM_CODEC, ResourceLocation.STREAM_CODEC.map(BlockTags::create, TagKey::location)).map(UpdateHarvestTiersPacket::new, UpdateHarvestTiersPacket::tiers);

  @Override
  public Type<UpdateHarvestTiersPacket> type() {
    return TYPE;
  }

  @Override
  public void handle(IPayloadContext context) {
    HarvestTierManager.INSTANCE.updateFromServer(tiers);
  }
}
