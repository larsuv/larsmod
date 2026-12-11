package com.larscrafter14.testmod.client.mixin;

import com.larscrafter14.testmod.client.LarsModClientMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(Entity.class)
public abstract class EntityGlowingMixin {
	@Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
	private void playerHighlighter$glowOnlyWhenTabPressedOrPlayerIsTracked(CallbackInfoReturnable<Boolean> cir) {
		Entity self = (Entity) (Object) this;

		if (self instanceof Player && (LarsModClientMod.isHighlightActive() || Objects.equals(LarsModClientMod.CONFIG.trackPlayer, self.getPlainTextName()))) {
			cir.setReturnValue(true);
		}
	}
}
