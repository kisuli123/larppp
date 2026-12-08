package fi.larp.cosmetics.effects;

import fi.larp.cosmetics.CosmeticConfig;
import fi.larp.cosmetics.CosmeticManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.HashMap;
import java.util.Map;

/**
 * Rings and particles on the target when a player is hit. Viewer-side detection: a player's
 * hurt timer jumps from 0 up, and the nearest swinging player with a HitFX cosmetic gets the credit.
 */
public final class HitFx {
	private static final Map<Integer, Integer> LAST_HURT = new HashMap<>();

	private HitFx() {
	}

	public static void tick(MinecraftClient client) {
		ClientWorld world = client.world;
		if (world == null || client.player == null || !CosmeticConfig.INSTANCE.showHitFx) {
			return;
		}
		if (LAST_HURT.size() > 256) {
			LAST_HURT.clear();
		}
		for (PlayerEntity victim : world.getPlayers()) {
			int hurt = victim.hurtTime;
			int prev = LAST_HURT.getOrDefault(victim.getId(), 0);
			LAST_HURT.put(victim.getId(), hurt);
			if (prev != 0 || hurt <= 0) {
				continue; // not a fresh hit
			}
			PlayerEntity attacker = null;
			double best = 36.0; // within 6 blocks
			for (PlayerEntity other : world.getPlayers()) {
				if (other == victim || other.getHandSwingProgress(1.0F) <= 0.0F) {
					continue;
				}
				double d = other.squaredDistanceTo(victim);
				if (d < best && CosmeticManager.get(other.getUuid()).hitfx() != null) {
					best = d;
					attacker = other;
				}
			}
			if (attacker != null) {
				play(CosmeticManager.get(attacker.getUuid()).hitfx(), world, victim);
			}
		}
	}

	private static void play(String style, ClientWorld world, PlayerEntity target) {
		ParticleEffect main = switch (style) {
			case "star" -> ParticleTypes.END_ROD;
			case "flame" -> ParticleTypes.FLAME;
			case "frost" -> ParticleTypes.SNOWFLAKE;
			case "electric" -> ParticleTypes.ELECTRIC_SPARK;
			case "soul" -> ParticleTypes.SOUL_FIRE_FLAME;
			default -> null;
		};
		if (main == null) {
			return;
		}
		double x = target.getX(), z = target.getZ();
		// two expanding rings at chest and head height
		for (int ring = 0; ring < 2; ring++) {
			double y = target.getY() + 0.9 + ring * 0.6;
			double speed = 0.10 + ring * 0.04;
			for (int i = 0; i < 24; i++) {
				double a = i / 24.0 * Math.PI * 2.0;
				world.addParticleClient(main, x + Math.cos(a) * 0.4, y, z + Math.sin(a) * 0.4,
						Math.cos(a) * speed, 0.0, Math.sin(a) * speed);
			}
		}
		for (int i = 0; i < 8; i++) { // little crit burst
			world.addParticleClient(ParticleTypes.CRIT, x, target.getY() + 1.2, z,
					(Math.random() - 0.5) * 0.5, Math.random() * 0.4, (Math.random() - 0.5) * 0.5);
		}
	}
}
