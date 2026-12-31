package slimeknights.tconstruct.tools.modules.ranged.common;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.json.LevelingValue;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.entity.ProjectileWithKnockback;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition.ConditionalModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;

import javax.annotation.Nullable;
import java.util.List;

/** Module implementing the punch modifier using {@link ProjectileWithKnockback} and {@link Enchantments#PUNCH} */
public record PunchModule(LevelingValue amount, ModifierCondition<ToolStackView> condition) implements ModifierModule, ProjectileShootModifierHook, EnchantmentModifierHook, ConditionalModule<ToolStackView> {
  private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<PunchModule>defaultHooks(ModifierHooks.PROJECTILE_LAUNCH, ModifierHooks.PROJECTILE_SHOT, ModifierHooks.ENCHANTMENTS);
  public static final RecordLoadable<PunchModule> LOADER = RecordLoadable.create(LevelingValue.LOADABLE.directField(PunchModule::amount), ModifierCondition.TOOL_FIELD, PunchModule::new);

  @Override
  public RecordLoadable<PunchModule> getLoader() {
    return LOADER;
  }

  @Override
  public List<ModuleHook<?>> getDefaultHooks() {
    return DEFAULT_HOOKS;
  }

  @Override
  public void onProjectileShoot(ToolStackView tool, ModifierEntry modifier, @Nullable LivingEntity shooter, ItemStack ammo, Projectile projectile, @Nullable AbstractArrow arrow, boolean primary) {
    if (condition.matches(tool, modifier)) {
      float amount = this.amount.compute(modifier.getEffectiveLevel());
      if (amount > 0 && projectile instanceof ProjectileWithKnockback withKnockback) {
        withKnockback.addKnockback(amount);
      }
    }
  }

  @Override
  public int updateEnchantmentLevel(ToolStackView tool, ModifierEntry modifier, Holder<Enchantment> enchantment, int level) {
    if (enchantment.is(Enchantments.PUNCH) && condition.matches(tool, modifier)) {
      float amount = this.amount.compute(modifier.getEffectiveLevel());
      if (amount >= 0.5f) {
        level += Math.round(amount);
      }
    }
    return level;
  }

  @Override
  public void updateEnchantments(ToolStackView tool, ModifierEntry modifier, HolderLookup.RegistryLookup<Enchantment> lookup, ItemEnchantments.Mutable enchantments) {
    // vanilla arrows no longer have a setter for knockback, so spoof the enchantment
    // tinkers arrows skip the enchantment lookup and implement the interface so the onProjectileShoot logic will handle them
    // if you want to replace the enchantment with something that more accurately matches your custom punch modifier leveling, simply add this module without the enchantments hook
    if (condition.matches(tool, modifier)) {
      float amount = this.amount.compute(modifier.getEffectiveLevel());
      if (amount >= 0.5f) {
        EnchantmentModifierHook.addEnchantment(enchantments, lookup.getOrThrow(Enchantments.PUNCH), Math.round(amount));
      }
    }
  }
}
