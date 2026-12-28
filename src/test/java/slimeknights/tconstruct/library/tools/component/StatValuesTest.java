package slimeknights.tconstruct.library.tools.component;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import slimeknights.tconstruct.library.materials.MaterialRegistryExtension;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.tools.tier.HarvestTiers;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.test.BaseMcTest;
import slimeknights.tconstruct.tools.data.TierIds;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MaterialRegistryExtension.class)
class StatValuesTest extends BaseMcTest {
  private static StatValues readStats(@Nullable Tag tag) {
    return tag == null ? StatValues.EMPTY : TagUtil.decode(StatValues.CODEC, "tool stats", tag).orElse(StatValues.EMPTY);
  }

  private static CompoundTag writeStats(StatValues stats) {
    return (CompoundTag) TagUtil.encode(StatValues.CODEC, stats);
  }

  @Test
  void empty_ensureEmpty() {
    // ensure no stats present
    assertThat(StatValues.EMPTY.getContainedStats()).isEmpty();
    // ensure defaults
    assertThat(StatValues.EMPTY.get(ToolStats.DURABILITY)).isEqualTo(ToolStats.DURABILITY.getDefaultValue());
    assertThat(StatValues.EMPTY.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(ToolStats.ATTACK_DAMAGE.getDefaultValue());
  }

  @Test
  void builder_builds() {
    StatValues stats = StatValues
      .builder()
      .set(ToolStats.DURABILITY, 6f)
      .set(ToolStats.HARVEST_TIER, HarvestTiers.single(TierIds.STONE))
      .set(ToolStats.ATTACK_DAMAGE, 4f)
      .set(ToolStats.MINING_SPEED, 3.5f)
      .set(ToolStats.ATTACK_SPEED, 2f)
      .set(ToolStats.ARMOR, 1f)
      .build();

    assertThat(stats.getContainedStats()).hasSize(6);
    assertThat(stats.get(ToolStats.DURABILITY)).isEqualTo(6);
    assertThat(stats.get(ToolStats.HARVEST_TIER)).isEqualTo(HarvestTiers.single(TierIds.STONE));
    assertThat(stats.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(4);
    assertThat(stats.get(ToolStats.MINING_SPEED)).isEqualTo(3.5f);
    assertThat(stats.get(ToolStats.ATTACK_SPEED)).isEqualTo(2);
    assertThat(stats.get(ToolStats.ARMOR)).isEqualTo(1);
  }

  @Test
  void buffer_readsWrites() {
    StatValues stats = StatValues
      .builder()
      .set(ToolStats.DURABILITY, 4f)
      .set(ToolStats.HARVEST_TIER, HarvestTiers.single(TierIds.IRON))
      .set(ToolStats.ATTACK_DAMAGE, 3.5f)
      .set(ToolStats.MINING_SPEED, 8f)
      .set(ToolStats.ATTACK_SPEED, 2f)
      .build();

    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.OTHER);
    StatValues.STREAM_CODEC.encode(buffer, stats);
    StatValues decoded = StatValues.STREAM_CODEC.decode(buffer);

    assertThat(decoded.getContainedStats()).hasSize(5);
    assertThat(decoded.get(ToolStats.DURABILITY)).isEqualTo(4f);
    assertThat(decoded.get(ToolStats.HARVEST_TIER)).isEqualTo(HarvestTiers.single(TierIds.IRON));
    assertThat(decoded.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(3.5f);
    assertThat(decoded.get(ToolStats.MINING_SPEED)).isEqualTo(8);
    assertThat(decoded.get(ToolStats.ATTACK_SPEED)).isEqualTo(2);
  }

  @Test
  void serialize() {
    StatValues testStatValues = StatValues
      .builder()
      .set(ToolStats.DURABILITY, 1f)
      .set(ToolStats.HARVEST_TIER, HarvestTiers.single(TierIds.NETHERITE))
      .set(ToolStats.ATTACK_DAMAGE, 3f)
      .set(ToolStats.MINING_SPEED, 4f)
      .set(ToolStats.ATTACK_SPEED, 5f)
      .build();
    CompoundTag nbt = writeStats(testStatValues);

    assertThat(nbt.getInt(ToolStats.DURABILITY.getId().toString())).isEqualTo(1);
    assertThat(nbt.getString(ToolStats.HARVEST_TIER.getId().toString())).isEqualTo(TierIds.NETHERITE.toString());
    assertThat(nbt.getFloat(ToolStats.ATTACK_DAMAGE.getId().toString())).isEqualTo(3);
    assertThat(nbt.getFloat(ToolStats.MINING_SPEED.getId().toString())).isEqualTo(4);
    assertThat(nbt.getFloat(ToolStats.ATTACK_SPEED.getId().toString())).isEqualTo(5);
  }

  @Test
  void serializeEmpty_emptyList() {
    CompoundTag nbt = writeStats(StatValues.EMPTY);

    assertThat(nbt.size()).isEqualTo(0);
  }

  @Test
  void deserialize() {
    CompoundTag nbt = new CompoundTag();
    nbt.putInt(ToolStats.DURABILITY.getId().toString(), 6);
    nbt.putString(ToolStats.HARVEST_TIER.getId().toString(), TierIds.GOLD.toString());
    nbt.putFloat(ToolStats.ATTACK_DAMAGE.getId().toString(), 4);
    nbt.putFloat(ToolStats.MINING_SPEED.getId().toString(), 3.5f);
    nbt.putFloat(ToolStats.ATTACK_SPEED.getId().toString(), 2);

    StatValues statValues = readStats(nbt);

    assertThat(statValues.getContainedStats()).hasSize(5);
    assertThat(statValues.getInt(ToolStats.DURABILITY)).isEqualTo(6);
    assertThat(statValues.get(ToolStats.HARVEST_TIER)).isEqualTo(HarvestTiers.single(TierIds.GOLD));
    assertThat(statValues.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(4);
    assertThat(statValues.get(ToolStats.MINING_SPEED)).isEqualTo(3.5f);
    assertThat(statValues.get(ToolStats.ATTACK_SPEED)).isEqualTo(2);
  }

  @Test
  void deserializeNoData_empty() {
    CompoundTag nbt = new CompoundTag();
    StatValues statValues = readStats(nbt);
    assertThat(statValues).isEqualTo(StatValues.EMPTY);
  }

  @Test
  void wrongNbtType_empty() {
    Tag wrongNbt = new CompoundTag();
    StatValues statValues = readStats(wrongNbt);
    assertThat(statValues).isEqualTo(StatValues.EMPTY);
  }

  @Test
  void missing_isDefault() {
    StatValues partialStatValues = StatValues.builder()
                                       .set(ToolStats.DURABILITY, 1f)
                                       .set(ToolStats.ATTACK_DAMAGE, 3f)
                                       .build();
    assertThat(partialStatValues.get(ToolStats.MINING_SPEED)).isEqualTo(ToolStats.MINING_SPEED.getDefaultValue());
    assertThat(partialStatValues.get(ToolStats.ARMOR)).isEqualTo(ToolStats.ARMOR.getDefaultValue());
    assertThat(partialStatValues.get(ToolStats.HARVEST_TIER)).isEqualTo(ToolStats.HARVEST_TIER.getDefaultValue());
  }
}
