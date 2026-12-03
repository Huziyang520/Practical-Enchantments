// Reads the candidate this goal picked. An accessor is used instead of a shadow field because the
// annotation processor does not emit refmap entries for shadow fields, which breaks on SRG runtimes.

package com.practicalenchantments.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.DefendVillageTargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DefendVillageTargetGoal.class)
public interface DefendVillageTargetGoalAccessor {
	@Accessor("potentialTarget")
	LivingEntity practicalEnchantments$potentialTarget();
}
