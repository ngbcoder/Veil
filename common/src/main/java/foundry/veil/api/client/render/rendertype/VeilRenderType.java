package foundry.veil.api.client.render.rendertype;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import foundry.veil.Veil;
import foundry.veil.api.client.render.VeilRenderBridge;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.vertex.VeilVertexFormat;
import foundry.veil.api.event.VeilRegisterFixedBuffersEvent;
import foundry.veil.impl.client.render.pipeline.CullFaceShard;
import foundry.veil.impl.client.render.rendertype.WhiteTextureStateShard;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.lwjgl.opengl.GL11C.*;

/**
 * Custom Veil-implemented render types.
 */
public final class VeilRenderType {

    public static final RenderStateShard.DepthTestStateShard NEVER_DEPTH_TEST = new RenderStateShard.DepthTestStateShard("never", GL_NEVER);
    public static final RenderStateShard.DepthTestStateShard LESS_DEPTH_TEST = new RenderStateShard.DepthTestStateShard("<", GL_LESS);
    public static final RenderStateShard.DepthTestStateShard NOTEQUAL_DEPTH_TEST = new RenderStateShard.DepthTestStateShard("!=", GL_NOTEQUAL);
    public static final RenderStateShard.DepthTestStateShard GEQUAL_DEPTH_TEST = new RenderStateShard.DepthTestStateShard(">=", GL_GEQUAL);

    public static final RenderStateShard CULL_FRONT = new CullFaceShard(GL_FRONT);
    public static final RenderStateShard CULL_BACK = new CullFaceShard(GL_BACK);
    public static final RenderStateShard CULL_FRONT_AND_BACK = new CullFaceShard(GL_FRONT_AND_BACK);
    public static final RenderStateShard.WriteMaskStateShard NO_WRITE = new RenderStateShard.WriteMaskStateShard(false, false);
    public static final RenderStateShard.EmptyTextureStateShard WHITE_TEXTURE = new WhiteTextureStateShard();

    private static final EnumMap<RenderStateShard.ColorLogicStateShard.LogicOp, RenderStateShard.ColorLogicStateShard> COLOR_LOGIC_SHARDS =
            new EnumMap<>(RenderStateShard.ColorLogicStateShard.LogicOp.class);
    private static final Map<RenderType, CompositeStateBuilder> STATES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<RenderType, RenderType[]> LAYERS = Collections.synchronizedMap(new WeakHashMap<>());

    static {
        for (RenderStateShard.ColorLogicStateShard.LogicOp logicOp : RenderStateShard.ColorLogicStateShard.LogicOp.values()) {
            COLOR_LOGIC_SHARDS.put(logicOp, new RenderStateShard.ColorLogicStateShard(logicOp.name().toLowerCase(Locale.ROOT), logicOp, () -> {
            }, () -> {
            }));
        }
    }

    private static final RenderStateShard.ShaderStateShard PARTICLE = VeilRenderBridge.shaderState(Veil.veilPath("quasar/particle"));

