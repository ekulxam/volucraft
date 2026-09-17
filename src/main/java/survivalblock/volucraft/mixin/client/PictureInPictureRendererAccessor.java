//? if >=26.3 {
/*package survivalblock.volucraft.mixin.client;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@SuppressWarnings({"UnusedMixin", "unused"})
@Mixin(PictureInPictureRenderer.class)
public interface PictureInPictureRendererAccessor {
    @Accessor("textureView")
    GpuTextureView volucraft$getTextureView();

    @Accessor("depthTextureView")
    GpuTextureView volucraft$getDepthTextureView();
}
*///?}