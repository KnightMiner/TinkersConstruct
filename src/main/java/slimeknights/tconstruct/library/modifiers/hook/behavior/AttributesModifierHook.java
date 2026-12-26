package slimeknights.tconstruct.library.modifiers.hook.behavior;

import com.google.common.collect.ImmutableList;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.ApiStatus;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.EntityInteractionModifierHook;
import slimeknights.tconstruct.library.tools.component.StatValues;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.Collection;
import java.util.List;

/**
 * Modifier hook for adding attributes to a tool when in the correct slot.
 */
public interface AttributesModifierHook {
  /** Attribute IDs for mainhand armor stats */
  @ApiStatus.Internal
  ResourceLocation MAINHAND_ARMOR = TConstruct.getResource("mainhand_armor");
  /** Attribute IDs for mainhand armor stats */
  @ApiStatus.Internal
  ResourceLocation OFFHAND_ARMOR = TConstruct.getResource("offhand_armor");

  /**
   * Adds attributes from this modifier's effect. Called whenever the item stack refreshes attributes, typically on equipping and unequipping.
   * It is important that you return the same list when equipping and unequipping the item.
   * <br>
   * Alternatives:
   * <ul>
   *   <li>{@link ToolStatsModifierHook}: Limited context, but can affect durability, mining level, and mining speed.</li>
   * </ul>
   * @param tool      Current tool instance
   * @param modifier  Modifier level
   * @param builder   Builder instance. Can use {@link Builder#isValid(EquipmentSlotGroup)} to check if an attribute is supported and {@link Builder#isValid(Holder)} to check if the attribute is supported to save calculations when invalid.
   */
  void addAttributes(ToolStackView tool, ModifierEntry modifier, Builder builder);

  /** Builder interface used in the hook. Left generic for the sake of weird hook callers. */
  interface Builder {
    /** Checks if the given slot group is valid for this builder. */
    boolean isValid(EquipmentSlotGroup slot);

    /** Checks if the given attribute is valid for this builder. */
    default boolean isValid(Holder<Attribute> attribute) {
      return true;
    }

    /** Gets a list of slots supported by this builder. Used notably by {@link slimeknights.tconstruct.library.modifiers.modules.behavior.AttributeModule} to iterate slot options. */
    List<EquipmentSlot> supportedSlots();

    /** Adds an entry to the builder if the slot group is valid. */
    Builder add(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot);

    /** Adds an entry to the builder if the slot group is valid. Saves creating an instance of {@link AttributeModifier} if invalid. */
    Builder add(Holder<Attribute> attribute, ResourceLocation id, double amount, Operation operation, EquipmentSlotGroup slot);
  }

  /** Standard builder that creates an {@link ItemAttributeModifiers}. Designed to be implemented inline. Like {@link ItemAttributeModifiers.Builder} but filters the valid slots. */
  abstract class AbstractBuilder implements Builder {
    private final ImmutableList.Builder<ItemAttributeModifiers.Entry> entries = ImmutableList.builder();
    @Getter @Accessors(fluent = true)
    private final List<EquipmentSlot> supportedSlots;

    public AbstractBuilder(EquipmentSlot... supportedSlots) {
      this.supportedSlots = List.of(supportedSlots);
    }

    @Override
    public Builder add(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
      if (isValid(slot) && isValid(attribute)) {
        this.entries.add(new ItemAttributeModifiers.Entry(attribute, modifier, slot));
      }
      return this;
    }

    @Override
    public Builder add(Holder<Attribute> attribute, ResourceLocation id, double amount, Operation operation, EquipmentSlotGroup slot) {
      if (isValid(slot) && isValid(attribute)) {
        this.entries.add(new ItemAttributeModifiers.Entry(attribute, new AttributeModifier(id, amount, operation), slot));
      }
      return this;
    }

