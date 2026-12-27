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
 * Регистрирует HUD-модули (HudModules) и две клавиши:
 *  - RIGHT_SHIFT: показать/скрыть весь HUD клиента;
 *  - RIGHT_CONTROL: переключить акцентную цветовую тему.
 * Никакой из обработчиков не взаимодействует с игровым миром —
 * только читает состояние клавиш и переключает локальные флаги отображения.
 */
public class SupremeVisualsClient implements ClientModInitializer {

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			SupremeVisuals.id("main")
	);

	private KeyMapping toggleHudKey;
	private KeyMapping cycleAccentKey;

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

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				SupremeVisuals.id("main_hud"),
				HudModules::renderAll
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleHudKey.consumeClick()) {
				HudState.toggleVisible();
			}
			while (cycleAccentKey.consumeClick()) {
				HudState.cycleAccent();
			}
		});

		SupremeVisuals.LOGGER.info("SupremeVisuals: клиентский HUD инициализирован");
	}
}
