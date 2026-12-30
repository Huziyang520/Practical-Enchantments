// 给箭矢实体增加同步给客户端的自定义贴图标识。

package com.practicalenchantments.mixin;

import com.practicalenchantments.support.PeArrowSkinSync;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowSkinMixin implements PeArrowSkinSync {
	@Unique
	private static final EntityDataAccessor<String> pe$ARROW_SKIN = SynchedEntityData.defineId(
			AbstractArrow.class, EntityDataSerializers.STRING);
	@Shadow
	protected SynchedEntityData entityData;

	@Inject(method = "defineSynchedData", at = @At("TAIL"), require = 1)
	private void pe$defineArrowSkin(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(pe$ARROW_SKIN, "");
	}

	@Override
	public void pe$setArrowSkinId(String skinId) {
		this.entityData.set(pe$ARROW_SKIN, skinId == null ? "" : skinId);
	}

	@Override
	public String pe$getArrowSkinId() {
		return this.entityData.get(pe$ARROW_SKIN);
	}
}