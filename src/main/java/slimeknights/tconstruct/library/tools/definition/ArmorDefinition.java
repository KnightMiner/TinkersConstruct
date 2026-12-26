package slimeknights.tconstruct.library.tools.definition;

import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import slimeknights.mantle.registration.object.IdAwareObject;

import javax.annotation.Nullable;

/** Container for tool definitions for each armor slot */
public class ArmorDefinition implements IdAwareObject {
  /** Array of all four armor {@link ArmorItem.Type} values. Excludes {@link ArmorItem.Type#BODY} as that is not worn by players. */
  public static final ArmorItem.Type[] HUMANOID_ARMOR = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
  /** Array of all four armor {@link EquipmentSlot} types */
  public static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

  /** ID to simplify model registration */
  @Getter @Accessors(fluent = true)
  private final ResourceLocation id;
  /** Array of slot index to tool definition for the slot */
  private final ToolDefinition[] armorDefinitions;

  private ArmorDefinition(ResourceLocation id, ToolDefinition... armorDefinitions) {
    this.id = id;
    if (armorDefinitions.length != 4) {
      throw new IllegalArgumentException("Must have an armor definition for each slot. Use null for missing definitions.");
    }
    this.armorDefinitions = armorDefinitions;
  }

  /** Creates a modifiable armor material, creates tool definition for the selected slots */
  public static ArmorDefinition create(ResourceLocation id, ArmorItem.Type... slots) {
    ToolDefinition[] definitions = new ToolDefinition[4];
    for (ArmorItem.Type slot : slots) {
      definitions[slot.ordinal()] = ToolDefinition.create(id.withSuffix("_" + slot.getName()));
    }
    return new ArmorDefinition(id, definitions);
  }

  /** Creates a modifiable armor material, creates tool definition for all four armor slots */
  public static ArmorDefinition create(ResourceLocation id) {
    return create(id, ArmorItem.Type.values());
  }

  /**
   * Gets the armor definition for the given armor slot, used in item construction
   * @param slotType  Slot type
   * @return  Armor definition
   */
  @Nullable
  public ToolDefinition get(ArmorItem.Type slotType) {
    return armorDefinitions[slotType.ordinal()];
  }
}
