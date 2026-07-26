package com.makeforge.forgehud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Simple JSON config stored at config/forgehud.json.
 * Positions are stored as 0..1 screen fractions so the HUD scales with any resolution / GUI scale.
 */
public class HudConfig {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static HudConfig INSTANCE = new HudConfig();

	public boolean masterEnabled = true;
	public boolean textShadow = true;

	/** Index into HudColors.PRESETS. */
	public int colorIndex = 0;

	/** Last death point, remembered between sessions. */
	public boolean hasDeath = false;
	public int deathX = 0;
	public int deathY = 0;
	public int deathZ = 0;
	public String deathDimension = "";
	public Map<String, ModuleData> modules = new LinkedHashMap<>();

	public static class ModuleData {
		public boolean enabled = true;
		public float x = 0.0F;
		public float y = 0.0F;

		public ModuleData() {
		}

		public ModuleData(boolean enabled, float x, float y) {
			this.enabled = enabled;
			this.x = x;
			this.y = y;
		}
	}

	public static HudConfig get() {
		return INSTANCE;
	}

	public ModuleData module(HudModule module) {
		ModuleData data = modules.get(module.id());
		if (data == null) {
			data = new ModuleData(module.defaultEnabled, module.defaultX, module.defaultY);
			modules.put(module.id(), data);
		}
		return data;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("forgehud.json");
	}

	public static void load() {
		try {
			Path path = path();
			if (Files.exists(path)) {
				String json = Files.readString(path);
				HudConfig loaded = GSON.fromJson(json, HudConfig.class);
				if (loaded != null) {
					INSTANCE = loaded;
					if (INSTANCE.modules == null) {
						INSTANCE.modules = new LinkedHashMap<>();
					}
				}
			}
		} catch (Exception e) {
			ForgeHudClient.LOGGER.warn("[ForgeHUD] Could not read config, using defaults.", e);
			INSTANCE = new HudConfig();
		}

		// Make sure every module has an entry.
		for (HudModule module : HudModule.values()) {
			INSTANCE.module(module);
		}
		save();
	}

	public static void save() {
		try {
			Path path = path();
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(INSTANCE));
		} catch (IOException e) {
			ForgeHudClient.LOGGER.warn("[ForgeHUD] Could not save config.", e);
		}
	}
}
