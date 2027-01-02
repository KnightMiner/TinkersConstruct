package slimeknights.tconstruct.library.tools.layout;

import com.google.gson.JsonElement;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.util.JsonHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.test.BaseMcTest;
import slimeknights.tconstruct.test.JsonFileLoader;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class StationSlotLayoutLoaderTest extends BaseMcTest {
  private static final JsonFileLoader fileLoader = new JsonFileLoader(JsonHelper.DEFAULT_GSON, StationSlotLayoutLoader.FOLDER);

  @Test
  void minimal_noTool() {
    Map<ResourceLocation,JsonElement> splashList = fileLoader.loadFilesAsSplashlist("minimal");
    StationSlotLayoutLoader.getInstance().apply(splashList, mock(ResourceManager.class), mock(ProfilerFiller.class));

    StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(TConstruct.getResource("minimal"));
    assertThat(layout.id().toString()).isEqualTo("tconstruct:minimal");
    assertThat(layout.translationKey()).isEmpty();
    assertThat(layout.getIcon()).isSameAs(LayoutIcon.EMPTY);
    assertThat(layout.getSortIndex()).isEqualTo(255);
    assertThat(layout.isMain()).isTrue();
    assertThat(layout.toolSlot().isHidden()).isTrue();
    List<LayoutSlot> slots = layout.inputSlots();
    assertThat(slots).hasSize(2);
    assertThat(slots.get(0).x()).isEqualTo(0);
    assertThat(slots.get(0).y()).isEqualTo(1);
    assertThat(slots.get(0).icon()).isNull();
    assertThat(slots.get(0).filter()).isEqualTo(Ingredient.EMPTY);
    assertThat(slots.get(0).translationKey()).isEmpty();
    assertThat(slots.get(1).x()).isEqualTo(2);
    assertThat(slots.get(1).y()).isEqualTo(3);
    assertThat(slots.get(1).icon()).isNull();
    assertThat(slots.get(1).filter()).isEqualTo(Ingredient.EMPTY);
    assertThat(slots.get(1).translationKey()).isEmpty();
  }

  @Test
  void minimal_withTool() {
    Map<ResourceLocation,JsonElement> splashList = fileLoader.loadFilesAsSplashlist("minimal_with_tool");
    StationSlotLayoutLoader.getInstance().apply(splashList, mock(ResourceManager.class), mock(ProfilerFiller.class));

    StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(TConstruct.getResource("minimal_with_tool"));
    assertThat(layout.id().toString()).isEqualTo("tconstruct:minimal_with_tool");
    assertThat(layout.translationKey()).isEmpty();
    assertThat(layout.getIcon()).isSameAs(LayoutIcon.EMPTY);
    assertThat(layout.getSortIndex()).isEqualTo(255);
    // slots
    assertThat(layout.isMain()).isTrue();
    LayoutSlot tool = layout.toolSlot();
    assertThat(tool.x()).isEqualTo(1);
    assertThat(tool.y()).isEqualTo(2);
    assertThat(tool.icon()).isNull();
    assertThat(tool.filter()).isEqualTo(Ingredient.EMPTY);
    assertThat(tool.translationKey()).isEmpty();
    List<LayoutSlot> slots = layout.inputSlots();
    assertThat(slots).hasSize(1);
    assertThat(slots.get(0).x()).isEqualTo(3);
    assertThat(slots.get(0).y()).isEqualTo(4);
    assertThat(slots.get(0).icon()).isNull();
    assertThat(slots.get(0).filter()).isEqualTo(Ingredient.EMPTY);
    assertThat(slots.get(0).translationKey()).isEmpty();
  }

  /** Checks the given ingredient is just the given item */
  private static void ingredientIsItem(Ingredient ingredient, Item item) {
    ItemStack[] stacks = ingredient.getItems();
    assertThat(stacks).hasSize(1);
    assertThat(stacks[0].getItem()).isEqualTo(item);
    assertThat(stacks[0].getComponentsPatch().isEmpty()).isTrue();
  }

  @Test
  void full() {
    Map<ResourceLocation,JsonElement> splashList = fileLoader.loadFilesAsSplashlist("full");
    StationSlotLayoutLoader.getInstance().apply(splashList, mock(ResourceManager.class), mock(ProfilerFiller.class));

    StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(TConstruct.getResource("full"));
    assertThat(layout.id().toString()).isEqualTo("tconstruct:full");
    assertThat(layout.translationKey()).isEqualTo("translation_key");
    // icon
    ItemStack stack = layout.getIcon().getValue(ItemStack.class);
    assertThat(stack).isNotNull();
    assertThat(stack.getItem()).isEqualTo(Items.IRON_INGOT);
    DataComponentPatch components = stack.getComponentsPatch();
    assertThat(components.entrySet()).hasSize(1);
    assertThat(components.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)).isEqualTo(true);
    // sort key
    assertThat(layout.getSortIndex()).isEqualTo(55);
    assertThat(layout.isMain()).isFalse();
    // slots - tool
    LayoutSlot slot = layout.toolSlot();
    assertThat(slot.x()).isEqualTo(1);
    assertThat(slot.y()).isEqualTo(2);
    assertThat(slot.icon()).isNotNull();
    assertThat(slot.icon().toString()).isEqualTo("test:pattern_1");
    assertThat(slot.translationKey()).isEqualTo("name_1");
    assertThat(slot.filter()).isNotEqualTo(Ingredient.EMPTY);
    ingredientIsItem(slot.filter(), Items.IRON_NUGGET);
    // inputs
    List<LayoutSlot> slots = layout.inputSlots();
    assertThat(slots).hasSize(3);
    // input 0
    slot = slots.get(0);
    assertThat(slot.x()).isEqualTo(3);
    assertThat(slot.y()).isEqualTo(4);
    assertThat(slot.icon()).isNotNull();
    assertThat(slot.icon().toString()).isEqualTo("test:pattern_2");
    assertThat(slot.translationKey()).isEqualTo("name_2");
    assertThat(slot.filter()).isNotEqualTo(Ingredient.EMPTY);
    ingredientIsItem(slot.filter(), Items.DIAMOND);
    // input 1
    slot = slots.get(1);
    assertThat(slot.x()).isEqualTo(5);
    assertThat(slot.y()).isEqualTo(6);
    assertThat(slot.icon()).isNotNull();
    assertThat(slot.icon().toString()).isEqualTo("test:pattern_3");
    assertThat(slot.translationKey()).isEqualTo("name_3");
    assertThat(slot.filter()).isNotEqualTo(Ingredient.EMPTY);
    ingredientIsItem(slot.filter(), Items.EMERALD);
    // input 2
    slot = slots.get(2);
    assertThat(slot.x()).isEqualTo(7);
    assertThat(slot.y()).isEqualTo(8);
    assertThat(slot.icon()).isNotNull();
    assertThat(slot.icon().toString()).isEqualTo("test:pattern_4");
    assertThat(slot.translationKey()).isEqualTo("name_4");
    assertThat(slot.filter()).isNotEqualTo(Ingredient.EMPTY);
    ingredientIsItem(slot.filter(), Items.STONE);
  }

  @Test
  void missing_defaults() {
    StationSlotLayoutLoader.getInstance().apply(Collections.emptyMap(), mock(ResourceManager.class), mock(ProfilerFiller.class));
    StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(TConstruct.getResource("missing"));
    assertThat(layout).isSameAs(StationSlotLayout.EMPTY);
  }

  @Test
  void tooFewSlots_defaults() {
    Map<ResourceLocation,JsonElement> splashList = fileLoader.loadFilesAsSplashlist("too_few_slots");
    StationSlotLayoutLoader.getInstance().apply(splashList, mock(ResourceManager.class), mock(ProfilerFiller.class));
    StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(TConstruct.getResource("too_few_slots"));
    assertThat(layout).isSameAs(StationSlotLayout.EMPTY);
  }

  @Test
  void tooFewSlots_withTool_defaults() {
    Map<ResourceLocation,JsonElement> splashList = fileLoader.loadFilesAsSplashlist("too_few_slots_with_tool");
    StationSlotLayoutLoader.getInstance().apply(splashList, mock(ResourceManager.class), mock(ProfilerFiller.class));
    StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(TConstruct.getResource("too_few_slots_with_tool"));
    assertThat(layout).isSameAs(StationSlotLayout.EMPTY);
  }
}
