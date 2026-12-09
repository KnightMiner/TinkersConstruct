package slimeknights.tconstruct.library.tools.helper;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.TinkerData;
import slimeknights.tconstruct.library.TinkerEffects;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.EntityLootEnchantmentModifierHook;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.component.ModifierEntries;

import javax.annotation.Nullable;

/**
 * Logic to handle the looting event for all main tinker tools
 */
public class ModifierLootingHandler {
  private static boolean init = false;

  /** Initializes this listener */
  @Internal
  public static void init() {
    if (init) {
      return;
    }
    init = true;
    // we overwrite looting values from vanilla in a couple cases, but mod effects that globally boost looting (like Mantle) should still boost us
    NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, ModifierLootingHandler::onLooting);
  }

  /**
   * Sets the hand used for looting, so the tool is fetched from the proper slot.
   * @param entity    Player to set
   * @param slotType  Slot type
   */
  public static void setLootingSlot(LivingEntity entity, EquipmentSlot slotType) {
    entity.setData(TinkerData.LOOTING_SLOT, slotType);
  }

  /** Gets the slot to use for looting */
  public static EquipmentSlot getLootingSlot(@Nullable LivingEntity entity) {
    return entity != null ? entity.getData(TinkerData.LOOTING_SLOT) : EquipmentSlot.MAINHAND;
  }

  /** Applies the looting bonus for modifiers */
  private static void onLooting(EnchantedEntityLootEvent event) {
    // must be an attacker with our tool
    DamageSource damageSource = event.getDamageSource();
    LivingEntity target = event.getEntity();
    Holder<Enchantment> enchantment = event.getEnchantment();

    // bleeding kills use the level of the effect
    if (damageSource.is(TinkerDamageTypes.BLEEDING)) {
      // bleeding only cares about looting
      if (enchantment.is(Enchantments.LOOTING)) {
        event.setEnchantmentLevel(Math.max(0, TinkerEffects.getAmplifier(target, TinkerEffects.bleeding)));
      }
      return;
    }

    // otherwise, use the proper tool
    int level = event.getEnchantmentLevel();
    boolean wasProjectile = false;
    if (damageSource.getDirectEntity() instanceof Projectile projectile) {
      ModifierEntries modifiers = EntityModifierCapability.getOrEmpty(projectile);
      // no modifiers mean its not a projectile we fired, so just defer to dumb vanilla behavior of whatever looting
      if (!modifiers.isEmpty()) {
        wasProjectile = true;
        // reset level to 0, don't care about the main tool
        for (ModifierEntry entry : modifiers) {
          level = entry.getHook(ModifierHooks.PROJECTILE_ENCHANTMENT).projectileEnchantmentLevel(projectile, modifiers, entry, target, damageSource, enchantment, level);
        }
      }
    }
    // not an arrow? means the held tool is to blame
    Entity source = damageSource.getEntity();
    if (source instanceof LivingEntity holder) {
      // determine who is in charge of the looting, assuming it's not already claimed by the projectile
      EquipmentSlot slotType = null;
      // the base looting level is handled by a constant enchantment module
      // but that only works if it's in the main hand, correct it for being in another slot
      if (!wasProjectile) {
        slotType = getLootingSlot(holder);
        ItemStack held = holder.getItemBySlot(slotType);
        if (held.is(TinkerTags.Items.MODIFIABLE) && slotType != EquipmentSlot.MAINHAND) {
          level = held.getEnchantmentLevel(enchantment);
        }
      }

      // iterate the context for conditional levels
      level = EntityLootEnchantmentModifierHook.getEnchantmentLevel(holder, slotType, target, damageSource, enchantment, level);
    }
    // update the level, may be from equipment or projectiles
    // on the chance neither ran, this should result in no change
    event.setEnchantmentLevel(Math.max(0, level));
  }
}
