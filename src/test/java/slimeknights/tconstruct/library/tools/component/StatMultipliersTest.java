package slimeknights.tconstruct.library.tools.component;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import slimeknights.tconstruct.library.materials.MaterialRegistryExtension;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.test.BaseMcTest;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MaterialRegistryExtension.class)
class StatMultipliersTest extends BaseMcTest {
  @Test
  void empty_ensureEmpty() {
    // ensure no stats present
    assertThat(StatMultipliers.EMPTY.getContainedStats()).isEmpty();
    // ensure defaults
    assertThat(StatMultipliers.EMPTY.get(ToolStats.DURABILITY)).isEqualTo(1f);
    assertThat(StatMultipliers.EMPTY.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(1f);
  }

  @Test
  void builder_builds() {
    StatMultipliers multipliers = StatMultipliers
      .builder()
      .set(ToolStats.DURABILITY, 6)
      .set(ToolStats.ATTACK_DAMAGE, 4)
      .set(ToolStats.MINING_SPEED, 3.5f)
      .set(ToolStats.ATTACK_SPEED, 2)
      .set(ToolStats.ARMOR, 1)
      .build();

    // multiplier of 1 is skipped
    assertThat(multipliers.getContainedStats()).hasSize(4);
    assertThat(multipliers.get(ToolStats.DURABILITY)).isEqualTo(6);
    assertThat(multipliers.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(4);
    assertThat(multipliers.get(ToolStats.MINING_SPEED)).isEqualTo(3.5f);
    assertThat(multipliers.get(ToolStats.ATTACK_SPEED)).isEqualTo(2);
    assertThat(multipliers.get(ToolStats.ARMOR)).isEqualTo(1);
  }

  @Test
  void buffer_readsWrites() {
    StatMultipliers multipliers = StatMultipliers
      .builder()
      .set(ToolStats.DURABILITY, 4)
      .set(ToolStats.ATTACK_DAMAGE, 3.5f)
      .set(ToolStats.MINING_SPEED, 8)
      .set(ToolStats.ATTACK_SPEED, 2)
      .build();

    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.OTHER);
    StatMultipliers.LOADABLE.encode(buffer, multipliers);
    StatMultipliers decoded = StatMultipliers.LOADABLE.decode(buffer);

    // multiplier of 1 is skipped
    assertThat(decoded.getContainedStats()).hasSize(4);
    assertThat(decoded.get(ToolStats.DURABILITY)).isEqualTo(4);
    assertThat(decoded.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(3.5f);
    assertThat(decoded.get(ToolStats.MINING_SPEED)).isEqualTo(8);
    assertThat(decoded.get(ToolStats.ATTACK_SPEED)).isEqualTo(2);
  }

  @Test
  void serialize() {
    StatMultipliers testStatsNBT = StatMultipliers
      .builder()
      .set(ToolStats.DURABILITY, 1)
      .set(ToolStats.ATTACK_DAMAGE, 3)
      .set(ToolStats.MINING_SPEED, 4)
      .set(ToolStats.ATTACK_SPEED, 5)
      .build();
    CompoundTag nbt = (CompoundTag) TagUtil.encode(StatMultipliers.CODEC, testStatsNBT);

    // 1 is ignored as default
    assertThat(nbt.getAllKeys()).hasSize(3);
    assertThat(nbt.contains(ToolStats.DURABILITY.getId().toString())).isFalse();
    assertThat(nbt.getFloat(ToolStats.ATTACK_DAMAGE.getId().toString())).isEqualTo(3);
    assertThat(nbt.getFloat(ToolStats.MINING_SPEED.getId().toString())).isEqualTo(4);
    assertThat(nbt.getFloat(ToolStats.ATTACK_SPEED.getId().toString())).isEqualTo(5);
  }

  @Test
  void serializeEmpty_emptyList() {
    CompoundTag nbt = (CompoundTag) TagUtil.encode(StatMultipliers.CODEC, StatMultipliers.EMPTY);
    assertThat(nbt.size()).isEqualTo(0);
  }

  @Test
  void deserialize() {
    CompoundTag nbt = new CompoundTag();
    nbt.putInt(ToolStats.DURABILITY.getId().toString(), 6);
    nbt.putFloat(ToolStats.ATTACK_DAMAGE.getId().toString(), 4);
    nbt.putFloat(ToolStats.MINING_SPEED.getId().toString(), 3.5f);
    nbt.putFloat(ToolStats.ATTACK_SPEED.getId().toString(), 2);
    nbt.putFloat(ToolStats.ARMOR.getId().toString(), 1);

    StatMultipliers multipliers = TagUtil.decode(StatMultipliers.CODEC, "stat multipliers", nbt).orElse(StatMultipliers.EMPTY);

    // multiplier of 1 is skipped
    assertThat(multipliers.getContainedStats()).hasSize(4);
    assertThat(multipliers.get(ToolStats.DURABILITY)).isEqualTo(6);
    assertThat(multipliers.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(4);
    assertThat(multipliers.get(ToolStats.MINING_SPEED)).isEqualTo(3.5f);
    assertThat(multipliers.get(ToolStats.ATTACK_SPEED)).isEqualTo(2);
    assertThat(multipliers.get(ToolStats.ARMOR)).isEqualTo(1);
  }

  @Test
  void deserializeNoData_empty() {
    CompoundTag nbt = new CompoundTag();
    StatMultipliers multipliers = TagUtil.decode(StatMultipliers.CODEC, "stat multipliers", nbt).orElse(StatMultipliers.EMPTY);
    assertThat(multipliers).isEqualTo(StatMultipliers.EMPTY);
  }

  @Test
  void missing_isDefault() {
    StatMultipliers partialStatsNBT = StatMultipliers
      .builder()
      .set(ToolStats.DURABILITY, 1f)
      .set(ToolStats.ATTACK_DAMAGE, 3f)
      .build();
    assertThat(partialStatsNBT.get(ToolStats.MINING_SPEED)).isEqualTo(1f);
  }
}
