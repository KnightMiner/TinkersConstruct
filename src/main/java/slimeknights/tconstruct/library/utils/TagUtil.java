package slimeknights.tconstruct.library.utils;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;
import java.util.Optional;

/** Helpers related to {@link Tag} */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TagUtil {
  /* Helper functions */

  /**
   * Writes a block position as a tag compound.
   * @see NbtUtils#writeBlockPos(BlockPos) 
   */
  public static CompoundTag writeBlockPos(BlockPos pos) {
    CompoundTag tag = new CompoundTag();
    tag.putInt("X", pos.getX());
    tag.putInt("Y", pos.getY());
    tag.putInt("Z", pos.getZ());
    return tag;
  }

  /**
   * Reads a block position from an integer array of size 3. Uses the same format as {@link  NbtUtils#writeBlockPos(BlockPos)}
   * @return Position, or null if invalid length.
   * @see NbtUtils#readBlockPos(CompoundTag, String)
   */
  @Nullable
  public static BlockPos readOptionalPos(int[] array) {
    if (array.length == 3) {
      return new BlockPos(array[0], array[1], array[2]);
    }
    return null;
  }

  /**
   * Reads a block position from a compound tag, using X, Y, and Z as keys.
   * Notably does not read in the same format as {@link NbtUtils#writeBlockPos(BlockPos)}.
   * @return Position, defaulting absent keys to 0.
   * @see #writeBlockPos(BlockPos)
   */
  public static BlockPos readBlockPos(CompoundTag tag) {
    return new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"));
  }

  /**
   * Reads a block position from a tag based on its type. Supports the legacy format as a compound and the new array format.
   * @return Position, or null if the type is invalid.
   */
  @Nullable
  public static BlockPos readOptionalPos(@Nullable Tag tag) {
    if (tag != null) {
      if (tag.getId() == Tag.TAG_INT_ARRAY) {
        return readOptionalPos(((IntArrayTag) tag).getAsIntArray());
      }
      if (tag.getId() == Tag.TAG_COMPOUND) {
        return readBlockPos((CompoundTag) tag);
      }
    }
    return null;
  }

  /**
   * Reads a block position from a tag based on its type and applies the given offset
   * @return Position with offset applied, or null if the type is invalid.
   */
  @Nullable
  public static BlockPos readOptionalPos(@Nullable Tag tag, BlockPos offset) {
    BlockPos pos = readOptionalPos(tag);
    if (pos != null) {
      return pos.offset(offset);
    }
    return null;
  }

  /**
   * Reads a block position from Tag
   * @param parent  Parent tag
   * @param key     Position key
   * @return  Block position, or null if invalid or missing
   * @see #readOptionalPos(CompoundTag, String, BlockPos)
   * @see NbtUtils#readBlockPos(CompoundTag, String)
   */
  @Nullable
  public static BlockPos readOptionalPos(CompoundTag parent, String key) {
    if (parent.contains(key, Tag.TAG_INT_ARRAY)) {
      return readOptionalPos(parent.getIntArray(key));
    }
    if (parent.contains(key, Tag.TAG_COMPOUND)) {
      return readBlockPos(parent.getCompound(key));
    }
    return null;
  }

  /**
   * Reads a block position from Tag
   * @param parent  Parent tag
   * @param key     Position key
   * @param offset  Amount to offset position by
   * @return  Block position, or null if invalid or missing
   * @see #readOptionalPos(CompoundTag, String)
   * @see NbtUtils#readBlockPos(CompoundTag, String)
   */
  @Nullable
  public static BlockPos readOptionalPos(CompoundTag parent, String key, BlockPos offset) {
    BlockPos pos = readOptionalPos(parent, key);
    if (pos != null) {
      return pos.offset(offset);
    }
    return null;
  }

  /**
   * Checks if the given tag is a numeric type
   * @param tag  Tag to check
   * @return  True if the type matches
   */
  public static boolean isNumeric(Tag tag) {
    byte type = tag.getId();
    return type == Tag.TAG_BYTE || type == Tag.TAG_SHORT || type == Tag.TAG_INT || type == Tag.TAG_LONG || type == Tag.TAG_FLOAT || type == Tag.TAG_DOUBLE;
  }


  /* Codec */

  /** Parses the given object from NBT */
  public static <T> Optional<T> decode(DynamicOps<Tag> ops, Codec<T> codec, String name, Tag tag) {
    return codec.parse(ops, tag).resultOrPartial(error -> TConstruct.LOG.error("Tried to load invalid {} '{}'", name, error));
  }

  /** Parses the given object from NBT */
  public static <T> Optional<T> decode(Codec<T> codec, String name, Tag tag) {
    return decode(NbtOps.INSTANCE, codec, name, tag);
  }

  /** Serializes the given object to NBT */
  public static <T> Tag encode(DynamicOps<Tag> ops, Codec<T> codec, T value) {
    return codec.encodeStart(ops, value).getOrThrow();
  }

  /** Serializes the given object to NBT */
  public static <T> Tag encode(Codec<T> codec, T value) {
    return encode(NbtOps.INSTANCE, codec, value);
  }
}
