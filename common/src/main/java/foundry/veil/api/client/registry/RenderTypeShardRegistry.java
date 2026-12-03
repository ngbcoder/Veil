package foundry.veil.api.client.registry;

import foundry.veil.api.client.render.rendertype.RenderStateShard;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jetbrains.annotations.ApiStatus;

import java.util.*;
import java.util.function.Predicate;

/**
 * <p>This allows custom render type shards to be registered. This allows custom code to be run for the setup and clear state of any render type.
 * {@link RenderTypeShardRegistry#addGenericShard(Predicate, RenderStateShard...)} also allows arbitrary injection into any render type created.</p>
 * <p><strong>This should be called during mod construction/init.</strong></p>
 *
 * @author Ocelot
 */
public final class RenderTypeShardRegistry {

    private static final Map<String, List<RenderStateShard>> SHARDS = new HashMap<>();
    private static final Set<GenericShard> GENERIC_SHARDS = new HashSet<>();
    private static final Set<RenderType> CREATED_RENDER_TYPES = Collections.newSetFromMap(new WeakHashMap<>());

    private RenderTypeShardRegistry() {
    }

    /**
     * Registers a render stage. The specified shards will only be added to the specific render type.
     *
     * @param renderType The render type to add the stage to
     * @param shards     The shards to add to all matching render types
     */
    public static synchronized void addShard(RenderType renderType, RenderStateShard... shards) {
        if (shards.length == 0) {
            return;
        }
        addShard(VeilRenderType.getName(renderType), shards);
    }

    /**
     * Registers a render stage. The specified shards will be added to the specified render type during construction.
     *
     * @param name   The name of the render type to add the stage to
     * @param shards The shards to add to all matching render types
     */
    public static synchronized void addShard(String name, RenderStateShard... shards) {
        if (shards.length == 0) {
            throw new IllegalArgumentException("No shards provided");
        }
        SHARDS.computeIfAbsent(name, unused -> new ArrayList<>()).addAll(Arrays.asList(shards));
    }

    /**
     * Registers a render stage. The specified shards will be added to all render types that match the specified filter during construction.
     *
     * @param filter The filter for what render types to add the stage to
     * @param shards The shards to add to all matching render types
     */
    public static synchronized void addGenericShard(Predicate<RenderType> filter, RenderStateShard... shards) {
        if (shards.length == 0) {
            throw new IllegalArgumentException("No shards provided");
        }
        GENERIC_SHARDS.add(new GenericShard(filter, shards));
    }

    /**
     * @param name The name of the render type
     * @return An immutable view of the shards registered for the specified render type name
     */
    @ApiStatus.Internal
    public static synchronized List<RenderStateShard> getShards(String name) {
        List<RenderStateShard> shards = SHARDS.get(name);
        return shards != null ? List.copyOf(shards) : List.of();
    }

    /**
     * @param renderType The render type to test
     * @return Whether the specified render type matches any registered generic shard filters
     */
    @ApiStatus.Internal
    public static synchronized boolean hasGenericShards(RenderType renderType) {
        for (GenericShard shard : GENERIC_SHARDS) {
            if (shard.filter.test(renderType)) {
                return true;
            }
        }
        return false;
    }

    // Implementation

    @ApiStatus.Internal
    public static synchronized void inject(RenderType renderType) {
        CREATED_RENDER_TYPES.add(renderType);
    }

    private record GenericShard(Predicate<RenderType> filter, RenderStateShard[] shards) {
    }
}
