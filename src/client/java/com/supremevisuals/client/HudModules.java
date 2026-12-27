package com.supremevisuals.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodData;

import java.util.List;

/**
 * Рисует все модули SupremeVisuals поверх ванильного HUD.
 * Все модули — только информация (координаты, FPS, статус эффектов,
 * таймер восстановления удара, нажатые клавиши, голод, освещённость,
 * компас, таймер сессии, крит-вспышка). Ни один из них не управляет
 * персонажем и не читает данные сквозь блоки/стены.
 */
public final class HudModules {

	private HudModules() {
	}

	private static final int TEXT_SHADOW_COLOR = 0xFFFFFFFF;
	private static final int MUTED_COLOR = 0xFF9FA3C0;

	public static void renderAll(GuiGraphics graphics, DeltaTracker tracker) {
		if (!HudState.visible) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null) {
			return;
		}

		int accent = HudState.accentColor();

		renderTopLeft(graphics, client, player, accent);
		renderTopRight(graphics, player, accent);
		renderBottomLeft(graphics, player, accent);
		renderKeystrokes(graphics, client);
		renderCompass(graphics, client, player, accent);
		renderCritFlash(graphics, client, accent);
	}

	/** Координаты (с подсветкой глубины), направление взгляда, FPS, голод, освещённость, таймер сессии. */
	private static void renderTopLeft(GuiGraphics graphics, Minecraft client, LocalPlayer player, int accent) {
		int x = 6;
		int y = 6;
		int line = 10;

		double posY = player.getY();
		int depthColor = posY < -32 ? 0xFFFF6B6B : (posY < 10 ? 0xFFFFD369 : TEXT_SHADOW_COLOR);
		String coords = String.format("XYZ: %.0f / %.0f / %.0f", player.getX(), posY, player.getZ());
		String facing = "Напр.: " + facing(player.getYRot());
		String fps = "FPS: " + client.getFps();

		FoodData food = player.getFoodData();
		String hunger = "Голод: " + food.getFoodLevel() + "/20";

		int light = client.level != null
				? client.level.getMaxLocalRawBrightness(player.blockPosition())
				: 15;
		int lightColor = light <= 7 ? 0xFFFF6B6B : MUTED_COLOR;
		String lightLine = "Свет: " + light + "/15";

		long totalSeconds = HudState.sessionTicks / 20;
		String timer = String.format("Сессия: %02d:%02d:%02d", totalSeconds / 3600, (totalSeconds / 60) % 60, totalSeconds % 60);

		graphics.drawString(client.font, coords, x, y, depthColor, true);
		graphics.drawString(client.font, facing, x, y + line, MUTED_COLOR, true);
		graphics.drawString(client.font, fps, x, y + line * 2, accent, true);
		graphics.drawString(client.font, hunger, x, y + line * 3, MUTED_COLOR, true);
		graphics.drawString(client.font, lightLine, x, y + line * 4, lightColor, true);
		graphics.drawString(client.font, timer, x, y + line * 5, MUTED_COLOR, true);
	}

	/** Компас: полоса сторон света под прицелом. */
	private static void renderCompass(GuiGraphics graphics, Minecraft client, LocalPlayer player, int accent) {
		int screenWidth = client.getWindow().getGuiScaledWidth();
		int barWidth = 180;
		int x = screenWidth / 2 - barWidth / 2;
		int y = 4;

		graphics.fill(x, y, x + barWidth, y + 11, 0x55000000);

		float yaw = player.getYRot() % 360f;
		if (yaw < 0) {
			yaw += 360f;
		}

		String[] marks = {"С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ"};
		for (int i = 0; i < marks.length; i++) {
			float markYaw = i * 45f;
			float diff = Mth_wrapDegrees(markYaw - yaw);
			int px = x + barWidth / 2 + Math.round(diff * (barWidth / 2f) / 90f);
			if (px < x || px > x + barWidth - 6) {
				continue;
			}
			boolean centered = Math.abs(diff) < 6f;
			graphics.drawString(client.font, marks[i], px, y + 1, centered ? accent : MUTED_COLOR, false);
		}

		graphics.fill(x + barWidth / 2 - 1, y, x + barWidth / 2 + 1, y + 11, accent);
	}

	/** Короткая вспышка "КРИТ!", включаемая CritFeedback при похожем на крит ударе. */
	private static void renderCritFlash(GuiGraphics graphics, Minecraft client, int accent) {
		if (System.currentTimeMillis() >= HudState.critFlashUntil) {
			return;
		}
		int screenWidth = client.getWindow().getGuiScaledWidth();
		String text = "КРИТ!";
		int width = client.font.width(text);
		int x = screenWidth / 2 - width / 2;
		int y = 28;
		graphics.drawString(client.font, text, x, y, accent, true);
	}

	/** Нормализация угла в диапазон -180..180, без зависимости от точного имени метода Mth. */
	private static float Mth_wrapDegrees(float degrees) {
		float wrapped = degrees % 360f;
		if (wrapped >= 180f) {
			wrapped -= 360f;
		} else if (wrapped < -180f) {
			wrapped += 360f;
		}
		return wrapped;
	}

	/** Броня и активные эффекты зелий. */
	private static void renderTopRight(GuiGraphics graphics, LocalPlayer player, int accent) {
		int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
		int panelWidth = 150;
		int x = screenWidth - panelWidth - 6;
		int y = 6;
		int line = 10;

		graphics.fill(x - 4, y - 3, x + panelWidth, y + line * 4, 0x66000000);
		graphics.drawString(Minecraft.getInstance().font, "Броня: " + player.getArmorValue(), x, y, TEXT_SHADOW_COLOR, true);

		List<MobEffectInstance> effects = player.getActiveEffects().stream().toList();
		if (effects.isEmpty()) {
			graphics.drawString(Minecraft.getInstance().font, "Эффектов нет", x, y + line, MUTED_COLOR, true);
			return;
		}

		int shown = 0;
		for (MobEffectInstance effect : effects) {
			if (shown >= 3) {
				break;
			}
			String name = effect.getEffect().value().getDisplayName().getString();
			int seconds = effect.getDuration() / 20;
			String row = name + " " + seconds + "s";
			graphics.drawString(Minecraft.getInstance().font, row, x, y + line * (shown + 1), accent, true);
			shown++;
		}
	}

	/** Таймер восстановления силы удара ("комбо-таймер"). */
	private static void renderBottomLeft(GuiGraphics graphics, LocalPlayer player, int accent) {
		int barWidth = 80;
		int barHeight = 4;
		int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
		int x = 6;
		int y = screenHeight - 24;

		float strength = player.getAttackStrengthScale(0.5F);
		int filled = Math.round(barWidth * Math.min(1f, Math.max(0f, strength)));

		graphics.drawString(Minecraft.getInstance().font, "Готовность удара", x, y - 10, MUTED_COLOR, true);
		graphics.fill(x, y, x + barWidth, y + barHeight, 0x55FFFFFF);
		graphics.fill(x, y, x + filled, y + barHeight, accent);
	}

	/** Индикатор зажатых клавиш WASD + ЛКМ/ПКМ. */
	private static void renderKeystrokes(GuiGraphics graphics, Minecraft client) {
		int screenWidth = client.getWindow().getGuiScaledWidth();
		int screenHeight = client.getWindow().getGuiScaledHeight();
		int size = 16;
		int gap = 2;
		int baseX = screenWidth - (size * 3 + gap * 2) - 10;
		int baseY = screenHeight - (size * 2 + gap) - 10;

		boolean up = client.options.keyUp.isDown();
		boolean down = client.options.keyDown.isDown();
		boolean left = client.options.keyLeft.isDown();
		boolean right = client.options.keyRight.isDown();
		boolean attack = client.options.keyAttack.isDown();
		boolean use = client.options.keyUse.isDown();

		drawKey(graphics, baseX + size + gap, baseY, size, "W", up, client);
		drawKey(graphics, baseX, baseY + size + gap, size, "A", left, client);
		drawKey(graphics, baseX + size + gap, baseY + size + gap, size, "S", down, client);
		drawKey(graphics, baseX + (size + gap) * 2, baseY + size + gap, size, "D", right, client);

		int mx = baseX;
		int my = baseY - size - gap - 2;
		drawKey(graphics, mx, my, size, "L", attack, client);
		drawKey(graphics, mx + size + gap, my, size, "R", use, client);
	}

	private static void drawKey(GuiGraphics graphics, int x, int y, int size, String label, boolean active, Minecraft client) {
		int bg = active ? HudState.accentColor() : 0x663A3750;
		graphics.fill(x, y, x + size, y + size, bg);
		int textColor = active ? 0xFF0A0912 : 0xFFD8D3EE;
		graphics.drawString(client.font, label, x + size / 2 - 3, y + size / 2 - 4, textColor, false);
	}

	private static String facing(float yaw) {
		float normalized = yaw % 360f;
		if (normalized < 0) {
			normalized += 360f;
		}
		String[] directions = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
		int index = Math.round(normalized / 45f) % 8;
		return directions[index];
	}
}
