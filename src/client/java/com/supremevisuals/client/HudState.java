package com.supremevisuals.client;

/**
 * Общее состояние HUD: видимость и выбранная акцентная тема.
 * Простое состояние в памяти — сбрасывается при перезапуске игры.
 * При желании можно сохранять его в json-файл конфигурации (FabricLoader.getInstance().getConfigDir()).
 */
public final class HudState {

	private HudState() {
	}

	public static boolean visible = true;

	// 0 = Violet, 1 = Gold, 2 = Cyan
	public static int accentIndex = 0;

	private static final int[] ACCENTS = {
			0xFFB388FF, // violet
			0xFFFFD369, // gold
			0xFF52E5FF  // cyan
	};

	public static int accentColor() {
		return ACCENTS[accentIndex % ACCENTS.length];
	}

	public static void cycleAccent() {
		accentIndex = (accentIndex + 1) % ACCENTS.length;
	}

	public static void toggleVisible() {
		visible = !visible;
	}

	// --- Крит-фидбек ---
	public static boolean critFlashEnabled = true;
	public static boolean critSoundEnabled = true;
	/** Util.getMillis(), до которого ещё показывать вспышку "КРИТ!". */
	public static long critFlashUntil = 0L;

	public static void toggleCritFlash() {
		critFlashEnabled = !critFlashEnabled;
	}

	public static void toggleCritSound() {
		critSoundEnabled = !critSoundEnabled;
	}

	// --- Таймер сессии ---
	public static long sessionTicks = 0L;
}
