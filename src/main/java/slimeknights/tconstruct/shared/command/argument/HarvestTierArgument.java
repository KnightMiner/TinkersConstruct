package slimeknights.tconstruct.shared.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import lombok.NoArgsConstructor;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.tier.HarvestTier;
import slimeknights.tconstruct.library.tools.tier.HarvestTierManager;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/** Argument for a mining tier */
@NoArgsConstructor(staticName = "tier")
public class HarvestTierArgument implements ArgumentType<HarvestTier> {
  static final Collection<String> EXAMPLES = Arrays.asList("minecraft:stone", "minecraft:diamond");
  private static final DynamicCommandExceptionType NOT_FOUND = new DynamicCommandExceptionType(name -> TConstruct.makeTranslation("command", "mining_tier.not_found", name));

  /** Gets the mining tier from the context */
  public static HarvestTier getMaterial(CommandContext<CommandSourceStack> context, String name) {
    return context.getArgument(name, HarvestTier.class);
  }

  @Override
  public HarvestTier parse(StringReader reader) throws CommandSyntaxException {
    ResourceLocation name = ResourceLocation.read(reader);
    if (HarvestTierManager.INSTANCE.getIncorrectForDrops(name) == null) {
      throw NOT_FOUND.createWithContext(reader, name);
    }
    return HarvestTier.create(name);
  }

  @Override
  public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
    return SharedSuggestionProvider.suggestResource(HarvestTierManager.INSTANCE.getAllTiers(), builder, HarvestTier::id, HarvestTier::getDisplayName);
  }

  @Override
  public Collection<String> getExamples() {
    return EXAMPLES;
  }
}
