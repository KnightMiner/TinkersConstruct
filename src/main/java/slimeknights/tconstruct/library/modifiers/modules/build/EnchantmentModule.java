package slimeknights.tconstruct.library.modifiers.modules.build;

import com.google.common.collect.ImmutableSet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.mantle.data.predicate.block.BlockPredicate;
import slimeknights.mantle.data.predicate.damage.DamageSourcePredicate;
import slimeknights.mantle.data.predicate.entity.EntityPredicate;
import slimeknights.mantle.data.predicate.entity.LivingEntityPredicate;
import slimeknights.tconstruct.library.TinkerData;
import slimeknights.tconstruct.library.json.LevelingInt;
import slimeknights.tconstruct.library.json.TinkerLoadables;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.EntityLootEnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockHarvestModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.HarvestEnchantmentsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileEnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.util.BooleanPredicate;
import slimeknights.tconstruct.library.modifiers.modules.util.LevelingIntModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition.ConditionalModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModuleBuilder;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.component.ModifierEntries;
import slimeknights.tconstruct.library.tools.component.SetComponent;
import slimeknights.tconstruct.library.tools.context.EntityLootContext;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;

import java.util.List;
import java.util.Set;

/** Modules that add enchantments to a tool. */
public interface EnchantmentModule extends ModifierModule, LevelingIntModule, ConditionalModule<ToolStackView> {
  /* Common fields */
  LoadableField<Holder<Enchantment>,EnchantmentModule> ENCHANTMENT = Loadables.ENCHANTMENT.requiredField("name", EnchantmentModule::enchantment);
  LoadableField<IJsonPredicate<BlockState>,EnchantmentModule> BLOCK = BlockPredicate.LOADER.defaultField("block", EnchantmentModule::block);
  LoadableField<IJsonPredicate<LivingEntity>,EnchantmentModule> HOLDER = LivingEntityPredicate.LOADER.defaultField("holder", EnchantmentModule::holder);

  /** Gets the enchantment for this module */
  Holder<Enchantment> enchantment();

  /** Gets the block predicate, will be {@link BlockPredicate#ANY} for {@link Constant} */
  default IJsonPredicate<BlockState> block() {
    return BlockPredicate.ANY;
  }

  /** Gets the holder predicate, will be {@link LivingEntityPredicate#ANY} for {@link Constant} */
  default IJsonPredicate<LivingEntity> holder() {
    return LivingEntityPredicate.ANY;
  }

  /**
   * Creates a builder for a constant enchantment
   */
  static Builder builder(Holder<Enchantment> enchantment) {
    return new Builder(enchantment);
  }

