package com.supremevisuals.client;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Цвет и звук крита: подсвечивает удар и проигрывает звук, когда удар
 * по персонажу выполняется в условиях ванильного крита (падение, не на
 * земле, не на лестнице/в воде). Это приблизительная клиентская проверка
 * того же условия, что использует само выживание — не правка урона и не
 * гарантия: сервер по-прежнему считает реальный крит сам.
 */
public final class CritFeedback {

	private CritFeedback() {
	}

	public static void register() {
		AttackEntityCallback.EVENT.register(CritFeedback::onAttack);
	}

	private static InteractionResult onAttack(Player player, Level level, InteractionHand hand, Entity target, EntityHitResult hitResult) {
		if (player instanceof LocalPlayer localPlayer && looksLikeCrit(localPlayer)) {
			if (HudState.critFlashEnabled) {
				HudState.critFlashUntil = System.currentTimeMillis() + 450L;
			}
			if (HudState.critSoundEnabled) {
				localPlayer.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 0.9F, 1.0F);
			}
		}
		return InteractionResult.PASS;
	}

	/** Приблизительное условие ванильного крита: падаем, не стоим на земле/лестнице/в воде/не спринтуем. */
	private static boolean looksLikeCrit(LocalPlayer player) {
		return player.fallDistance > 0.0F
				&& !player.onGround()
				&& !player.onClimbable()
				&& !player.isInWater()
				&& !player.isSprinting();
	}
}
