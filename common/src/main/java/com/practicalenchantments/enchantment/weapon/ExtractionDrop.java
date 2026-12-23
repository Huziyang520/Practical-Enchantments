// 异次元撷取的一条掉落规则：实体或实体标签 → 物品或物品标签。

package com.practicalenchantments.enchantment.weapon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public record ExtractionDrop(Optional<ResourceKey<EntityType<?>>> entity,
		Optional<TagKey<EntityType<?>>> entityTag,
		Optional<ResourceKey<Item>> item,
		Optional<TagKey<Item>> itemTag,
		float chance, int minCount, int maxCount, int weight) {

	public static final Codec<ExtractionDrop> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ResourceKey.codec(Registries.ENTITY_TYPE).optionalFieldOf("entity").forGetter(ExtractionDrop::entity),
			TagKey.codec(Registries.ENTITY_TYPE).optionalFieldOf("entity_tag").forGetter(ExtractionDrop::entityTag),
			ResourceKey.codec(Registries.ITEM).optionalFieldOf("item").forGetter(ExtractionDrop::item),
			TagKey.codec(Registries.ITEM).optionalFieldOf("item_tag").forGetter(ExtractionDrop::itemTag),
			Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ExtractionDrop::chance),
			Codec.INT.optionalFieldOf("min_count", 1).forGetter(ExtractionDrop::minCount),
			Codec.INT.optionalFieldOf("max_count", 1).forGetter(ExtractionDrop::maxCount),
			Codec.INT.optionalFieldOf("weight", 1).forGetter(ExtractionDrop::weight)
	).apply(instance, ExtractionDrop::new));

	/** 掉落时的选中权重，至少为 1。 */
	public int effectiveWeight() {
		return Math.max(1, this.weight);
	}

	/** 该条目是否匹配被击杀的生物。 */
	public boolean matches(LivingEntity victim) {
		Holder.Reference<EntityType<?>> holder = victim.getType().builtInRegistryHolder();
		if (this.entity.isPresent() && !holder.unwrapKey().map(this.entity.get()::equals).orElse(false)) {
			return false;
		}
		if (this.entityTag.isPresent() && !holder.is(this.entityTag.get())) {
			return false;
		}
		return this.entity.isPresent() || this.entityTag.isPresent();
	}

	/** 按数量范围与随机源生成一次掉落，无法解析时返回空堆叠。 */
	public ItemStack createStack(LivingEntity victim, HolderLookup.Provider registries) {
		int count = this.minCount;
		if (this.maxCount > this.minCount) {
			RandomSource random = victim.getRandom();
			count = this.minCount + random.nextInt(this.maxCount - this.minCount + 1);
		}
		if (count <= 0) {
			return ItemStack.EMPTY;
		}
		Holder<Item> picked = resolveItem(victim.getRandom(), registries);
		return picked == null ? ItemStack.EMPTY : new ItemStack(picked, count);
	}

	private Holder<Item> resolveItem(RandomSource random, HolderLookup.Provider registries) {
		if (this.item.isPresent()) {
			return registries.lookupOrThrow(Registries.ITEM).get(this.item.get())
					.map(holder -> (Holder<Item>) holder).orElse(null);
		}
		if (this.itemTag.isPresent()) {
			return registries.lookupOrThrow(Registries.ITEM).get(this.itemTag.get())
					.flatMap(set -> set.getRandomElement(random))
					.map(holder -> (Holder<Item>) holder).orElse(null);
		}
		return null;
	}
}
