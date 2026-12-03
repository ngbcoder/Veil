package foundry.veil.api.client.render.rendertype;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A Veil-owned compatibility representation of the pre-26.3 {@code RenderStateShard} API.
 * <p>
 * Minecraft's rendering backend is now retained/pipeline based, so the individual state shards
 * can no longer be executed by vanilla. They are still useful as a description of the state a
 * dynamic render type wants; {@link CompositeStateBuilder} translates them into a
 * {@link net.minecraft.client.renderer.rendertype.RenderSetup}.
 *
 * @author Ocelot
 */
public class RenderStateShard {

    protected final String name;
    private final Runnable setupState;
    private final Runnable clearState;

    public RenderStateShard(String name, Runnable setupState, Runnable clearState) {
        this.name = name;
        this.setupState = setupState;
        this.clearState = clearState;
    }

    public String name() {
        return this.name;
    }

    public void setupRenderState() {
        if (this.setupState != null) {
            this.setupState.run();
        }
    }

    public void clearRenderState() {
        if (this.clearState != null) {
            this.clearState.run();
        }
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static class EmptyTextureStateShard extends RenderStateShard {

        public EmptyTextureStateShard(Runnable setupState, Runnable clearState) {
            super("texture", setupState, clearState);
        }

        public @Nullable Identifier texture() {
            return null;
        }
    }

    public static class TextureStateShard extends EmptyTextureStateShard {

        private final Identifier texture;
        private final boolean blur;
        private final boolean mipmap;

        public TextureStateShard(Identifier texture, boolean blur, boolean mipmap) {
            super(() -> {
            }, () -> {
            });
            this.texture = texture;
            this.blur = blur;
            this.mipmap = mipmap;
        }

        @Override
        public Identifier texture() {
            return this.texture;
        }

        public boolean blur() {
            return this.blur;
        }

        public boolean mipmap() {
            return this.mipmap;
        }

        @Override
        public String toString() {
            return this.name + "[" + this.texture + "]";
        }
    }

    public static class MultiTextureStateShard extends EmptyTextureStateShard {

        private final List<TextureStateShard> textures;

        private MultiTextureStateShard(List<TextureStateShard> textures) {
            super(() -> {
            }, () -> {
            });
            this.textures = List.copyOf(textures);
        }

        public static Builder builder() {
            return new Builder();
        }

        public List<TextureStateShard> textures() {
            return this.textures;
        }

        @Override
        public String toString() {
            return this.name + this.textures;
        }

        public static class Builder {

            private final List<TextureStateShard> textures = new ArrayList<>();

            private Builder() {
            }

            public Builder add(Identifier texture, boolean blur, boolean mipmap) {
                this.textures.add(new TextureStateShard(texture, blur, mipmap));
                return this;
            }

            public MultiTextureStateShard build() {
                return new MultiTextureStateShard(this.textures);
            }
        }
    }

    public static class ShaderStateShard extends RenderStateShard {

        private final @Nullable RenderPipeline pipeline;
        private final @Nullable Identifier shaderId;
        private final @Nullable String shaderName;

        public ShaderStateShard() {
            this(null, null, null);
        }

        public ShaderStateShard(Supplier<RenderPipeline> pipeline) {
            this(pipeline.get(), null, null);
        }

        public ShaderStateShard(Identifier shaderId) {
            this(null, shaderId, null);
        }

        public ShaderStateShard(String shaderName) {
            this(null, null, shaderName);
        }

        public ShaderStateShard(String shaderName, RenderPipeline pipeline) {
            this(pipeline, null, shaderName);
        }

        protected ShaderStateShard(String name, Identifier shaderId) {
            super(name, null, null);
            this.pipeline = null;
            this.shaderId = shaderId;
            this.shaderName = null;
        }

        private ShaderStateShard(@Nullable RenderPipeline pipeline, @Nullable Identifier shaderId, @Nullable String shaderName) {
            super("shader", null, null);
            this.pipeline = pipeline;
            this.shaderId = shaderId;
            this.shaderName = shaderName;
        }

        public @Nullable RenderPipeline pipeline() {
            return this.pipeline;
        }

        public @Nullable Identifier shaderId() {
            return this.shaderId;
        }

        public @Nullable String shaderName() {
            return this.shaderName;
        }

        @Override
        public String toString() {
            if (this.shaderId != null) {
                return this.name + "[" + this.shaderId + "]";
            }
            if (this.shaderName != null) {
                return this.name + "[" + this.shaderName + "]";
            }
            return this.name;
        }
    }

    public static class TransparencyStateShard extends RenderStateShard {

        private final @Nullable BlendFunction blendFunction;

        public TransparencyStateShard(String name, Runnable setupState, Runnable clearState) {
            this(name, null, setupState, clearState);
        }

        public TransparencyStateShard(String name, @Nullable BlendFunction blendFunction, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
            this.blendFunction = blendFunction;
        }

        public @Nullable BlendFunction blendFunction() {
            return this.blendFunction;
        }
    }

    public static class DepthTestStateShard extends RenderStateShard {

        private final CompareOp compareOp;
        private final boolean depthTest;

        public DepthTestStateShard(String name, int glMode) {
            this(name, switch (glMode) {
                case org.lwjgl.opengl.GL11C.GL_NEVER -> CompareOp.NEVER_PASS;
                case org.lwjgl.opengl.GL11C.GL_LESS -> CompareOp.LESS_THAN;
                case org.lwjgl.opengl.GL11C.GL_EQUAL -> CompareOp.EQUAL;
                case org.lwjgl.opengl.GL11C.GL_LEQUAL -> CompareOp.LESS_THAN_OR_EQUAL;
                case org.lwjgl.opengl.GL11C.GL_GREATER -> CompareOp.GREATER_THAN;
                case org.lwjgl.opengl.GL11C.GL_NOTEQUAL -> CompareOp.NOT_EQUAL;
                case org.lwjgl.opengl.GL11C.GL_GEQUAL -> CompareOp.GREATER_THAN_OR_EQUAL;
                default -> CompareOp.ALWAYS_PASS;
            });
        }

        public DepthTestStateShard(String name, CompareOp compareOp) {
            this(name, compareOp, true);
        }

        public DepthTestStateShard(String name, CompareOp compareOp, boolean depthTest) {
            super(name, null, null);
            this.compareOp = compareOp;
            this.depthTest = depthTest;
        }

        public CompareOp compareOp() {
            return this.compareOp;
        }

        public boolean depthTest() {
            return this.depthTest;
        }
    }

    public static class CullStateShard extends RenderStateShard {

        private final boolean cull;

        public CullStateShard(boolean cull) {
            super(cull ? "cull" : "no_cull", null, null);
            this.cull = cull;
        }

        public boolean cull() {
            return this.cull;
        }
    }

    public static class LightmapStateShard extends RenderStateShard {

        private final boolean lightmap;

        public LightmapStateShard(boolean lightmap) {
            super(lightmap ? "lightmap" : "no_lightmap", null, null);
            this.lightmap = lightmap;
        }

        public boolean lightmap() {
            return this.lightmap;
        }
    }

    public static class OverlayStateShard extends RenderStateShard {

        private final boolean overlay;

        public OverlayStateShard(boolean overlay) {
            super(overlay ? "overlay" : "no_overlay", null, null);
            this.overlay = overlay;
        }

        public boolean overlay() {
            return this.overlay;
        }
    }

    public static class LayeringStateShard extends RenderStateShard {

        private final LayeringTransform transform;

        public LayeringStateShard(String name, LayeringTransform transform) {
            super(name, null, null);
            this.transform = transform;
        }

        public LayeringTransform transform() {
            return this.transform;
        }
    }

    public static class OutputStateShard extends RenderStateShard {

        public OutputStateShard(String name, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
        }
    }

    public static class TexturingStateShard extends RenderStateShard {

        private final TextureTransform transform;

        public TexturingStateShard(String name, Runnable setupState, Runnable clearState) {
            this(name, TextureTransform.DEFAULT_TEXTURING, setupState, clearState);
        }

        public TexturingStateShard(String name, TextureTransform transform, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
            this.transform = transform;
        }

        public TextureTransform transform() {
            return this.transform;
        }
    }

    public static class WriteMaskStateShard extends RenderStateShard {

        private final boolean color;
        private final boolean depth;

        public WriteMaskStateShard(boolean color, boolean depth) {
            super("write_mask", null, null);
            this.color = color;
            this.depth = depth;
        }

        public boolean color() {
            return this.color;
        }

        public boolean depth() {
            return this.depth;
        }
    }

    public static class LineStateShard extends RenderStateShard {

        private final float width;

        public LineStateShard(float width) {
            super("line", null, null);
            this.width = width;
        }

        public float width() {
            return this.width;
        }
    }

    public static class ColorLogicStateShard extends RenderStateShard {

        private final LogicOp operation;

        public ColorLogicStateShard(String name, LogicOp operation, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
            this.operation = operation;
        }

        public LogicOp operation() {
            return this.operation;
        }

        public enum LogicOp {
            CLEAR,
            AND,
            AND_REVERSE,
            COPY,
            AND_INVERTED,
            NOOP,
            XOR,
            OR,
            NOR,
            EQUIV,
            INVERT,
            OR_REVERSE,
            COPY_INVERTED,
            OR_INVERTED,
            NAND,
            SET
        }
    }

    public static final EmptyTextureStateShard NO_TEXTURE = new EmptyTextureStateShard(() -> {
    }, () -> {
    });

    public static final TransparencyStateShard NO_TRANSPARENCY = new TransparencyStateShard("no_transparency", () -> {
    }, () -> {
    });
    public static final TransparencyStateShard ADDITIVE_TRANSPARENCY = new TransparencyStateShard("additive_transparency", BlendFunction.ADDITIVE, () -> {
    }, () -> {
    });
    public static final TransparencyStateShard LIGHTNING_TRANSPARENCY = new TransparencyStateShard("lightning_transparency", BlendFunction.LIGHTNING, () -> {
    }, () -> {
    });
    public static final TransparencyStateShard GLINT_TRANSPARENCY = new TransparencyStateShard("glint_transparency", BlendFunction.GLINT, () -> {
    }, () -> {
    });
    public static final TransparencyStateShard CRUMBLING_TRANSPARENCY = new TransparencyStateShard("crumbling_transparency", BlendFunction.TRANSLUCENT, () -> {
    }, () -> {
    });
    public static final TransparencyStateShard TRANSLUCENT_TRANSPARENCY = new TransparencyStateShard("translucent_transparency", BlendFunction.TRANSLUCENT, () -> {
    }, () -> {
    });

    public static final DepthTestStateShard NO_DEPTH_TEST = new DepthTestStateShard("no_depth_test", CompareOp.ALWAYS_PASS, false);
    public static final DepthTestStateShard EQUAL_DEPTH_TEST = new DepthTestStateShard("equal_depth_test", CompareOp.EQUAL);
    public static final DepthTestStateShard LEQUAL_DEPTH_TEST = new DepthTestStateShard("lequal_depth_test", CompareOp.LESS_THAN_OR_EQUAL);
    public static final DepthTestStateShard GREATER_DEPTH_TEST = new DepthTestStateShard("greater_depth_test", CompareOp.GREATER_THAN);

    public static final CullStateShard CULL = new CullStateShard(true);
    public static final CullStateShard NO_CULL = new CullStateShard(false);

    public static final LightmapStateShard LIGHTMAP = new LightmapStateShard(true);
    public static final LightmapStateShard NO_LIGHTMAP = new LightmapStateShard(false);

    public static final OverlayStateShard OVERLAY = new OverlayStateShard(true);
    public static final OverlayStateShard NO_OVERLAY = new OverlayStateShard(false);

    public static final LayeringStateShard NO_LAYERING = new LayeringStateShard("no_layering", LayeringTransform.NO_LAYERING);
    public static final LayeringStateShard POLYGON_OFFSET_LAYERING = new LayeringStateShard("polygon_offset_layering", LayeringTransform.VIEW_OFFSET_Z_LAYERING);
    public static final LayeringStateShard VIEW_OFFSET_Z_LAYERING = new LayeringStateShard("view_offset_z_layering", LayeringTransform.VIEW_OFFSET_Z_LAYERING);

    public static final TexturingStateShard DEFAULT_TEXTURING = new TexturingStateShard("default_texturing", () -> {
    }, () -> {
    });
    public static final TexturingStateShard NO_TEXTURING = new TexturingStateShard("no_texturing", TextureTransform.DEFAULT_TEXTURING, () -> {
    }, () -> {
    });

    public static final WriteMaskStateShard COLOR_DEPTH_WRITE = new WriteMaskStateShard(true, true);
    public static final WriteMaskStateShard COLOR_WRITE = new WriteMaskStateShard(true, false);
    public static final WriteMaskStateShard DEPTH_WRITE = new WriteMaskStateShard(false, true);

    public static final LineStateShard NO_LINE = new LineStateShard(0.0F);

    public static final ColorLogicStateShard NO_COLOR_LOGIC = new ColorLogicStateShard("no_color_logic", ColorLogicStateShard.LogicOp.NOOP, () -> {
    }, () -> {
    });

    public static final ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER =
            new ShaderStateShard("rendertype_entity_translucent_emissive", RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE);
}
