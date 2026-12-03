package foundry.veil.impl.client.render.rendertype;

import com.mojang.blaze3d.platform.NativeImage;
import foundry.veil.Veil;
import foundry.veil.api.client.render.rendertype.RenderStateShard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public class WhiteTextureStateShard extends RenderStateShard.EmptyTextureStateShard {

    private static final Identifier TEXTURE = Veil.veilPath("special/white.png");
    private static boolean registered;

    public WhiteTextureStateShard() {
        super(WhiteTextureStateShard::ensureTexture, () -> {
        });
    }

    private static void ensureTexture() {
        if (registered) {
            return;
        }
        registered = true;
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        NativeImage image = new NativeImage(1, 1, false);
        image.setPixelABGR(0, 0, -1);
        textureManager.register(TEXTURE, new DynamicTexture(() -> "Veil White", image));
    }

    @Override
    public Identifier texture() {
        ensureTexture();
        return TEXTURE;
    }
}
