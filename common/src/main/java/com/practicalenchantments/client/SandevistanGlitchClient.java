// 斯安威斯坦故障线：加速超过阈值后，屏幕上零星闪出赛博故障线与色块，速度越高越密、越亮。

package com.practicalenchantments.client;

import com.practicalenchantments.config.Tunables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.RandomSource;

public final class SandevistanGlitchClient {
	private static final int[] COLORS = {0xFF2E97, 0x28E0FF, 0xFF405E, 0xFFFFFF, 0xB07CFF, 0xFFE25C};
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
		int count = Math.max(1, Math.round((4.0F + 32.0F * progress) * gain));
		for (int i = 0; i < count; i++) {
			int color = COLORS[random.nextInt(COLORS.length)];
			int alpha = Math.min(170, 22 + random.nextInt(45) + Math.round(55.0F * progress));
			int argb = (alpha << 24) | color;
			if (random.nextInt(100) < 60) {
				drawTear(graphics, random, width, height, progress, argb, alpha);
			} else {
				drawBlock(graphics, random, width, height, progress, argb, alpha);
			}
		}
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
		int length = 8 + random.nextInt(Math.max(16, (int) (width * (0.10F + 0.22F * progress))));
		int x = random.nextInt(Math.max(1, width - length + 1));
		int y = bandY(random, height);
		int thickness = 1 + random.nextInt(1 + (int) (1.0F + 2.0F * progress));
		graphics.fill(x, y, Math.min(width, x + length), Math.min(height, y + thickness), argb);
		if (random.nextInt(100) < 45) {
			int offset = 1 + random.nextInt(3);
			graphics.fill(Math.min(width, x + offset), Math.min(height, y + thickness),
					Math.min(width, x + length + offset), Math.min(height, y + thickness + 1),
					(alpha << 24) | 0xFFFFFF);
		}
	}

	private static void drawBlock(GuiGraphicsExtractor graphics, RandomSource random, int width, int height,
			float progress, int argb, int alpha) {
		int blockWidth = 3 + random.nextInt(10 + (int) (30.0F * progress));
		int blockHeight = 2 + random.nextInt(3 + (int) (7.0F * progress));
		int x = random.nextInt(Math.max(1, width - blockWidth));
		int y = bandY(random, height);
		graphics.fill(x, y, Math.min(width, x + blockWidth), Math.min(height, y + blockHeight), argb);
		if (random.nextInt(100) < 40) {
			graphics.fill(x + 2, Math.min(height, y + blockHeight),
					Math.min(width, x + blockWidth + 2), Math.min(height, y + blockHeight + 1),
					(alpha << 24) | 0x28E0FF);
		}
	}
}
