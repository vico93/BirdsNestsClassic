package panda.birdsnests.mixin.client;

import net.minecraft.client.render.item.ItemModelShaper;
import net.minecraft.client.resource.model.ModelIdentifier;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import panda.birdsnests.BirdsNests;

/** Bind both legacy metadata values to their separate item model resources. */
@Mixin(ItemModelShaper.class)
public abstract class ItemModelShaperMixin {
    @Shadow
    public abstract void register(Item item, int metadata, ModelIdentifier location);

    @Inject(method = "<init>", at = @At("TAIL"))
    private void birdsnests$registerModels(CallbackInfo ci) {
        Item nest = BirdsNests.nest;
        register(nest, 0, new ModelIdentifier("birdsnests:birdsnest", "inventory"));
        register(nest, 1, new ModelIdentifier("birdsnests:birdsnest32", "inventory"));
    }
}
