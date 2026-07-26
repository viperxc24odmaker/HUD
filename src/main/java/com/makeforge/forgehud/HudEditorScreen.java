package com.makeforge.forgehud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Drag any HUD module anywhere on screen. Positions are saved as screen fractions
 * so they stay put across resolutions and GUI scales.
 */
public class HudEditorScreen extends Screen {

	private final Screen parent;
	private HudModule dragging = null;
	private int grabOffsetX = 0;
	private int grabOffsetY = 0;

	public HudEditorScreen(Screen parent) {
		super(Component.literal("Move HUD elements"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.addRenderableWidget(Button.builder(Component.literal("Reset positions"), button -> {
			for (HudModule module : HudModule.values()) {
				HudConfig.ModuleData data = HudConfig.get().module(module);
				data.x = module.defaultX;
				data.y = module.defaultY;
			}
		}).bounds(this.width / 2 - 105, this.height - 28, 100, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
				.bounds(this.width / 2 + 5, this.height - 28, 100, 20).build());
	}

	private int[] size(HudModule module) {
		return switch (module) {
			case INFO -> new int[]{110, 40};
			case NETWORK -> new int[]{60, 20};
			case EFFECTS -> new int[]{95, 30};
			case DURABILITY -> new int[]{60, 90};
			case KEYSTROKES -> new int[]{52, 42};
			case TARGET -> new int[]{80, 25};
			case CPS -> new int[]{60, 10};
			case SPEED -> new int[]{80, 20};
			case LIGHT -> new int[]{100, 20};
			case STATS -> new int[]{80, 30};
			case SESSION -> new int[]{80, 10};
			case DEATH -> new int[]{95, 20};
			case NETHER -> new int[]{80, 10};
		};
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);

		for (HudModule module : HudModule.values()) {
			if (!HudConfig.get().module(module).enabled) continue;
			int[] size = size(module);
			int x = ForgeHudRenderer.anchorX(module, this.width, size[0]);
			int y = ForgeHudRenderer.anchorY(module, this.height, size[1]);

			boolean hovered = mouseX >= x && mouseX <= x + size[0] && mouseY >= y && mouseY <= y + size[1];
			graphics.fill(x, y, x + size[0], y + size[1], hovered ? 0x6055FF55 : 0x40FFFFFF);
			graphics.renderOutline(x, y, size[0], size[1], hovered ? 0xFF55FF55 : 0xFFFFFFFF);
			graphics.drawString(this.font, module.name(), x + 2, y + 2, 0xFFFFFFFF, true);
		}

		graphics.drawCenteredString(this.font, "Drag any box to move it", this.width / 2, 8, 0xFFFFFFFF);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 0) {
			for (HudModule module : HudModule.values()) {
				if (!HudConfig.get().module(module).enabled) continue;
				int[] size = size(module);
				int x = ForgeHudRenderer.anchorX(module, this.width, size[0]);
				int y = ForgeHudRenderer.anchorY(module, this.height, size[1]);
				if (mouseX >= x && mouseX <= x + size[0] && mouseY >= y && mouseY <= y + size[1]) {
					this.dragging = module;
					this.grabOffsetX = (int) mouseX - x;
					this.grabOffsetY = (int) mouseY - y;
					return true;
				}
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (this.dragging != null) {
			int[] size = size(this.dragging);
			int freeX = Math.max(1, this.width - size[0] - 4);
			int freeY = Math.max(1, this.height - size[1] - 4);

			float fx = (float) ((mouseX - this.grabOffsetX - 2) / freeX);
			float fy = (float) ((mouseY - this.grabOffsetY - 2) / freeY);

			HudConfig.ModuleData data = HudConfig.get().module(this.dragging);
			data.x = Mth.clamp(fx, 0.0F, 1.0F);
			data.y = Mth.clamp(fy, 0.0F, 1.0F);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		this.dragging = null;
		return super.mouseReleased(mouseX, mouseY, button);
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
