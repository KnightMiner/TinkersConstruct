package slimeknights.tconstruct.library.utils;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.library.TinkerData;

import javax.annotation.Nullable;

/** Logic for entities bouncing */
public class SlimeBounceHandler {
  private SlimeBounceHandler() {}

  /** Registers event handlers */
  public static void init() {
    NeoForge.EVENT_BUS.addListener(SlimeBounceHandler::onLivingTick);
  }

  /**
   * Preserves entity air momentum
   * @param entity  Entity to bounce
   */
  public static void addBounceHandler(LivingEntity entity) {
    addBounceHandler(entity, null);
  }

  /**
   * Causes the entity to bounce, needed because the fall event will reset motion afterwards
   * @param entity  Entity to bounce
   * @param bounce  Bounce amount
   */
  public static void addBounceHandler(LivingEntity entity, @Nullable Vec3 bounce) {
    // no fake players PlayerTick event
    if (!(entity instanceof FakePlayer)) {
      // update bounce info
      entity.getData(TinkerData.BOUNCE_INFO).update(entity, bounce);
    }
  }

  /** Called on living tick to preserve momentum and bounce */
  private static void onLivingTick(EntityTickEvent.Pre event) {
    // TODO: does using the POST event simplify this at all?
    Entity entity = event.getEntity();
    LivingEntity living = entity instanceof LivingEntity l ? l : null;
    BounceInfo info = entity.getData(TinkerData.BOUNCE_INFO);

    // if we have info for this entity, time to work
    if (info.active) {
      // if flying, nothing to do
      if (entity.isSpectator() || (living != null && living.isFallFlying())) {
        info.reset();
        return;
      }

      // if it's the bounce tick, time to bounce. This is to circumvent the logic that resets y motion after landing
      if (entity.tickCount == info.bounceTick) {
        if (info.bounce != null) {
          entity.setDeltaMovement(info.bounce);
          info.bounce = null;
        }
        info.bounceTick = 0;
      }

      boolean isInAir = !entity.onGround() && !entity.isInWater() && (living == null || !living.onClimbable());

      // preserve motion
      if (isInAir && info.lastMagSq > 0) {
        // figure out how much motion has reduced
        Vec3 motion = entity.getDeltaMovement();
        double motionSq = motion.x * motion.x + motion.z * motion.z;
        // if not moving, cancel velocity preserving in 5 ticks
        if (motionSq == 0) {
          if (info.stopMagTick == 0) {
            info.stopMagTick = entity.tickCount + 5;
          } else if (entity.tickCount > info.stopMagTick) {
            info.lastMagSq = 0;
          }
        } else if (motionSq < info.lastMagSq) {
          info.stopMagTick = 0;
          // preserve 95% of former speed
          double boost = Math.sqrt(info.lastMagSq / motionSq) * 0.975f;
          if (boost > 1) {
            entity.setDeltaMovement(motion.x * boost, motion.y, motion.z * boost);
            entity.hasImpulse = true;
            info.lastMagSq = info.lastMagSq * 0.975f * 0.975f;
            // play sound if we had a big angle change
            double newAngle = Mth.atan2(motion.z, motion.x);
            if (Math.abs(newAngle - info.lastAngle) > 1) {
              entity.playSound(Sounds.SLIMY_BOUNCE.getSound(), 1.0f, 1.0f);
            }
            info.lastAngle = newAngle;
          } else {
            info.lastMagSq = motionSq;
            info.lastAngle = Mth.atan2(motion.z, motion.x);
          }
        }
      }

      // timing the effect out
      if (info.wasInAir && !isInAir) {
        if (info.endHandler == 0) {
          info.endHandler = entity.tickCount + 5;
        } else if (entity.tickCount > info.endHandler) {
          info.reset();
        }
      } else {
        info.endHandler = 0;
        info.wasInAir = true;
      }
    }
  }

  /** Data class to keep track of bouncing info for an entity */
  @Internal
  public static class BounceInfo {
    private boolean active = false;
    /** Velocity the entity should have, unused if null */
    @Nullable
    private Vec3 bounce;
    /** Time to update the entities velocity */
    private int bounceTick;
    /** Tick to stop entity magnitude changes */
    private int stopMagTick;
    /** Magnitude of the X/Z motion last tick */
    private double lastMagSq;
    /** If true, the entity was in air last tick */
    private boolean wasInAir = false;
    /** Time when motion should stop */
    private int endHandler = 0;
    /** Last angle of motion, used for sound effects */
    private double lastAngle;

    /** Resets the data to default */
    private void reset() {
      this.active = false;
      this.bounce = null;
      this.stopMagTick = 0;
      this.wasInAir = false;
      this.endHandler = 0;
      this.lastAngle = 0;
    }

    /** Updates the bounce data based on the given arguments */
    private void update(LivingEntity entity, @Nullable Vec3 bounce) {
      if (bounce != null) {
        // add one to the tick as there is a 1 tick delay between falling and ticking for many entities
        this.bounceTick = entity.tickCount + 1;
      } else if (!active) {
        this.bounceTick = 0;
      }
      // if already active, skip updates when given a null bounce
      if (!active || bounce != null) {
        this.bounce = bounce;
        Vec3 motion = entity.getDeltaMovement();
        this.lastMagSq = motion.x * motion.x + motion.z * motion.z;
        // update angle if currently active
        if (active) {
          this.lastAngle = Mth.atan2(motion.z, motion.x);
        }
      }
      active = true;
    }
  }
}