  /**
   * Shared builder instance
   */
  @SuppressWarnings("unused") // API
  @Setter
  @Accessors(fluent = true)
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  class Builder extends ModuleBuilder.Stack<Builder> {
    private final Holder<Enchantment> enchantment;
    private LevelingInt level = LevelingInt.LEVEL;
    private IJsonPredicate<BlockState> block = BlockPredicate.ANY;
    /** Holder predicate for {@link EntityLoot} and {@link ArmorHarvest} */
    private IJsonPredicate<LivingEntity> holder = LivingEntityPredicate.ANY;
    /** Target predicate for {@link EntityLoot} and {@link ProjectileLoot} */
    private IJsonPredicate<LivingEntity> target = LivingEntityPredicate.ANY;
    /** Damage source predicate for {@link EntityLoot} and {@link ProjectileLoot} */
    private IJsonPredicate<DamageSource> damageSource = DamageSourcePredicate.ANY;
    /** Applicable slots for {@link EntityLoot} and {@link ArmorHarvest} */
    private EquipmentSlot[] slots = EquipmentSlot.values();

    /** Sets the level in the builder */
    public Builder level(LevelingInt level) {
      this.level = level;
      return this;
    }

    /** Builds a module for a constant enchantment */
    public Constant constant() {
      if (block != BlockPredicate.ANY || holder != LivingEntityPredicate.ANY) {
        throw new IllegalStateException("Cannot build a constant enchantment module with block or holder conditions");
      }
      return new Constant(enchantment, level, condition);
    }

    /**
     * Creates a new main hand harvest module
     * @param key  Key to use for checking conditions, needs to be unique. Recommend suffixing the modifier ID (using the modifier ID will conflict with incremental)
     * @return  Module instance
     */
    public MainHandHarvest mainHandHarvest(ResourceLocation key) {
      return new MainHandHarvest(enchantment, level, condition, key, block, holder);
    }

    /**
     * Creates a new armor harvest module
     * @param slots  Slots to allow this to run
     * @return  Module instance
     */
    public ArmorHarvest armorHarvest(EquipmentSlot... slots) {
      if (slots.length == 0) {
        throw new IllegalArgumentException("Must have at least 1 slot");
      }
      // immutable set preserves insertion order
      Set<EquipmentSlot> set = ImmutableSet.copyOf(slots);
      if (set.contains(EquipmentSlot.MAINHAND)) {
        throw new IllegalArgumentException("Cannot create armor harvest for the main hand slot");
      }
      return new ArmorHarvest(enchantment, level, condition, set, block, holder);
    }

    /** Creates a new armor harvest module with the default slots */
    public ArmorHarvest armorHarvest() {
      return armorHarvest(HarvestEnchantmentsModifierHook.APPLICABLE_SLOTS);
    }

    /** Creates a new entity loot module with the given slot matching */
    public EntityLoot entityLoot(BooleanPredicate matchSlot) {
      if (block != BlockPredicate.ANY) {
        throw new IllegalStateException("Cannot build a entity loot enchantment module with block conditions");
      }
      return new EntityLoot(enchantment, level, condition, ImmutableSet.copyOf(slots), holder, target, damageSource, matchSlot);
    }

    /** Creates a new projectile loot module with the entity predicate */
    public ProjectileLoot projectileLoot(IJsonPredicate<Entity> projectile) {
      if (block != BlockPredicate.ANY || holder != LivingEntityPredicate.ANY) {
        throw new IllegalStateException("Cannot build a projectile loot enchantment module with block or holder conditions");
      }
      return new ProjectileLoot(enchantment, level, projectile, target, damageSource);
    }

    /** Creates a new projectile loot module */
    public ProjectileLoot projectileLoot() {
      return projectileLoot(EntityPredicate.ANY);
    }
  }

  /** Implementation of a simple constant enchantment for the current tool */
  @Accessors(fluent = true)
  @Getter
  @RequiredArgsConstructor(access = AccessLevel.PROTECTED)
  class Constant implements EnchantmentModule, EnchantmentModifierHook {
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<Constant>defaultHooks(ModifierHooks.ENCHANTMENTS);
    public static final RecordLoadable<Constant> LOADER = RecordLoadable.create(ENCHANTMENT, LevelingIntModule.FIELD, ModifierCondition.TOOL_FIELD, Constant::new);
    private final Holder<Enchantment> enchantment;
    private final LevelingInt level;
    private final ModifierCondition<ToolStackView> condition;

    @Override
    public int updateEnchantmentLevel(ToolStackView tool, ModifierEntry modifier, Holder<Enchantment> enchantment, int level) {
      if (enchantment.equals(this.enchantment()) && condition().matches(tool, modifier)) {
        level += getLevel(modifier);
      }
      return level;
    }

    @Override
    public void updateEnchantments(ToolStackView tool, ModifierEntry modifier, HolderLookup.RegistryLookup<Enchantment> lookup, ItemEnchantments.Mutable enchantments) {
      if (condition().matches(tool, modifier)) {
        EnchantmentModifierHook.addEnchantment(enchantments, this.enchantment(), getLevel(modifier));
      }
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
      return DEFAULT_HOOKS;
    }

    @Override
    public RecordLoadable<Constant> getLoader() {
      return LOADER;
    }
  }

