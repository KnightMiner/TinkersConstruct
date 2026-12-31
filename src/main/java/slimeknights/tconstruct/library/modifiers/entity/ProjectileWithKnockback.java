package slimeknights.tconstruct.library.modifiers.entity;

/** Interface for projectiles to receive knockback from the modifier */
public interface ProjectileWithKnockback {
  /** Key in entity NBT to save knockback */
  String KEY_KNOCKBACK = "knockback";

  /** Adds the given knockback amount. Called by {@link slimeknights.tconstruct.tools.modules.ranged.common.PunchModule} */
  void addKnockback(float amount);
}
