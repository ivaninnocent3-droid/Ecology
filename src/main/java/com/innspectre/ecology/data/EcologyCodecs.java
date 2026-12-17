package com.innspectre.ecology.data;

import java.util.Locale;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/** Small shared codecs for profile JSON. */
public final class EcologyCodecs {

    private EcologyCodecs() {
    }

    public static final Codec<EntityType<?>> ENTITY_TYPE =
            BuiltInRegistries.ENTITY_TYPE.byNameCodec();

    /** Lower-case names in JSON ("herbivore"), case-insensitive on read. */
    public static <E extends Enum<E>> Codec<E> lowerCaseEnum(Class<E> type) {
        return Codec.STRING.comapFlatMap(
                name -> {
                    try {
                        return DataResult.success(Enum.valueOf(type, name.toUpperCase(Locale.ROOT)));
                    } catch (IllegalArgumentException e) {
                        return DataResult.error(() -> "Unknown " + type.getSimpleName() + ": " + name);
                    }
                },
                value -> value.name().toLowerCase(Locale.ROOT)
        );
    }
}