  /**
   * Enchantment module that can condition on the block mined or the entity mining.
   * Exists as {@link HarvestEnchantmentsModifierHook} does not currently run on the main hand. TODO 1.21: update it to run on mainhand.
   */
  record MainHandHarvest(Holder<Enchantment> enchantment, LevelingInt level, ModifierCondition<ToolStackView> condition, ResourceLocation conditionFlag, IJsonPredicate<BlockState> block, IJsonPredicate<LivingEntity> holder) implements EnchantmentModule, EnchantmentModifierHook, BlockHarvestModifierHook {
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<MainHandHarvest>defaultHooks(ModifierHooks.ENCHANTMENTS, ModifierHooks.BLOCK_HARVEST);
    public static final RecordLoadable<MainHandHarvest> LOADER = RecordLoadable.create(ENCHANTMENT, LevelingIntModule.FIELD, ModifierCondition.TOOL_FIELD, Loadables.RESOURCE_LOCATION.requiredField("condition_flag", MainHandHarvest::conditionFlag), BLOCK, HOLDER, MainHandHarvest::new);

    /** @apiNote use {@link Builder#mainHandHarvest(ResourceLocation)} */
    @Internal
    public MainHandHarvest {}

    @Override
    public void startHarvest(ToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
      if (condition.matches(tool, modifier) && block.matches(context.getState()) && holder.matches(context.getLiving())) {
        SetComponent.add(tool, TinkerData.TRANSIENT_FLAGS, conditionFlag);
      }
      BlockHarvestModifierHook.super.startHarvest(tool, modifier, context);
    }

    @Override
    public void finishHarvest(ToolStackView tool, ModifierEntry modifier, ToolHarvestContext context, int harvested) {
      SetComponent.remove(tool, TinkerData.TRANSIENT_FLAGS, conditionFlag);
    }

    @Override
    public int updateEnchantmentLevel(ToolStackView tool, ModifierEntry modifier, Holder<Enchantment> enchantment, int level) {
      if (enchantment.equals(this.enchantment) && SetComponent.get(tool, TinkerData.TRANSIENT_FLAGS).contains(conditionFlag)) {
        level += getLevel(modifier);
      }
      return level;
    }

    @Override
    public void updateEnchantments(ToolStackView tool, ModifierEntry modifier, HolderLookup.RegistryLookup<Enchantment> lookup, ItemEnchantments.Mutable enchantments) {
      if (SetComponent.get(tool, TinkerData.TRANSIENT_FLAGS).contains(conditionFlag)) {
        EnchantmentModifierHook.addEnchantment(enchantments, this.enchantment, getLevel(modifier));
      }
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
      return DEFAULT_HOOKS;
    }

    @Override
    public RecordLoadable<MainHandHarvest> getLoader() {
      return LOADER;
    }
  }

  /**
   * Enchantment module that can condition on the block mined or the entity mining on armor. Requires the harvesting be done with a tinker tool.
   * TODO 1.21: rename to conditional harvest. The slot filter lets us avoid double applying to a constant enchantment harvest tool.
   */
  record ArmorHarvest(Holder<Enchantment> enchantment, LevelingInt level, ModifierCondition<ToolStackView> condition, Set<EquipmentSlot> slots, IJsonPredicate<BlockState> block, IJsonPredicate<LivingEntity> holder) implements EnchantmentModule, HarvestEnchantmentsModifierHook {
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<ArmorHarvest>defaultHooks(ModifierHooks.HARVEST_ENCHANTMENTS);
    public static final RecordLoadable<ArmorHarvest> LOADER = RecordLoadable.create(ENCHANTMENT, LevelingIntModule.FIELD, ModifierCondition.TOOL_FIELD, TinkerLoadables.EQUIPMENT_SLOT_SET.requiredField("slots", ArmorHarvest::slots), BLOCK, HOLDER, ArmorHarvest::new);

    /** @apiNote use {@link Builder#armorHarvest(EquipmentSlot...)} */
    @Internal
    public ArmorHarvest {}

    @Override
    public void updateHarvestEnchantments(ToolStackView tool, ModifierEntry modifier, ToolHarvestContext context, EquipmentContext equipment, EquipmentSlot slot, ItemEnchantments.Mutable enchantments) {
      if (slots.contains(slot) && condition.matches(tool, modifier) && block.matches(context.getState()) && holder.matches(context.getLiving())) {
        EnchantmentModifierHook.addEnchantment(enchantments, enchantment, getLevel(modifier));
      }
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
      return DEFAULT_HOOKS;
    }

