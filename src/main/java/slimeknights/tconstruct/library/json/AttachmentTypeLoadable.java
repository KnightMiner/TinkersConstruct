package slimeknights.tconstruct.library.json;

import io.netty.handler.codec.EncoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import slimeknights.mantle.data.loadable.primitive.StringLoadable;
import slimeknights.mantle.data.loadable.registry.LazyRegistryLoadable;
import slimeknights.mantle.util.typed.TypedMap;

import java.util.Optional;

/** Loadable that fetches an attachment type, handling the fact they may not exist client side. */
public enum AttachmentTypeLoadable implements StringLoadable<Optional<AttachmentType<?>>> {
  ANY;

  private static final LazyRegistryLoadable<AttachmentType<?>> ATTACHMENT_TYPES = new LazyRegistryLoadable<>(NeoForgeRegistries.Keys.ATTACHMENT_TYPES);

  @Override
  public Optional<AttachmentType<?>> parseString(String value, String key, TypedMap context) {
    return Optional.of(ATTACHMENT_TYPES.parseString(value, key, context));
  }

  @Override
  public String getString(Optional<AttachmentType<?>> optional, TypedMap context) {
    return ATTACHMENT_TYPES.getString(optional.orElseThrow(), context);
  }

  @Override
  public Optional<AttachmentType<?>> decode(RegistryFriendlyByteBuf buffer, TypedMap context) {
    return NeoForgeRegistries.ATTACHMENT_TYPES.getOptional(buffer.readResourceLocation());
  }

  @Override
  public void encode(RegistryFriendlyByteBuf buffer, Optional<AttachmentType<?>> value, TypedMap context) {
    if (value.isEmpty()) {
      throw new EncoderException("Cannot encode empty attachment type");
    }
    ResourceLocation key = NeoForgeRegistries.ATTACHMENT_TYPES.getKey(value.get());
    if (key == null) {
      throw new EncoderException("Cannot encode unregistered attachment type: " + value.get());
    }
    buffer.writeResourceLocation(key);
  }
}
