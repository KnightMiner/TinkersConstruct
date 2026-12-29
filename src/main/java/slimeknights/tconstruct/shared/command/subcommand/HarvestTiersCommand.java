package slimeknights.tconstruct.shared.command.subcommand;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.command.MantleCommand;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.tier.HarvestTier;
import slimeknights.tconstruct.library.tools.tier.HarvestTierManager;
import slimeknights.tconstruct.shared.command.argument.HarvestTierArgument;

import java.util.Collection;
import java.util.Locale;
import java.util.Objects;

/** Command that prints a list of all mining tiers or compares the tier ot other tiers. */
public class HarvestTiersCommand {
  /**
   * Registers this sub command with the root command
   * @param subCommand  Command builder
   */
  public static void register(LiteralArgumentBuilder<CommandSourceStack> subCommand) {
    subCommand.requires(sender -> sender.hasPermission(MantleCommand.PERMISSION_GAME_COMMANDS))
      // harvest_tiers list
      .then(Commands.literal("list").executes(HarvestTiersCommand::list))
      // harvest_tiers compare <tier>
      .then(Commands.literal("compare")
        .then(Commands.argument("tier", HarvestTierArgument.tier()).executes(HarvestTiersCommand::compare)));
  }

  /** Appends the tier name and ID in the format "Name (mod:name): " */
  private static MutableComponent appendNameAndId(MutableComponent base, HarvestTier tier) {
    return base.append(tier.getDisplayName()).append(" (").append(Component.literal(tier.id().toString()).withStyle(ChatFormatting.GRAY)).append(") - ");
  }

  /** Lists all mining tiers and their tags */
  private static int list(CommandContext<CommandSourceStack> context) {
    Collection<HarvestTier> tiers = HarvestTierManager.INSTANCE.getAllTiers();
    context.getSource().sendSuccess(() -> {
      MutableComponent output = TConstruct.makeTranslation("command", "harvest_tiers.list.success");
      for (HarvestTier tier : tiers) {
        output = appendNameAndId(output.append("\n* "), tier);
        output = output.append(TConstruct.makeTranslation("command", "harvest_tiers.list.incorrect_tag", Component.literal(Objects.requireNonNull(tier.getIncorrectForDrops()).toString()).withStyle(ChatFormatting.GREEN)));
      }
      return output;
    }, true);
    return tiers.size();
  }

  /** Compares the passed mining tier to all other mining tiers */
  private static int compare(CommandContext<CommandSourceStack> context) {
    HarvestTier tier = HarvestTierArgument.getMaterial(context, "mining_tier");
    Collection<HarvestTier> tiers = HarvestTierManager.INSTANCE.getAllTiers();
    context.getSource().sendSuccess(() -> {
      MutableComponent output = TConstruct.makeTranslation("command", "harvest_tiers.compare.success", tier.getDisplayName());
      TagKey<Block> tierTag = tier.getIncorrectForDrops();
      for (HarvestTier compare : tiers) {
        if (!compare.equals(tier)) {
          output = appendNameAndId(output.append("\n* "), tier);
          MutableComponent relationship = TConstruct.makeTranslation("command", "harvest_tiers.compare." + tier.getRelationship(compare).toString().toLowerCase(Locale.ROOT));
          // add click event to the result so you can see why the result happened
          TagKey<Block> compareTag = compare.getIncorrectForDrops();
          Style underline = Style.EMPTY.withUnderlined(true);
          if (tierTag != null) {
            String tierTagString = tierTag.registry().location() + " " + tierTag.location();
            // if both tags are present, add compare
            if (compareTag != null) {
              relationship.setStyle(underline.withClickEvent(new ClickEvent(Action.SUGGEST_COMMAND, "/mantle tags compare " + tierTagString + " " + compareTag.location())));
            } else {
              // only tier? view it
              relationship.setStyle(underline.withClickEvent(new ClickEvent(Action.SUGGEST_COMMAND, "/mantle tags view " + tierTagString)));
            }
          } else if (compareTag != null) {
            // only compare? view it
            relationship.setStyle(underline.withClickEvent(new ClickEvent(Action.SUGGEST_COMMAND, "/mantle tags view " + compareTag.registry().location() + " " + compareTag.location())));
          }
          // neither tag exists? no click event or underline, should show as equal in that case
          output = output.append(relationship);
        }
      }
      return output;
    }, true);
    return tiers.size() - 1;
  }
}
