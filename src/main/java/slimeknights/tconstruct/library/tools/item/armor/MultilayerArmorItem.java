package slimeknights.tconstruct.library.tools.item.armor;

import lombok.Getter;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import slimeknights.tconstruct.library.tools.definition.ArmorDefinition;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.tools.TinkerTools;

/**
 * Armor model that applies multiple texture layers in order
 * Need to register the client component {@link slimeknights.tconstruct.library.client.armor.ArmorModelManager.ArmorModelDispatcher} in {@link net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent}.
 */
public class MultilayerArmorItem extends ModifiableArmorItem {
  @Getter
  private final Holder<SoundEvent> equipSound;
  public MultilayerArmorItem(ArmorDefinition armor, Type slot, Holder<SoundEvent> equipSound, Properties properties) {
    super(TinkerTools.dummyArmorMaterial, armor, slot, properties);
    this.equipSound = equipSound;
  }

  public MultilayerArmorItem(Type slot, ToolDefinition toolDefinition, Holder<SoundEvent> equipSound, Properties properties) {
    super(TinkerTools.dummyArmorMaterial, slot, toolDefinition, properties);
    this.equipSound = equipSound;
  }
}
