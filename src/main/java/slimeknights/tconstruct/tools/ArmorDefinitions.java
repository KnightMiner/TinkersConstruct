package slimeknights.tconstruct.tools;

import slimeknights.tconstruct.library.tools.definition.ArmorDefinition;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;

import static slimeknights.tconstruct.TConstruct.getResource;

public class ArmorDefinitions {
   /** Balanced armor set */
  public static final ArmorDefinition TRAVELERS = ArmorDefinition.create(getResource("travelers"));
  public static final ToolDefinition TRAVELERS_SHIELD = ToolDefinition.create(TinkerTools.travelersShield);

  /** High defense armor set */
  public static final ArmorDefinition PLATE = ArmorDefinition.create(getResource("plate"));
  public static final ToolDefinition PLATE_SHIELD = ToolDefinition.create(TinkerTools.plateShield);

  /** High modifiers armor set */
  public static final ArmorDefinition SLIMESUIT = ArmorDefinition.create(getResource("slime"));
  public static final ToolDefinition SLIME_WINGS = ToolDefinition.create(TinkerTools.slimeWings);
}