    /** Builds the final instance */
    public ItemAttributeModifiers build() {
      // hide in the tooltip so we can run tooltip logic ourselves. saves the excessive number of times neo calls the default hook
      return new ItemAttributeModifiers(entries.build(), false);
    }
  }

  /**
   * Gets the modifiers using the given builder. Precondition: {@link ToolStackView#isBroken()} is false.
   * @param tool     Tool instance
   * @param builder  Builder instance, filled with any non-modifier attributes already such as those from tool stats.
   * @return  Map of attribute modifiers
   */
  static ItemAttributeModifiers getModifiers(ToolStackView tool, AbstractBuilder builder) {
    for (ModifierEntry entry : tool.getModifierList()) {
      entry.getHook(ModifierHooks.ATTRIBUTES).addAttributes(tool, entry, builder);
    }
    return builder.build();
  }

  /**
   * Gets attribute modifiers for a weapon with melee capability
   * @param tool  Tool instance
   * @return  Map of attribute modifiers
   */
  static ItemAttributeModifiers getHeld(ToolStackView tool) {
    if (tool.isBroken()) {
      return ItemAttributeModifiers.EMPTY;
    }

    // create builder allowing anything valid in hand
    AbstractBuilder builder = new AbstractBuilder(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND) {
      @Override
      public boolean isValid(EquipmentSlotGroup slot) {
        // want either main hand or offhand, no way to use test without some redundancy so just list options
        return slot == EquipmentSlotGroup.ANY || slot == EquipmentSlotGroup.MAINHAND || slot == EquipmentSlotGroup.OFFHAND || slot == EquipmentSlotGroup.HAND;
      }
    };

    // base melee stats - skip if not melee
    StatValues stats = tool.getStats();
    if (EntityInteractionModifierHook.isMeleeWeapon(tool)) {
      builder.add(Attributes.ATTACK_DAMAGE, Item.BASE_ATTACK_DAMAGE_ID, stats.get(ToolStats.ATTACK_DAMAGE), Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND);
      // base attack speed is 4, but our numbers start from 4
      builder.add(Attributes.ATTACK_SPEED, Item.BASE_ATTACK_SPEED_ID, stats.get(ToolStats.ATTACK_SPEED) - 4d, Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND);
    }

    // shields and slimestaffs can get armor
    if (tool.hasTag(TinkerTags.Items.ARMOR)) {
      double value = stats.get(ToolStats.ARMOR);
      if (value != 0) {
        builder.add(Attributes.ARMOR, MAINHAND_ARMOR, value, Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND);
        builder.add(Attributes.ARMOR, OFFHAND_ARMOR, value, Operation.ADD_VALUE, EquipmentSlotGroup.OFFHAND);
      }
      value = stats.get(ToolStats.ARMOR_TOUGHNESS);
      if (value != 0) {
        builder.add(Attributes.ARMOR_TOUGHNESS, MAINHAND_ARMOR, value, Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND);
        builder.add(Attributes.ARMOR_TOUGHNESS, OFFHAND_ARMOR, value, Operation.ADD_VALUE, EquipmentSlotGroup.OFFHAND);
      }
      value = stats.get(ToolStats.KNOCKBACK_RESISTANCE);
      if (value != 0) {
        builder.add(Attributes.KNOCKBACK_RESISTANCE, MAINHAND_ARMOR, value, Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND);
        builder.add(Attributes.KNOCKBACK_RESISTANCE, OFFHAND_ARMOR, value, Operation.ADD_VALUE, EquipmentSlotGroup.OFFHAND);
      }
    }
    // grab attributes for modifiers
    return getModifiers(tool, builder);
  }

  /** Merger that runs all hooks */
  record AllMerger(Collection<AttributesModifierHook> modules) implements AttributesModifierHook {
    @Override
    public void addAttributes(ToolStackView tool, ModifierEntry modifier, Builder builder) {
      for (AttributesModifierHook module : modules) {
        module.addAttributes(tool, modifier, builder);
      }
    }
  }
}