    private static final BiFunction<Identifier, Boolean, RenderType> QUASAR_PARTICLE = Util.memoize((texture, additive) -> {
        CompositeStateBuilder state = new CompositeStateBuilder()
                .shaderState(PARTICLE)
                .textureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .transparencyState(additive ? RenderStateShard.ADDITIVE_TRANSPARENCY : RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .lightmapState(RenderStateShard.LIGHTMAP)
                .writeMaskState(RenderStateShard.COLOR_DEPTH_WRITE);
        return state.create(Veil.MODID + ":quasar_particle", VeilVertexFormat.QUASAR_PARTICLE, PrimitiveTopology.QUADS,
                RenderType.SMALL_BUFFER_SIZE, false, true, false);
    });
    private static final BiFunction<Identifier, Boolean, RenderType> QUASAR_TRAIL = Util.memoize((texture, additive) -> {
        CompositeStateBuilder state = new CompositeStateBuilder()
                .shaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                .textureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .transparencyState(additive ? RenderStateShard.ADDITIVE_TRANSPARENCY : RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .writeMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                .cullState(RenderStateShard.NO_CULL);
        return state.create(Veil.MODID + ":quasar_trail", DefaultVertexFormat.ENTITY, PrimitiveTopology.TRIANGLE_STRIP,
                RenderType.TRANSIENT_BUFFER_SIZE, false, false, false);
    });
    private static final Function<Boolean, RenderType> NO_TEXTURE_QUASAR_TRAIL = Util.memoize((additive) -> {
        CompositeStateBuilder state = new CompositeStateBuilder()
                .shaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                .textureState(WHITE_TEXTURE)
                .transparencyState(additive ? RenderStateShard.ADDITIVE_TRANSPARENCY : RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .writeMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                .cullState(RenderStateShard.NO_CULL);
        return state.create(Veil.MODID + ":quasar_trail", DefaultVertexFormat.ENTITY, PrimitiveTopology.TRIANGLE_STRIP,
                RenderType.TRANSIENT_BUFFER_SIZE, false, false, false);
    });

    private VeilRenderType() {
    }

    public static RenderType quasarParticle(Identifier texture, boolean additive) {
        return QUASAR_PARTICLE.apply(texture, additive);
    }

    public static RenderType quasarTrail(@Nullable Identifier texture) {
        return quasarTrail(texture, true);
    }

    public static RenderType quasarTrail(@Nullable Identifier texture, boolean additive) {
        return texture != null ? QUASAR_TRAIL.apply(texture, additive) : NO_TEXTURE_QUASAR_TRAIL.apply(additive);
    }

    public static RenderStateShard.TransparencyStateShard noTransparencyShard() {
        return RenderStateShard.NO_TRANSPARENCY;
    }

    public static RenderStateShard.TransparencyStateShard additiveTransparencyShard() {
        return RenderStateShard.ADDITIVE_TRANSPARENCY;
    }

    public static RenderStateShard.TransparencyStateShard lightningTransparencyShard() {
        return RenderStateShard.LIGHTNING_TRANSPARENCY;
    }

    public static RenderStateShard.TransparencyStateShard glintTransparencyShard() {
        return RenderStateShard.GLINT_TRANSPARENCY;
    }

    public static RenderStateShard.TransparencyStateShard crumblingTransparencyShard() {
        return RenderStateShard.CRUMBLING_TRANSPARENCY;
    }

    public static RenderStateShard.TransparencyStateShard translucentTransparencyShard() {
        return RenderStateShard.TRANSLUCENT_TRANSPARENCY;
    }

    public static RenderStateShard.DepthTestStateShard noDepthTestShard() {
        return RenderStateShard.NO_DEPTH_TEST;
    }

    public static RenderStateShard.DepthTestStateShard equalDepthTestShard() {
        return RenderStateShard.EQUAL_DEPTH_TEST;
    }

    public static RenderStateShard.DepthTestStateShard lequalDepthTestShard() {
        return RenderStateShard.LEQUAL_DEPTH_TEST;
    }

    public static RenderStateShard.DepthTestStateShard greaterDepthTestShard() {
        return RenderStateShard.GREATER_DEPTH_TEST;
    }

    public static RenderStateShard.CullStateShard cullShard() {
        return RenderStateShard.CULL;
    }

    public static RenderStateShard.CullStateShard noCullShard() {
        return RenderStateShard.NO_CULL;
    }

    public static RenderStateShard.LightmapStateShard lightmap() {
        return RenderStateShard.LIGHTMAP;
    }

    public static RenderStateShard.LightmapStateShard noLightmap() {
        return RenderStateShard.NO_LIGHTMAP;
    }

    public static RenderStateShard.OverlayStateShard overlay() {
        return RenderStateShard.OVERLAY;
    }

    public static RenderStateShard.OverlayStateShard noOverlay() {
        return RenderStateShard.NO_OVERLAY;
    }

    public static RenderStateShard.LayeringStateShard noLayering() {
        return RenderStateShard.NO_LAYERING;
    }

    public static RenderStateShard.LayeringStateShard polygonOffsetLayering() {
        return RenderStateShard.POLYGON_OFFSET_LAYERING;
    }

    public static RenderStateShard.LayeringStateShard viewOffsetLayering() {
        return RenderStateShard.VIEW_OFFSET_Z_LAYERING;
    }

    public static RenderStateShard.WriteMaskStateShard colorDepthWriteShard() {
        return RenderStateShard.COLOR_DEPTH_WRITE;
    }

    public static RenderStateShard.WriteMaskStateShard colorWriteShard() {
        return RenderStateShard.COLOR_WRITE;
    }

    public static RenderStateShard.WriteMaskStateShard depthWriteShard() {
        return RenderStateShard.DEPTH_WRITE;
    }

    public static RenderStateShard.ColorLogicStateShard colorLogicStateShard(RenderStateShard.ColorLogicStateShard.LogicOp op) {
        return COLOR_LOGIC_SHARDS.get(op);
    }

    /**
     * Creates a shader state that maps a legacy vanilla shader name onto the pipeline that replaced it.
     *
     * @param shaderName The legacy shader name
     * @return A shader state for that shader
     */
    public static RenderStateShard.ShaderStateShard vanillaShaderState(String shaderName) {
        RenderPipeline pipeline = Pipelines.get(shaderName);
        return pipeline != null
                ? new RenderStateShard.ShaderStateShard(shaderName, pipeline)
                : new RenderStateShard.ShaderStateShard(shaderName);
    }

    /**
     * Retrieves and caches a render type with the specified id.
     *
     * @param id     The id of the render type to get
     * @param params Additional parameters to configure the render type
     * @return The render type created or <code>null</code> if unregistered or an error occurs
     */
    @Contract(pure = true)
    public static @Nullable RenderType get(Identifier id, Object... params) {
        return VeilRenderSystem.renderer().getDynamicRenderTypeManager().get(id, params);
    }

    /**
     * Creates a wrapper pointing to the default dynamic render type with the specified id.
     *
     * @param id The id of the render type to wrap
     * @return The default render type instance or <code>null</code> if it could not be loaded
     * @deprecated Dynamic parameters can no longer be mutated through a render type wrapper.
     */
    @Deprecated
    @Contract(pure = true)
    public static @Nullable RenderType getWrapper(Identifier id) {
        return get(id);
    }

    /**
     * Retrieves the name of the specified render shard.
     *
     * @param shard The render shard to get the name of
     * @return The name of the render type to get
     */
    @Contract(pure = true)
    public static String getName(RenderStateShard shard) {
        return shard.name();
    }

    /**
     * @param renderType The render type to get the name of
     * @return The name of the render type
     */
    @Contract(pure = true)
    public static String getName(RenderType renderType) {
        CompositeStateBuilder state = STATES.get(renderType);
        if (state != null) {
            return state.name();
        }
        return renderType.name;
    }

    @Contract(pure = true)
    public static VeilRenderTypeAccessor getShards(RenderType renderType) {
        CompositeStateBuilder state = STATES.get(renderType);
        return state != null ? state : DEFAULT_STATE;
    }

    /**
     * Creates a render type that uses a single draw buffer, but re-uses the data to draw the specified layers.
     *
     * @param layers The layers to use
     * @return A render type that draws all layers from a single buffer
     * @throws IllegalStateException If there are zero layers, the vertex formats don't all match, or the primitive modes don't match
     */
    @Contract(pure = true)
    public static RenderType layered(RenderType... layers) {
        if (layers.length == 0) {
            throw new IllegalArgumentException("At least 1 render type must be specified");
        }
        if (layers.length == 1) {
            return layers[0];
        }

        RenderType first = layers[0];
        VertexFormat format = first.format();
        PrimitiveTopology topology = first.primitiveTopology();

        for (int i = 1; i < layers.length; i++) {
            RenderType layer = layers[i];
            if (!layer.format().equals(format)) {
                throw new IllegalArgumentException("Expected " + layer + " to use " + format + ", but was " + layer.format());
            }
            if (!layer.primitiveTopology().equals(topology)) {
                throw new IllegalArgumentException("Expected " + layer + " to use " + topology + ", but was " + layer.primitiveTopology());
            }
        }

        RenderType result = first;
        LAYERS.put(result, Arrays.copyOf(layers, layers.length));
        return result;
    }

    /**
     * @param renderType The render type to get layers for
     * @return The additional layers for the specified render type, or an empty array if it is not layered
     */
    @Contract(pure = true)
    public static RenderType[] getLayers(RenderType renderType) {
        RenderType[] layers = LAYERS.get(renderType);
        return layers != null ? Arrays.copyOf(layers, layers.length) : new RenderType[0];
    }

    /**
     * @param renderType The render type to check
     * @return Whether the specified render type has additional layers
     */
    @Contract(pure = true)
    public static boolean isLayered(RenderType renderType) {
        return LAYERS.containsKey(renderType);
    }

    private static final VeilRenderTypeAccessor DEFAULT_STATE = new CompositeStateBuilder();

    /**
     * Builds all of Veil's custom render types.
     */
    public static void bootstrap() {
        // Static initialisers build the built-in render types.
    }

    /**
     * @deprecated Use {@link #bootstrap()}
     */
    @Deprecated
    public static void init() {
        bootstrap();
    }

    /**
     * @deprecated Kept for source compatibility with older Veil versions.
     */
    @Deprecated
    public static void registerFixedBuffers(Object registry) {
        registry.getClass();
    }

    /**
     * @deprecated Kept for source compatibility with older Veil versions.
     */
    @Deprecated
    public static void registerFixedBuffers(VeilRegisterFixedBuffersEvent registry) {
        registry.getClass();
    }

    static RenderType createRenderType(String name, VertexFormat format, PrimitiveTopology topology, int bufferSize,
                                               boolean affectsCrumbling, boolean sortOnUpload, boolean outline,
                                               CompositeStateBuilder state) {
        RenderPipeline pipeline = buildPipeline(state, format, topology, name);
        RenderSetup.RenderSetupBuilder setup = RenderSetup.builder(pipeline);

        RenderStateShard.EmptyTextureStateShard textureState = state.textureState();
        if (textureState instanceof RenderStateShard.MultiTextureStateShard multiTextureState) {
            int index = 0;
            for (RenderStateShard.TextureStateShard texture : multiTextureState.textures()) {
                setup.withTexture("Sampler" + index, texture.texture());
                index++;
            }
        } else {
            Identifier texture = textureState.texture();
            if (texture != null) {
                setup.withTexture("Sampler0", texture);
            }
        }

        if (state.lightmapState().lightmap()) {
            setup.useLightmap();
        }
        if (state.overlayState().overlay()) {
            setup.useOverlay();
        }

        LayeringTransform layeringTransform = state.layeringState().transform();
        if (layeringTransform != null && layeringTransform != LayeringTransform.NO_LAYERING) {
            setup.setLayeringTransform(layeringTransform);
        }
        setup.setTextureTransform(state.texturingState().transform());
        if (affectsCrumbling) {
            setup.affectsCrumbling();
        }
        if (sortOnUpload) {
            setup.sortOnUpload();
        }
        if (outline) {
            setup.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE);
        }

        RenderType renderType = RenderType.create(name, setup.createRenderSetup());
        state.outline(outline);
        STATES.put(renderType, state);
        return renderType;
    }

    private static RenderPipeline buildPipeline(CompositeStateBuilder state, VertexFormat format, PrimitiveTopology topology, String name) {
        RenderStateShard.ShaderStateShard shaderState = state.shaderState();
        RenderPipeline vanillaPipeline = shaderState.pipeline();
        Identifier vertexShader = null;
        Identifier fragmentShader = null;

        if (vanillaPipeline != null) {
            vertexShader = vanillaPipeline.getShaders().get(ShaderType.VERTEX);
            fragmentShader = vanillaPipeline.getShaders().get(ShaderType.FRAGMENT);
        } else if (shaderState.shaderId() != null) {
            vertexShader = shaderState.shaderId();
            fragmentShader = shaderState.shaderId();
        } else if (shaderState.shaderName() != null) {
            vertexShader = resolveVanillaShader(shaderState.shaderName());
            fragmentShader = vertexShader;
        }

        if (vertexShader == null) {
            vertexShader = Identifier.withDefaultNamespace("core/entity");
        }
        if (fragmentShader == null) {
            fragmentShader = vertexShader;
        }

        RenderStateShard.WriteMaskStateShard writeMask = state.writeMaskState();
        int colorWriteMask = writeMask.color()
                ? ColorTargetState.WRITE_RED | ColorTargetState.WRITE_GREEN | ColorTargetState.WRITE_BLUE | ColorTargetState.WRITE_ALPHA
                : ColorTargetState.WRITE_NONE;
        ColorTargetState colorTargetState = new ColorTargetState(
                Optional.ofNullable(state.transparencyState().blendFunction()),
                GpuFormat.RGBA8_UNORM,
                colorWriteMask
        );

        RenderStateShard.DepthTestStateShard depthTest = state.depthTestState();
        CompareOp compareOp = depthTest.depthTest() ? depthTest.compareOp() : CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState = new DepthStencilState(compareOp, writeMask.depth());

        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withLocation(Veil.veilPath("generated/" + sanitize(name)))
                .withVertexShader(vertexShader)
                .withFragmentShader(fragmentShader)
                .withVertexBinding(0, format)
                .withPrimitiveTopology(topology)
                .withCull(state.cullState().cull())
                .withColorTargetState(colorTargetState)
                .withDepthStencilState(depthStencilState);

        if (vanillaPipeline != null) {
            for (BindGroupLayout layout : vanillaPipeline.getBindGroupLayouts()) {
                builder.withBindGroupLayout(layout);
            }
        }

        return builder.build();
    }

    private static String sanitize(String name) {
        return name.toLowerCase(Locale.ROOT).replace(':', '/').replace(' ', '_');
    }

    private static Identifier resolveVanillaShader(String name) {
        return switch (name) {
            case "rendertype_entity_translucent_emissive" -> Identifier.withDefaultNamespace("core/entity");
            case "rendertype_solid", "rendertype_cutout", "rendertype_cutout_mipped", "rendertype_translucent" ->
                    Identifier.withDefaultNamespace("core/block");
            case "rendertype_lines" -> Identifier.withDefaultNamespace("core/rendertype_lines");
            case "rendertype_text" -> Identifier.withDefaultNamespace("core/rendertype_text");
            default -> Identifier.withDefaultNamespace("core/" + name.replace("rendertype_", ""));
        };
    }

    /**
     * Maps legacy shader names to the pipelines that replaced them.
     */
    public static final class Pipelines {
        private static final Map<String, RenderPipeline> BY_NAME = new LinkedHashMap<>();

        static {
            BY_NAME.put("rendertype_entity_translucent_emissive", RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE);
            BY_NAME.put("rendertype_entity_translucent", RenderPipelines.ENTITY_TRANSLUCENT);
            BY_NAME.put("rendertype_entity_cutout", RenderPipelines.ENTITY_CUTOUT);
            BY_NAME.put("rendertype_entity_solid", RenderPipelines.ENTITY_SOLID);
            BY_NAME.put("rendertype_lines", RenderPipelines.LINES);
            BY_NAME.put("rendertype_text", RenderPipelines.TEXT);
        }

        private Pipelines() {
        }

        public static @Nullable RenderPipeline get(String name) {
            return BY_NAME.get(name);
        }
    }
}
