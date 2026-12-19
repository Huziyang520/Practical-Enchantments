// 斯安威斯坦故障线：加速超过阈值后，屏幕上闪出成片的赛博故障块、撕裂带与锯齿线，速度越高越密越深。

package com.practicalenchantments.client;

import com.practicalenchantments.config.Tunables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.RandomSource;

public final class SandevistanGlitchClient {
	private static final int[] COLORS = {0xE6005C, 0x00C8FF, 0xFF1E3C, 0xFFFFFF, 0x7A1FFF, 0xFFD400};
	private static final long SLICE_MILLIS = 55L;

	private SandevistanGlitchClient() {
	}

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.level == null) {
			return;
		}
		int bonus = SandevistanGlitchState.bonusPercent();
		int threshold = Tunables.sandevistanGlitchThresholdPercent();
		if (bonus < threshold) {
			return;
		}
		float gain = Tunables.sandevistanGlitchIntensityPercent() / 100.0F;
		if (gain <= 0.0F) {
			return;
		}
		int death = Tunables.sandevistanDeathThresholdPercent();
		float progress = death > threshold
				? Math.min(1.0F, Math.max(0.0F, (bonus - threshold) / (float) (death - threshold)))
				: 1.0F;
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		if (width <= 0 || height <= 0) {
			return;
		}
		RandomSource random = RandomSource.create(System.currentTimeMillis() / SLICE_MILLIS * 0x9E3779B97F4A7C15L);
		int count = Math.max(1, Math.round((5.0F + 36.0F * progress) * gain));
		for (int i = 0; i < count; i++) {
			int color = COLORS[random.nextInt(COLORS.length)];
			int alpha = Math.min(230, 46 + random.nextInt(50) + Math.round(110.0F * progress));
			int argb = (alpha << 24) | color;
			int kind = random.nextInt(100);
			if (kind < 45) {
				drawTear(graphics, random, width, height, progress, argb, alpha);
			} else if (kind < 80) {
				drawBlock(graphics, random, width, height, progress, argb, alpha);
			} else {
				drawZigzag(graphics, random, width, height, progress, argb);
			}
		}
		if (random.nextInt(100) < 30 + 70 * progress) {
			int bands = 1 + random.nextInt(1 + (int) (2.0F * progress));
			for (int i = 0; i < bands; i++) {
				drawTearBand(graphics, random, width, height, progress, alphaFloor(progress));
			}
		}
	}

	private static int alphaFloor(float progress) {
		return Math.min(230, 60 + Math.round(120.0F * progress));
	}

	private static int bandY(RandomSource random, int height) {
		int roll = random.nextInt(100);
		int band = Math.max(1, height / 6);
		if (roll < 35) {
			return random.nextInt(band);
		}
		if (roll < 70) {
			return Math.max(0, height - band - random.nextInt(band));
		}
		return random.nextInt(height);
	}

	private static void drawTear(GuiGraphicsExtractor graphics, RandomSource random, int width, int height,
			float progress, int argb, int alpha) {
		int length = 24 + random.nextInt(Math.max(24, (int) (width * (0.22F + 0.30F * progress))));
		int x = random.nextInt(Math.max(1, width - length + 1));
		int y = bandY(random, height);
		int thickness = 2 + random.nextInt(2 + (int) (4.0F + 4.0F * progress));
		graphics.fill(x, y, Math.min(width, x + length), Math.min(height, y + thickness), argb);
		if (random.nextInt(100) < 60) {
			int offset = 2 + random.nextInt(4 + (int) (4.0F * progress));
			graphics.fill(Math.min(width, x + offset), Math.min(height, y + thickness),
					Math.min(width, x + length + offset), Math.min(height, y + thickness + 1),
					(alpha << 24) | 0xFFFFFF);
		}
	}

	private static void drawBlock(GuiGraphicsExtractor graphics, RandomSource random, int width, int height,
			float progress, int argb, int alpha) {
		int blockWidth = 6 + random.nextInt(16 + (int) (60.0F * progress));
		int blockHeight = 4 + random.nextInt(4 + (int) (16.0F * progress));
		int x = random.nextInt(Math.max(1, width - blockWidth));
		int y = bandY(random, height);
		graphics.fill(x, y, Math.min(width, x + blockWidth), Math.min(height, y + blockHeight), argb);
		if (random.nextInt(100) < 45) {
			graphics.fill(x + 3, Math.min(height, y + blockHeight),
					Math.min(width, x + blockWidth + 3), Math.min(height, y + blockHeight + 2),
					(alpha << 24) | 0x00C8FF);
		}
	}

	private static void drawZigzag(GuiGraphicsExtractor graphics, RandomSource random, int width, int height,
			float progress, int argb) {
		int x = random.nextInt(width);
		int y = bandY(random, height);
		int steps = 3 + random.nextInt(4);
		for (int step = 0; step < steps; step++) {
			int length = 10 + random.nextInt(20 + (int) (30.0F * progress));
			int thickness = 2 + random.nextInt(2 + (int) (3.0F * progress));
			int left = Math.max(0, Math.min(width - 1, x));
			graphics.fill(left, Math.min(height - 1, y), Math.min(width, left + length),
					Math.min(height, y + thickness), argb);
			x += random.nextBoolean() ? length / 2 : -length / 2;
			y += 2 + random.nextInt(2 + (int) (4.0F * progress));
		}
	}

	private static void drawTearBand(GuiGraphicsExtractor graphics, RandomSource random, int width, int height,
			float progress, int alpha) {
		int color = COLORS[random.nextInt(COLORS.length)];
		int bandHeight = 3 + random.nextInt(4 + (int) (10.0F * progress));
		int y = random.nextInt(Math.max(1, height - bandHeight));
		int split = width / 5 + random.nextInt(Math.max(1, width * 3 / 5));
		int shift = 6 + random.nextInt(8 + (int) (26.0F * progress));
		int bandAlpha = Math.min(180, alpha + 20);
		int argb = (bandAlpha << 24) | color;
		graphics.fill(0, y, split, y + bandHeight, argb);
		graphics.fill(split + shift, y, width, y + bandHeight, argb);
		graphics.fill(split, y, Math.min(width, split + shift), y + bandHeight,
				((bandAlpha / 2) << 24) | 0x101014);
		graphics.fill(Math.max(0, split - 3), y, split, y + bandHeight, (bandAlpha << 24) | 0xFFFFFF);
	}
}
