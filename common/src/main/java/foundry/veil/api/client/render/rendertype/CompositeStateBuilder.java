package foundry.veil.api.client.render.rendertype;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mutable description of a dynamic render type. In 26.3 vanilla render types are immutable retained
 * objects, so this builder collects the legacy state shards and translates them into a
 * {@link net.minecraft.client.renderer.rendertype.RenderSetup} when {@link #create} is called.
 *
 * @author Ocelot
 */
@ApiStatus.Internal
public final class CompositeStateBuilder implements VeilRenderTypeBuilder, VeilRenderTypeAccessor {

    private RenderStateShard.EmptyTextureStateShard textureState = RenderStateShard.NO_TEXTURE;
    private RenderStateShard.ShaderStateShard shaderState = new RenderStateShard.ShaderStateShard();
    private RenderStateShard.TransparencyStateShard transparencyState = RenderStateShard.NO_TRANSPARENCY;
    private RenderStateShard.DepthTestStateShard depthTestState = RenderStateShard.LEQUAL_DEPTH_TEST;
    private RenderStateShard.CullStateShard cullState = RenderStateShard.CULL;
    private RenderStateShard.LightmapStateShard lightmapState = RenderStateShard.NO_LIGHTMAP;
    private RenderStateShard.OverlayStateShard overlayState = RenderStateShard.NO_OVERLAY;
    private RenderStateShard.LayeringStateShard layeringState = RenderStateShard.NO_LAYERING;
    private RenderStateShard.OutputStateShard outputState = new RenderStateShard.OutputStateShard("no_output", () -> {
    }, () -> {
    });
    private RenderStateShard.TexturingStateShard texturingState = RenderStateShard.DEFAULT_TEXTURING;
    private RenderStateShard.WriteMaskStateShard writeMaskState = RenderStateShard.COLOR_DEPTH_WRITE;
    private RenderStateShard.LineStateShard lineState = RenderStateShard.NO_LINE;
    private RenderStateShard.ColorLogicStateShard colorLogicState = RenderStateShard.NO_COLOR_LOGIC;

    private final List<RenderStateShard> layers = new ArrayList<>();
    private boolean outline;
    private String name = "unnamed";

    @Override
    public CompositeStateBuilder textureState(RenderStateShard.EmptyTextureStateShard state) {
        this.textureState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder shaderState(RenderStateShard.ShaderStateShard state) {
        this.shaderState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder transparencyState(RenderStateShard.TransparencyStateShard state) {
        this.transparencyState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder depthTestState(RenderStateShard.DepthTestStateShard state) {
        this.depthTestState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder cullState(RenderStateShard.CullStateShard state) {
        this.cullState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder lightmapState(RenderStateShard.LightmapStateShard state) {
        this.lightmapState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder overlayState(RenderStateShard.OverlayStateShard state) {
        this.overlayState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder layeringState(RenderStateShard.LayeringStateShard state) {
        this.layeringState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder outputState(RenderStateShard.OutputStateShard state) {
        this.outputState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder texturingState(RenderStateShard.TexturingStateShard state) {
        this.texturingState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder writeMaskState(RenderStateShard.WriteMaskStateShard state) {
        this.writeMaskState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder lineState(RenderStateShard.LineStateShard state) {
        this.lineState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder colorLogicState(RenderStateShard.ColorLogicStateShard state) {
        this.colorLogicState = state;
        return this;
    }

    @Override
    public CompositeStateBuilder addLayer(RenderStateShard shard) {
        this.layers.add(shard);
        return this;
    }

    @Override
    public RenderType create(String name, VertexFormat format, PrimitiveTopology topology, int bufferSize,
                             boolean affectsCrumbling, boolean sortOnUpload, boolean outline) {
        this.name = name;
        return VeilRenderType.createRenderType(name, format, topology, bufferSize, affectsCrumbling, sortOnUpload, outline, this);
    }

    @Override
    public RenderStateShard.EmptyTextureStateShard textureState() {
        return this.textureState;
    }

    @Override
    public RenderStateShard.ShaderStateShard shaderState() {
        return this.shaderState;
    }

    @Override
    public RenderStateShard.TransparencyStateShard transparencyState() {
        return this.transparencyState;
    }

    @Override
    public RenderStateShard.DepthTestStateShard depthTestState() {
        return this.depthTestState;
    }

    @Override
    public RenderStateShard.CullStateShard cullState() {
        return this.cullState;
    }

    @Override
    public RenderStateShard.LightmapStateShard lightmapState() {
        return this.lightmapState;
    }

    @Override
    public RenderStateShard.OverlayStateShard overlayState() {
        return this.overlayState;
    }

    @Override
    public RenderStateShard.LayeringStateShard layeringState() {
        return this.layeringState;
    }

    @Override
    public RenderStateShard.OutputStateShard outputState() {
        return this.outputState;
    }

    @Override
    public RenderStateShard.TexturingStateShard texturingState() {
        return this.texturingState;
    }

    @Override
    public RenderStateShard.WriteMaskStateShard writeMaskState() {
        return this.writeMaskState;
    }

    @Override
    public RenderStateShard.LineStateShard lineState() {
        return this.lineState;
    }

    @Override
    public RenderStateShard.ColorLogicStateShard colorLogicState() {
        return this.colorLogicState;
    }

    @Override
    public boolean outline() {
        return this.outline;
    }

    @Override
    public List<RenderStateShard> states() {
        List<RenderStateShard> states = new ArrayList<>(16 + this.layers.size());
        states.add(this.textureState);
        states.add(this.shaderState);
        states.add(this.transparencyState);
        states.add(this.depthTestState);
        states.add(this.cullState);
        states.add(this.lightmapState);
        states.add(this.overlayState);
        states.add(this.layeringState);
        states.add(this.outputState);
        states.add(this.texturingState);
        states.add(this.writeMaskState);
        states.add(this.lineState);
        states.add(this.colorLogicState);
        states.addAll(this.layers);
        return Collections.unmodifiableList(states);
    }

    public List<RenderStateShard> layers() {
        return this.layers;
    }

    public String name() {
        return this.name;
    }

    public void outline(boolean outline) {
        this.outline = outline;
    }
}
