package slimeknights.tconstruct.library.modifiers.modules.behavior;

import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.primitive.EnumLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.json.TinkerLoadables;
import slimeknights.tconstruct.library.json.math.ModifierFormula;
import slimeknights.tconstruct.library.json.math.ModifierFormula.FallbackFormula;
import slimeknights.tconstruct.library.json.variable.VariableFormula;
import slimeknights.tconstruct.library.json.variable.VariableFormulaLoadable;
import slimeknights.tconstruct.library.json.variable.tool.ToolFormula;
import slimeknights.tconstruct.library.json.variable.tool.ToolVariable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.EquipmentChangeModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition.ConditionalModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.context.EquipmentChangeContext;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Module to add an attribute to a tool.
 */
public record AttributeModule(ResourceLocation unique, Holder<Attribute> attribute, Operation operation, ToolFormula formula, Map<EquipmentSlot,ResourceLocation> slotIDs, TooltipStyle tooltipStyle, ModifierCondition<ToolStackView> condition) implements AttributesModifierHook, ModifierModule, EquipmentChangeModifierHook, TooltipModifierHook, ConditionalModule<ToolStackView> {
  /** Default variables */
  private static final String[] VARIABLES = { "level" };
  /** Loader for the variables */
  private static final RecordLoadable<ToolFormula> VARIABLE_LOADER = new VariableFormulaLoadable<>(ToolVariable.LOADER, VARIABLES, FallbackFormula.IDENTITY, (formula, variables, percent) -> new ToolFormula(formula, variables, VariableFormula.EMPTY_STRINGS));
  /* Default hook options */
  private static final List<ModuleHook<?>> ATTRIBUTE_HOOKS = HookProvider.<AttributeModule>defaultHooks(ModifierHooks.ATTRIBUTES);
  private static final List<ModuleHook<?>> TOOLTIP_HOOKS = HookProvider.<AttributeModule>defaultHooks(ModifierHooks.EQUIPMENT_CHANGE, ModifierHooks.TOOLTIP);
  private static final List<ModuleHook<?>> NO_TOOLTIP_HOOKS = HookProvider.<AttributeModule>defaultHooks(ModifierHooks.EQUIPMENT_CHANGE);
  /** Loader for the module */
  public static final RecordLoadable<AttributeModule> LOADER = RecordLoadable.create(
    new AttributeUniqueField<>(AttributeModule::unique),
    Loadables.ATTRIBUTE.requiredField("attribute", AttributeModule::attribute),
    TinkerLoadables.OPERATION.requiredField("operation", AttributeModule::operation),
    VARIABLE_LOADER.directField(AttributeModule::formula),
    TinkerLoadables.EQUIPMENT_SLOT_SET.requiredField("slots", m -> m.slotIDs.keySet()),
    TooltipStyle.LOADABLE.defaultField("tooltip_style", TooltipStyle.ATTRIBUTE, AttributeModule::tooltipStyle),
    ModifierCondition.TOOL_FIELD,
    (unique, attribute, operation, amount, slots, tooltipStyle, condition) -> new AttributeModule(unique, attribute, operation, amount, slotsToIDs(unique, slots), tooltipStyle, condition));

  /** Gets the UUID from a name */
  public static ResourceLocation getID(ResourceLocation base, EquipmentSlot slot) {
    return base.withSuffix('_' + slot.getSerializedName());
  }

  /** Converts a list of slots to an array of UUIDs at each index */
  public static Map<EquipmentSlot,ResourceLocation> slotsToIDs(ResourceLocation name, Collection<EquipmentSlot> slots) {
    Map<EquipmentSlot,ResourceLocation> map = new EnumMap<>(EquipmentSlot.class);
    for (EquipmentSlot slot : slots) {
      map.put(slot, getID(name, slot));
    }
    return map;
  }

  /** @apiNote Internal constructor, use {@link #builder(Holder, Operation)} */
  @Internal
  public AttributeModule {}

  /** Gets the UUID for this slot */
  @Nullable
  private ResourceLocation getID(EquipmentSlot slot) {
    return slotIDs.get(slot);
  }

  /** Creates an attribute for the given slot */
  @Nullable
  private AttributeModifier createModifier(ToolStackView tool, ModifierEntry modifier, EquipmentSlot slot) {
    ResourceLocation id = getID(slot);
    if (id != null) {
      float value = formula.apply(tool, modifier);
      if (value != 0) {
        return new AttributeModifier(id, value, operation);
      }
    }
    return null;
  }

  @Override
  public void addAttributes(ToolStackView tool, ModifierEntry modifier, AttributesModifierHook.Builder builder) {
    if (condition.matches(tool, modifier) && builder.isValid(attribute)) {
      // figure out if any slot we handle is supported in the builder
      // saves computing an expensive formula if its going to be unused
      boolean isSupported = false;
      for (EquipmentSlot slot : builder.supportedSlots()) {
        if (getID(slot) != null) {
          isSupported = true;
          break;
        }
      }
      // if supported, compute formula and add to all supported stats
      if (isSupported) {
        float value = formula.apply(tool, modifier);
        if (value != 0) {
          for (EquipmentSlot slot : builder.supportedSlots()) {
            ResourceLocation id = getID(slot);
            if (id != null) {
              // if the group is invalid, builder will ignore it without any allocation
              builder.add(attribute, id, value, operation, EquipmentSlotGroup.bySlot(slot));
            }
          }
        }
      }
    }
  }

