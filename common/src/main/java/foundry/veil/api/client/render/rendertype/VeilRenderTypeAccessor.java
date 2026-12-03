package foundry.veil.api.client.render.rendertype;

import foundry.veil.impl.client.render.pipeline.ShaderProgramShard;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Provides access to the individual shards of a {@link RenderType}.
 *
 * @author Ocelot
 */
public interface VeilRenderTypeAccessor {

    /**
     * @return The state deciding what textures should be bound
     */
    RenderStateShard.EmptyTextureStateShard textureState();

    /**
     * @return The state deciding what shader to use
     */
    RenderStateShard.ShaderStateShard shaderState();

    /**
     * @return The blend state
     */
    RenderStateShard.TransparencyStateShard transparencyState();

    /**
     * @return The depth test state
     */
    RenderStateShard.DepthTestStateShard depthTestState();

    /**
     * @return The cull state
     */
    RenderStateShard.CullStateShard cullState();

    /**
     * @return The lightmap state
     */
    RenderStateShard.LightmapStateShard lightmapState();

    /**
     * @return The overlay state
     */
    RenderStateShard.OverlayStateShard overlayState();

    /**
     * @return The layering state
     */
    RenderStateShard.LayeringStateShard layeringState();

    /**
     * @return The output state
     */
    RenderStateShard.OutputStateShard outputState();

    /**
     * @return The texturing state
     */
    RenderStateShard.TexturingStateShard texturingState();

    /**
     * @return The write mask state
     */
    RenderStateShard.WriteMaskStateShard writeMaskState();

    /**
     * @return The line state
     */
    RenderStateShard.LineStateShard lineState();

    /**
     * @return The color logic state
     */
    RenderStateShard.ColorLogicStateShard colorLogicState();

    /**
     * @return Whether the render type affects outlines
     */
    boolean outline();

    /**
     * @return An immutable view of all states in the render type
     */
    List<RenderStateShard> states();

    /**
     * @return The Veil shader location in this shard or <code>null</code> if not defined or a vanilla shader
     * @since 3.3.0
     */
    default @Nullable Identifier veilShaderId() {
        if (this.shaderState() instanceof ShaderProgramShard shard) {
            return shard.getShader();
        }
        return this.shaderState().shaderId();
    }
}
