package slimeknights.tconstruct.smeltery.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import slimeknights.mantle.recipe.cooking.CookingRecipeBuilder;
import slimeknights.mantle.recipe.data.IRecipeHelper;
import slimeknights.mantle.recipe.data.mock.MockRecipeConsumer;
import slimeknights.mantle.recipe.data.mock.MockRecipeOutput;
import slimeknights.mantle.recipe.data.mock.MockRecipeProvider;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.plugin.ModIds;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

import java.util.concurrent.CompletableFuture;

/** Provider for recipes from other mods such as Ceramics. */
public class SmelteryMockRecipeProvider extends MockRecipeProvider implements IRecipeHelper {
  public SmelteryMockRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
    super(output, registries);
  }

  @Override
  public String getName() {
    return "Tinkers' Construct Smeltery Mock Recipes";
  }

  @Override
  public String getModId() {
    return TConstruct.MOD_ID;
  }

  @Override
  protected void buildRecipes(MockRecipeConsumer consumer, HolderLookup.Provider registries) {
    RecipeOutput ceramics = MockRecipeOutput.of(consumer)
      .setSerializer(ResourceLocation.fromNamespaceAndPath(ModIds.CERAMICS, "kiln"))
      .withConditions(new ModLoadedCondition(ModIds.CERAMICS));
    CookingRecipeBuilder.builder(TinkerSmeltery.searedBrick)
      .requires(TinkerSmeltery.grout)
      .experience(0.3f)
      .unlockedBy("has_item", RecipeProvider.has(TinkerSmeltery.grout))
      // Ceramics uses the Mantle style with ItemOutput rather than the vanilla style
      .forceItemOutput()
      // want a double speed serializer
      .saveBlasting(ceramics, wrap(TinkerSmeltery.searedBrick, "smeltery/seared/", "_kiln"));
    CookingRecipeBuilder.builder(TinkerSmeltery.scorchedBrick)
      .requires(TinkerSmeltery.netherGrout)
      .experience(0.3f)
      .unlockedBy("has_item", RecipeProvider.has(TinkerSmeltery.netherGrout))
      .forceItemOutput()
      .saveBlasting(ceramics, wrap(TinkerSmeltery.scorchedBrick, "smeltery/scorched/", "_kiln"));
  }
}
