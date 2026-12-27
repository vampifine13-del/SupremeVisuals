package com.supremevisuals.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.supremevisuals.SupremeVisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/**
 * Клиентская точка входа SupremeVisuals.
 * Регистрирует HUD-модули (HudModules), крит-фидбек (CritFeedback) и клавиши:
 *  - RIGHT_SHIFT: показать/скрыть весь HUD клиента;
 *  - RIGHT_CONTROL: переключить акцентную цветовую тему;
 *  - без привязки по умолчанию: вкл/выкл вспышку и звук крита
 *    (назначь клавишу в Настройки → Управление → SupremeVisuals).
 * Никакой из обработчиков не взаимодействует с игровым миром —
 * только читает состояние клавиш и переключает локальные флаги отображения.
 */
public class SupremeVisualsClient implements ClientModInitializer {

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			SupremeVisuals.id("main")
	);

	private KeyMapping toggleHudKey;
	private KeyMapping cycleAccentKey;
	private KeyMapping toggleCritFlashKey;
	private KeyMapping toggleCritSoundKey;

	@Override
	public void onInitializeClient() {
		toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.supremevisuals.toggle_hud",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_RSHIFT,
				CATEGORY
		));

		cycleAccentKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.supremevisuals.cycle_accent",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_RCONTROL,
				CATEGORY
		));

		toggleCritFlashKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.supremevisuals.toggle_crit_flash",
				InputConstants.Type.KEYSYM,
				InputConstants.UNKNOWN.getValue(),
				CATEGORY
		));

		toggleCritSoundKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.supremevisuals.toggle_crit_sound",
				InputConstants.Type.KEYSYM,
				InputConstants.UNKNOWN.getValue(),
				CATEGORY
		));

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				SupremeVisuals.id("main_hud"),
				HudModules::renderAll
		);

		CritFeedback.register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleHudKey.consumeClick()) {
				HudState.toggleVisible();
			}
			while (cycleAccentKey.consumeClick()) {
				HudState.cycleAccent();
			}
			while (toggleCritFlashKey.consumeClick()) {
				HudState.toggleCritFlash();
			}
			while (toggleCritSoundKey.consumeClick()) {
				HudState.toggleCritSound();
			}
			if (client.player != null) {
				HudState.sessionTicks++;
			}
		});

		SupremeVisuals.LOGGER.info("SupremeVisuals: клиентский HUD инициализирован");
	}
}
