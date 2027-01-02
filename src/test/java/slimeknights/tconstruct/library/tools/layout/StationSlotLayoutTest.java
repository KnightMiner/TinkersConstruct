package slimeknights.tconstruct.library.tools.layout;

import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.test.BaseMcTest;

import static org.assertj.core.api.Assertions.assertThat;

class StationSlotLayoutTest extends BaseMcTest {
  @Test
  void layoutSlot_bufferReadWrite() {
    LayoutSlot slot = new LayoutSlot(Pattern.create("test", "pattern"), "name", 5, 6, Ingredient.of(Items.BOOK));
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryHelper.BUILTIN_REGISTRY_ACCESS, ConnectionType.OTHER);
    LayoutSlot.LOADABLE.encode(buffer, slot);

    LayoutSlot decoded = LayoutSlot.LOADABLE.decode(buffer);
    Pattern pattern = decoded.icon();
    assertThat(pattern).isNotNull();
    assertThat(pattern.toString()).isEqualTo("test:pattern");
    assertThat(decoded.translationKey()).isEqualTo("name");
    assertThat(decoded.x()).isEqualTo(5);
    assertThat(decoded.y()).isEqualTo(6);
    Ingredient ingredient = decoded.filter();
    assertThat(ingredient).isNotEqualTo(Ingredient.EMPTY);
    ItemStack[] stacks = ingredient.getItems();
    assertThat(stacks).hasSize(1);
    assertThat(stacks[0].getItem()).isEqualTo(Items.BOOK);
    assertThat(stacks[0].getComponentsPatch().isEmpty()).isTrue();
  }

  @Test
  void stationLayout_getSlot() {
    StationSlotLayout layout = StationSlotLayout
      .builder()
      .toolSlot(1, 2)
      .addInputSlot(null, 3, 4)
      .addInputSlot(null, 5, 6)
      .build();

    LayoutSlot slot = layout.getSlot(0);
    assertThat(slot.x()).isEqualTo(1);
    assertThat(slot.y()).isEqualTo(2);
    slot = layout.getSlot(1);
    assertThat(slot.x()).isEqualTo(3);
    assertThat(slot.y()).isEqualTo(4);
    slot = layout.getSlot(2);
    assertThat(slot.x()).isEqualTo(5);
    assertThat(slot.y()).isEqualTo(6);
    slot = layout.getSlot(3);
    assertThat(slot.x()).isEqualTo(-1);
    assertThat(slot.y()).isEqualTo(-1);
    slot = layout.getSlot(-1);
    assertThat(slot.x()).isEqualTo(-1);
    assertThat(slot.y()).isEqualTo(-1);
  }

  // decoded tested in packet test
}
