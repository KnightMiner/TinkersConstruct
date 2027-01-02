package slimeknights.tconstruct.library.tools.layout;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.junit.jupiter.api.Test;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.test.BaseMcTest;
import slimeknights.tconstruct.test.TestHelper;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateTinkerSlotLayoutsPacketTest extends BaseMcTest {
  @Test
  void packetReadWrite() {
    StationSlotLayout layout = StationSlotLayout
      .builder()
      .name(TestHelper.id("main_layout"))
      .translationKey("slot_name")
      .icon(Pattern.create("test", "pattern"))
      .sortIndex(3)
      .toolSlot(1, 2)
      .addInputSlot(null, 3, 4)
      .addInputSlot(null, 5, 6)
      .build();
    UpdateTinkerSlotLayoutsPacket packetToEncode = new UpdateTinkerSlotLayoutsPacket(Arrays.asList(StationSlotLayout.EMPTY, layout));
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.OTHER);
    UpdateTinkerSlotLayoutsPacket.CODEC.encode(buffer, packetToEncode);

    UpdateTinkerSlotLayoutsPacket decoded = UpdateTinkerSlotLayoutsPacket.CODEC.decode(buffer);
    Collection<StationSlotLayout> layouts = decoded.layouts();
    assertThat(layouts).hasSize(2);

    // first should be empty
    Iterator<StationSlotLayout> iterator = layouts.iterator();
    StationSlotLayout next = iterator.next();
    assertThat(next.id().toString()).isEqualTo("tconstruct:empty");
    assertThat(next.translationKey()).isEqualTo("");
    assertThat(next.getIcon()).isEqualTo(LayoutIcon.EMPTY);
    assertThat(next.getSortIndex()).isEqualTo(255);
    assertThat(next.isMain()).isTrue();
    LayoutSlot slot = next.toolSlot();
    assertThat(slot.isHidden()).isTrue();
    assertThat(next.inputSlots()).isEmpty();

    // next is filled with the above data
    next = iterator.next();
    assertThat(next.id().toString()).isEqualTo("test:main_layout");
    assertThat(next.translationKey()).isEqualTo("slot_name");
    Pattern pattern = next.getIcon().getValue(Pattern.class);
    assertThat(pattern).isNotNull();
    assertThat(pattern.toString()).isEqualTo("test:pattern");
    assertThat(next.getSortIndex()).isEqualTo(3);
    assertThat(next.isMain()).isFalse();
    // slots
    slot = next.toolSlot();
    assertThat(slot.x()).isEqualTo(1);
    assertThat(slot.y()).isEqualTo(2);
    assertThat(next.inputSlots()).hasSize(2);
    slot = next.inputSlots().get(0);
    assertThat(slot.x()).isEqualTo(3);
    assertThat(slot.y()).isEqualTo(4);
    slot = next.inputSlots().get(1);
    assertThat(slot.x()).isEqualTo(5);
    assertThat(slot.y()).isEqualTo(6);
  }
}
