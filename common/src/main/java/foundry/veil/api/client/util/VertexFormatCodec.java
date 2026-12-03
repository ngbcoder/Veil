package foundry.veil.api.client.util;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.util.Either;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.Locale;
import java.util.Map;

public class VertexFormatCodec {

    private static final Map<String, VertexFormat> DEFAULT_FORMATS = Map.ofEntries(
            Map.entry("BLOCK", DefaultVertexFormat.BLOCK),
            Map.entry("ENTITY", DefaultVertexFormat.ENTITY),
            Map.entry("ENTITY_GLINT_SPECIAL", DefaultVertexFormat.ENTITY_GLINT_SPECIAL),
            Map.entry("PARTICLE", DefaultVertexFormat.PARTICLE),
            Map.entry("POSITION", DefaultVertexFormat.POSITION),
            Map.entry("POSITION_COLOR", DefaultVertexFormat.POSITION_COLOR),
            Map.entry("POSITION_COLOR_NORMAL", DefaultVertexFormat.POSITION_COLOR_NORMAL),
            Map.entry("POSITION_COLOR_LIGHTMAP", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP),
            Map.entry("POSITION_TEX", DefaultVertexFormat.POSITION_TEX),
            Map.entry("POSITION_TEX_COLOR", DefaultVertexFormat.POSITION_TEX_COLOR),
            Map.entry("POSITION_COLOR_TEX_LIGHTMAP", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP),
            Map.entry("POSITION_TEX_LIGHTMAP_COLOR", DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR),
            Map.entry("POSITION_TEX_COLOR_NORMAL", DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL),
            Map.entry("POSITION_COLOR_LINE_WIDTH", DefaultVertexFormat.POSITION_COLOR_LINE_WIDTH),
            Map.entry("POSITION_COLOR_NORMAL_LINE_WIDTH", DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH));
    private static final Object2IntMap<String> DEFAULT_BUFFER_SIZES = new Object2IntArrayMap<>(Map.of(
            "BIG", RenderType.BIG_BUFFER_SIZE,
            "SMALL", RenderType.SMALL_BUFFER_SIZE,
            "TRANSIENT", RenderType.TRANSIENT_BUFFER_SIZE));

    public static final Codec<PrimitiveTopology> MODE_CODEC = Codec.STRING.flatXmap(name -> {
        for (PrimitiveTopology mode : PrimitiveTopology.values()) {
            if (mode.name().equalsIgnoreCase(name)) {
                return DataResult.success(mode);
            }
        }
        return DataResult.error(() -> "Unknown mode: " + name.toLowerCase(Locale.ROOT));
    }, mode -> DataResult.success(mode.name().toLowerCase(Locale.ROOT)));

    private static final Codec<VertexFormat> DEFAULT_CODEC = Codec.STRING.flatXmap(name -> {
        String key = name.toUpperCase(Locale.ROOT);
        VertexFormat format = DEFAULT_FORMATS.get(key);
        return format != null ? DataResult.success(format) : DataResult.error(() -> "Unknown default vertex format: " + key);
    }, format -> {
        for (Map.Entry<String, VertexFormat> entry : DEFAULT_FORMATS.entrySet()) {
            if (format.equals(entry.getValue())) {
                return DataResult.success(entry.getKey());
            }
        }
        return DataResult.error(() -> "Unknown default vertex format for: " + format);
    });

    public static final Codec<VertexFormat> CODEC = DEFAULT_CODEC;

    private static final Codec<Integer> DEFAULT_SIZE_CODEC = Codec.STRING.flatXmap(name -> {
        String key = name.toUpperCase(Locale.ROOT);
        int format = DEFAULT_BUFFER_SIZES.getOrDefault(key, -1);
        return format != -1 ? DataResult.success(format) : DataResult.error(() -> "Unknown default buffer size: " + key);
    }, format -> {
        for (Object2IntMap.Entry<String> entry : DEFAULT_BUFFER_SIZES.object2IntEntrySet()) {
            if (format == entry.getIntValue()) {
                return DataResult.success(entry.getKey());
            }
        }
        return DataResult.error(() -> "Unknown default vertex format for: " + format);
    });

    public static final Codec<Integer> BUFFER_SIZE_CODEC = Codec.either(DEFAULT_SIZE_CODEC, Codec.intRange(0, Integer.MAX_VALUE)).xmap(either -> either.map(a -> a, a -> a), format -> {
        for (Object2IntMap.Entry<String> entry : DEFAULT_BUFFER_SIZES.object2IntEntrySet()) {
            if (format == entry.getIntValue()) {
                return Either.left(format);
            }
        }
        return Either.right(format);
    });

    public static Map<String, VertexFormat> getDefaultFormats() {
        return DEFAULT_FORMATS;
    }
}