  /* Equipment change approach, for when you wish to not show the attribute in the tooltip */
  @Override
  public void onEquip(ToolStackView tool, ModifierEntry modifier, EquipmentChangeContext context) {
    if (condition.matches(tool, modifier)) {
      AttributeInstance instance = context.getEntity().getAttribute(attribute);
      if (instance != null) {
        // TODO: move this to a separate module?
        AttributeModifier attributeModifier = createModifier(tool, modifier, context.getChangedSlot());
        if (attributeModifier != null) {
          // for safety, remove it already there
          instance.removeModifier(attributeModifier.id());
          instance.addTransientModifier(attributeModifier);
        }
      }
    }
  }

  @Override
  public void onUnequip(ToolStackView tool, ModifierEntry modifier, EquipmentChangeContext context) {
    if (condition.matches(tool, modifier)) {
      ResourceLocation id = getID(context.getChangedSlot());
      if (id != null) {
        AttributeInstance instance = context.getEntity().getAttribute(attribute);
        if (instance != null) {
          instance.removeModifier(id);
        }
      }
    }
  }

  /** Adds the tooltip for the given attribute */
  public static void addTooltip(Modifier modifier, Holder<Attribute> attribute, Operation operation, TooltipStyle tooltipStyle, float amount, ResourceLocation id, List<Component> tooltip) {
    switch (tooltipStyle) {
      case ATTRIBUTE -> tooltip.add(attribute.value().toComponent(new AttributeModifier(id, amount, operation), TooltipFlag.NORMAL));
      case BOOST -> TooltipModifierHook.addFlatBoost(modifier, Component.translatable(attribute.value().getDescriptionId()), amount, tooltip);
      case PERCENT -> TooltipModifierHook.addPercentBoost(modifier, Component.translatable(attribute.value().getDescriptionId()), amount, tooltip);
    }
  }

  @Override
  public void addTooltip(ToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
    if (condition.matches(tool, modifier)) {
      float value = formula.apply(tool, modifier);
      if (value != 0) {
        addTooltip(modifier.getModifier(), attribute, operation, tooltipStyle, value, unique, tooltip);
      }
    }
  }

  @Override
  public List<ModuleHook<?>> getDefaultHooks() {
    if (tooltipStyle == TooltipStyle.ATTRIBUTE) {
      return ATTRIBUTE_HOOKS;
    }
    if (tooltipStyle == TooltipStyle.NONE) {
      return NO_TOOLTIP_HOOKS;
    }
    return TOOLTIP_HOOKS;
  }

  @Override
  public RecordLoadable<AttributeModule> getLoader() {
    return LOADER;
  }

  /** Module tooltip styles */
  public enum TooltipStyle {
    ATTRIBUTE, NONE, BOOST, PERCENT;

    public static final EnumLoadable<TooltipStyle> LOADABLE = new EnumLoadable<>(TooltipStyle.class);
  }


  /** Creates a new builder instance */
  public static Builder builder(Holder<Attribute> attribute, Operation operation) {
    return new Builder(attribute, operation);
  }

  @Accessors(fluent = true)
  public static class Builder extends VariableFormula.Builder<Builder,AttributeModule,ToolVariable> {
    /** All armor slots excluding {@link EquipmentSlot#BODY} as its just clutter. */
    public static final EquipmentSlot[] HUMANOID_SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    protected final Holder<Attribute> attribute;
    protected final Operation operation;
    @Setter
    protected ResourceLocation unique = null;
    private EquipmentSlot[] slots = HUMANOID_SLOTS;
    /** Tooltip style override. If set, switches from item stack attributes to equipment change attributes and shows modifier style tooltips. */
    @Setter
    private TooltipStyle tooltipStyle = TooltipStyle.ATTRIBUTE;

    protected Builder(Holder<Attribute> attribute, Operation operation) {
      super(VARIABLES);
      this.attribute = attribute;
      this.operation = operation;
    }

    /** Adds the given slots to this builder */
    public Builder slots(EquipmentSlot... slots) {
      this.slots = slots;
      return this;
    }

    /** @deprecated use {@link #tooltipStyle(TooltipStyle)} */
    @Deprecated
    @Override
    public Builder percent() {
      tooltipStyle = TooltipStyle.PERCENT;
      return this;
    }

    @Override
    protected AttributeModule build(ModifierFormula formula) {
      return new AttributeModule(unique, attribute, operation, new ToolFormula(formula, variables), slotsToIDs(unique, List.of(slots)), tooltipStyle, condition);
    }
  }
}
