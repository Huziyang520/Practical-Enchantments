// 把旧的服务端配置文件一次性迁移到主菜单可编辑的本地配置文件。

package com.practicalenchantments.config;

import com.practicalenchantments.PracticalEnchantments;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigMigration {
	private static final String[] LEGACY = {
			"practical_enchantments-synced.toml",
			"practical_enchantments-server.toml",
			"practical_enchantments-common.toml"
	};
	private static final String TARGET = "practical_enchantments-local.toml";

	private ConfigMigration() {
	}

	public static void migrateLocal() {
		Path dir = Path.of("config");
		Path target = dir.resolve(TARGET);
		if (Files.isRegularFile(target)) {
			return;
		}
		for (String name : LEGACY) {
			Path source = dir.resolve(name);
			if (!Files.isRegularFile(source)) {
				continue;
			}
			try {
				Files.copy(source, target);
				Files.move(source, dir.resolve(name + ".migrated"), StandardCopyOption.REPLACE_EXISTING);
				PracticalEnchantments.info("[PracticalEnchantments] 配置已迁移: {} -> {}", name, TARGET);
			} catch (IOException error) {
				PracticalEnchantments.info("[PracticalEnchantments] 配置迁移失败 {}: {}", name, error.getMessage());
			}
			return;
		}
	}
}
