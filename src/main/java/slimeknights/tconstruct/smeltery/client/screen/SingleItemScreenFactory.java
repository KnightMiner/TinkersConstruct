package slimeknights.tconstruct.smeltery.client.screen;

import lombok.RequiredArgsConstructor;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import slimeknights.mantle.client.screen.BackgroundContainerScreen;
import slimeknights.tconstruct.smeltery.menu.SingleItemContainerMenu;

/**
 * Screen factory for the single item container, one container for multiple backgrounds
 */
@RequiredArgsConstructor
public class SingleItemScreenFactory implements ScreenConstructor<SingleItemContainerMenu,BackgroundContainerScreen<SingleItemContainerMenu>> {
  private static final int HEIGHT = 133;

  private final ResourceLocation background;

  /** Creates a new instance with path based on the given name. */
  public static SingleItemScreenFactory forName(ResourceLocation name) {
    return new SingleItemScreenFactory(name.withPath("textures/gui/" + name.getPath() + ".png"));
  }

  @Override
  public BackgroundContainerScreen<SingleItemContainerMenu> create(SingleItemContainerMenu container, Inventory inventory, Component name) {
    return new BackgroundContainerScreen<>(container, inventory, name, HEIGHT, background);
  }
}
