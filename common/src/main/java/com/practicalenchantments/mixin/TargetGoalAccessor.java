// 读取 TargetGoal 的受保护 mob 字段。

package com.practicalenchantments.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TargetGoal.class)
public interface TargetGoalAccessor {
	@Accessor("mob")
	Mob pe$getMob();
}