    @Override
    public RecordLoadable<ArmorHarvest> getLoader() {
      return LOADER;
    }
  }

  /** Enchantment applying during {@link net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent}. */
  record EntityLoot(Holder<Enchantment> enchantment, LevelingInt level, ModifierCondition<ToolStackView> condition, Set<EquipmentSlot> slots, IJsonPredicate<LivingEntity> holder, IJsonPredicate<LivingEntity> target, IJsonPredicate<DamageSource> damageSource, BooleanPredicate matchSlot) implements EnchantmentModule, EntityLootEnchantmentModifierHook {
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<EntityLoot>defaultHooks(ModifierHooks.ENTITY_LOOT_ENCHANTMENT);
    public static final RecordLoadable<EntityLoot> LOADER = RecordLoadable.create(ENCHANTMENT, LevelingIntModule.FIELD, ModifierCondition.TOOL_FIELD,
      TinkerLoadables.EQUIPMENT_SLOT_SET.requiredField("slots", EntityLoot::slots),
      HOLDER, LivingEntityPredicate.LOADER.defaultField("target", EntityLoot::target),
      DamageSourcePredicate.LOADER.defaultField("damage_source", EntityLoot::damageSource),
      BooleanPredicate.LOADABLE.defaultField("match_slot", BooleanPredicate.ALWAYS, false, EntityLoot::matchSlot),
      EntityLoot::new);

    /** @apiNote use {@link Builder#entityLoot(BooleanPredicate)} */
    @Internal
    public EntityLoot {}

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
      return DEFAULT_HOOKS;
    }

    @Override
    public RecordLoadable<EntityLoot> getLoader() {
      return LOADER;
    }

    @Override
    public int lootEnchantmentLevel(ToolStackView tool, ModifierEntry modifier, EntityLootContext context, EquipmentSlot slot, Holder<Enchantment> enchantment, int level) {
      if (this.enchantment.equals(enchantment) && condition.matches(tool, modifier) && matchSlot.test(slot == context.getLootingSlot()) && slots.contains(slot) && holder.matches(context.getEntity()) && damageSource.matches(context.getDamageSource()) && target.matches(context.getEntity())) {
        level += getLevel(modifier);
      }
      return level;
    }
  }

  /** Enchantment applying during {@link net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent}. */
  record ProjectileLoot(Holder<Enchantment> enchantment, LevelingInt level, IJsonPredicate<Entity> projectile, IJsonPredicate<LivingEntity> target, IJsonPredicate<DamageSource> damageSource) implements EnchantmentModule, ProjectileEnchantmentModifierHook {
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<EntityLoot>defaultHooks(ModifierHooks.ENTITY_LOOT_ENCHANTMENT);
    public static final RecordLoadable<ProjectileLoot> LOADER = RecordLoadable.create(ENCHANTMENT, LevelingIntModule.FIELD,
      EntityPredicate.LOADER.defaultField("projectile", ProjectileLoot::projectile),
      LivingEntityPredicate.LOADER.defaultField("target", ProjectileLoot::target),
      DamageSourcePredicate.LOADER.defaultField("damage_source", ProjectileLoot::damageSource),
      ProjectileLoot::new);

    /** @apiNote use {@link Builder#projectileLoot(IJsonPredicate)} */
    @Internal
    public ProjectileLoot {}

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
      return DEFAULT_HOOKS;
    }

    @Override
    public RecordLoadable<ProjectileLoot> getLoader() {
      return LOADER;
    }

    @Override
    public ModifierCondition<ToolStackView> condition() {
      return ModifierCondition.ANY_TOOL;
    }

    @Override
    public int projectileEnchantmentLevel(Projectile projectile, ModifierEntries modifiers, ModifierEntry modifier, LivingEntity target, DamageSource damageSource, Holder<Enchantment> enchantment, int level) {
      if (this.enchantment.equals(enchantment) && this.projectile.matches(projectile) && this.target.matches(target) && this.damageSource.matches(damageSource)) {
        level += getLevel(modifier);
      }
      return level;
    }
  }
}
