package com.larscrafter14.larsmod.mixin;

import com.larscrafter14.larsmod.LarsModClientConfig;
import com.larscrafter14.larsmod.LarsModClientMod;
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
	private void playerHighlighter$glowOnlyWhenTabPressedOrPlayerIsTracked(
			CallbackInfoReturnable<Boolean> cir) {

		Entity self = (Entity) (Object) this;

		if (!(self instanceof Player player)) {
			return;
		}

		if (LarsModClientMod.isHighlightActive()
				|| Objects.equals(
				LarsModClientConfig.trackPlayer.get(),
				player.getPlainTextName()
		)) {
			cir.setReturnValue(true);
		}
	}
}