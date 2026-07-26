package com.makeforge.forgehud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ForgeHudScreen extends Screen {

	private final Screen parent;

	public ForgeHudScreen(Screen parent) {
		super(Component.literal("ForgeHUD Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int columnWidth = 160;
		int leftX = this.width / 2 - columnWidth - 4;
		int rightX = this.width / 2 + 4;
		int startY = 34;

		HudModule[] modules = HudModule.values();
		int perColumn = (modules.length + 1) / 2;

		for (int i = 0; i < modules.length; i++) {
			HudModule module = modules[i];
			HudConfig.ModuleData data = HudConfig.get().module(module);

			int x = (i < perColumn) ? leftX : rightX;
			int y = startY + ((i < perColumn) ? i : i - perColumn) * 20;

			this.addRenderableWidget(Button.builder(moduleLabel(module), button -> {
				data.enabled = !data.enabled;
				button.setMessage(moduleLabel(module));
			}).bounds(x, y, columnWidth, 18).build());
		}

		int bottom = startY + perColumn * 20 + 6;

		this.addRenderableWidget(Button.builder(masterLabel(), button -> {
			HudConfig.get().masterEnabled = !HudConfig.get().masterEnabled;
			button.setMessage(masterLabel());
		}).bounds(leftX, bottom, columnWidth, 20).build());

		this.addRenderableWidget(Button.builder(shadowLabel(), button -> {
			HudConfig.get().textShadow = !HudConfig.get().textShadow;
			button.setMessage(shadowLabel());
		}).bounds(rightX, bottom, columnWidth, 20).build());

		this.addRenderableWidget(Button.builder(colorLabel(), button -> {
			HudColors.cycle();
			button.setMessage(colorLabel());
		}).bounds(leftX, bottom + 24, columnWidth, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Clear death point"), button -> {
			HudConfig.get().hasDeath = false;
			HudConfig.save();
		}).bounds(rightX, bottom + 24, columnWidth, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Move HUD elements..."),
				button -> this.minecraft.setScreen(new HudEditorScreen(this))
		).bounds(leftX, bottom + 48, columnWidth, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
				.bounds(rightX, bottom + 48, columnWidth, 20).build());
	}

	private Component masterLabel() {
		return Component.literal("HUD: " + (HudConfig.get().masterEnabled ? "ON" : "OFF"));
	}

	private Component shadowLabel() {
		return Component.literal("Text shadow: " + (HudConfig.get().textShadow ? "ON" : "OFF"));
	}

	private Component colorLabel() {
		return Component.literal("Text colour: " + HudColors.currentName());
	}

	private Component moduleLabel(HudModule module) {
		String label = module.label;
		if (label.length() > 24) {
			label = label.substring(0, 23) + "...";
		}
		return Component.literal(label + ": " + (HudConfig.get().module(module).enabled ? "ON" : "OFF"));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFFFF);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		HudConfig.save();
		if (this.minecraft != null) {
			this.minecraft.setScreen(this.parent);
		}
	}
}
