package com.makeforge.forgehud;

public enum HudModule {
	INFO("Info (coords, biome, FPS, clock)", true, 0.0F, 0.0F),
	DURABILITY("Armor & tool durability", true, 0.0F, 0.45F),
	EFFECTS("Potion effect timers", true, 1.0F, 0.0F),
	TARGET("Target health (under crosshair)", true, 0.5F, 0.56F),
	KEYSTROKES("Keystrokes", true, 0.02F, 0.72F),
	NETWORK("Ping & TPS", true, 0.0F, 0.20F),
	CPS("CPS counter", true, 0.02F, 0.93F),
	SPEED("Speed (blocks/sec)", true, 0.0F, 0.30F),
	LIGHT("Light level & mob spawn warning", true, 0.0F, 0.35F),
	STATS("Armor points, saturation, air", true, 1.0F, 0.40F),
	SESSION("Session timer", false, 1.0F, 0.55F),
	DEATH("Last death point", true, 1.0F, 0.65F),
	NETHER("Nether <-> Overworld coords", false, 0.0F, 0.10F);

	public final String label;
	public final boolean defaultEnabled;
	public final float defaultX;
	public final float defaultY;

	HudModule(String label, boolean defaultEnabled, float defaultX, float defaultY) {
		this.label = label;
		this.defaultEnabled = defaultEnabled;
		this.defaultX = defaultX;
		this.defaultY = defaultY;
	}

	public String id() {
		return name().toLowerCase();
	}
}
