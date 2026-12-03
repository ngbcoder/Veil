package foundry.veil.api.client.render.rendertype;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Extended render type builder that adds support for custom layers.
 */
public interface VeilRenderTypeBuilder {

    VeilRenderTypeBuilder textureState(RenderStateShard.EmptyTextureStateShard state);

    VeilRenderTypeBuilder shaderState(RenderStateShard.ShaderStateShard state);

    VeilRenderTypeBuilder transparencyState(RenderStateShard.TransparencyStateShard state);

    VeilRenderTypeBuilder depthTestState(RenderStateShard.DepthTestStateShard state);

    VeilRenderTypeBuilder cullState(RenderStateShard.CullStateShard state);

    VeilRenderTypeBuilder lightmapState(RenderStateShard.LightmapStateShard state);

    VeilRenderTypeBuilder overlayState(RenderStateShard.OverlayStateShard state);

    VeilRenderTypeBuilder layeringState(RenderStateShard.LayeringStateShard state);

    VeilRenderTypeBuilder outputState(RenderStateShard.OutputStateShard state);

    VeilRenderTypeBuilder texturingState(RenderStateShard.TexturingStateShard state);

    VeilRenderTypeBuilder writeMaskState(RenderStateShard.WriteMaskStateShard state);

    VeilRenderTypeBuilder lineState(RenderStateShard.LineStateShard state);

    VeilRenderTypeBuilder colorLogicState(RenderStateShard.ColorLogicStateShard state);

    VeilRenderTypeBuilder addLayer(RenderStateShard shard);

    /**
     * Builds a vanilla retained render type from this builder.
     *
     * @param name             The debug name of the render type
     * @param format           The vertex format
     * @param topology         The primitive topology
     * @param bufferSize       The suggested buffer size
     * @param affectsCrumbling Whether this render type affects crumbling
     * @param sortOnUpload     Whether this render type should sort on upload
     * @param outline          Whether this render type affects outlines
     * @return The created render type
     */
    RenderType create(String name, VertexFormat format, PrimitiveTopology topology, int bufferSize,
                      boolean affectsCrumbling, boolean sortOnUpload, boolean outline);
}
