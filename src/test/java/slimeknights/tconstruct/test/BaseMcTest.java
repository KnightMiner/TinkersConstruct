package slimeknights.tconstruct.test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.network.NetworkHooks;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import slimeknights.tconstruct.library.utils.JsonUtils;

public class BaseMcTest {

  @SuppressWarnings({"ResultOfMethodCallIgnored", "unused"})
  @BeforeAll
  static void setUpRegistries() {
    SharedConstants.setVersion(TestWorldVersion.INSTANCE);
    try (MockedStatic<NetworkHooks> mockNetwork = Mockito.mockStatic(NetworkHooks.class)) {
      Bootstrap.bootStrap();
    }
    ModLoadingContext.get().setActiveContainer(new TestModContainer(TestModInfo.INSTANCE));

    // cannot read config during tests, and no need to log these values
    JsonUtils.forceDisableDebugLog();
  }
}
