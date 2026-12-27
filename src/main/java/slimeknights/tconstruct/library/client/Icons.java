package slimeknights.tconstruct.library.client;

import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.client.screen.element.TextureElement;
import slimeknights.tconstruct.TConstruct;

/** TODO: move these all to GUI sprites. */
@Deprecated
public interface Icons {
  ResourceLocation ICONS = TConstruct.getResource("textures/gui/icons.png");

  TextureElement PATTERN = new TextureElement(ICONS, 0, 18 * 12, 18, 18, 256, 256);
  TextureElement INGOT = PATTERN.move(18 * 3, 18 * 13, 18, 18);
  TextureElement BUTTON = PATTERN.move(180, 216, 18, 18);
  TextureElement BUTTON_HOVERED = PATTERN.move(180 + 18 * 2, 216, 18, 18);
  TextureElement BUTTON_PRESSED = PATTERN.move(180 - 18 * 2, 216, 18, 18);
}
