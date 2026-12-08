package fi.larp.cosmetics.render;

import fi.larp.cosmetics.CosmeticConfig;
import fi.larp.cosmetics.CosmeticHolder;
import fi.larp.cosmetics.CosmeticManager;
import fi.larp.cosmetics.Loadout;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

import java.util.UUID;

public class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
	public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
					   PlayerEntityRenderState state, float limbAngle, float limbDistance) {
		UUID uuid = ((CosmeticHolder) state).larp$getUuid();
		if (uuid == null) {
			return;
		}
		Loadout loadout = CosmeticManager.get(uuid);
		CosmeticConfig cfg = CosmeticConfig.INSTANCE;
		PlayerEntityModel model = this.getContextModel();

		if (loadout.hat() != null && cfg.showHat) {
			matrices.push();
			model.head.applyTransform(matrices);
			submit(queue, CosmeticModels.HATS.get(loadout.hat()), matrices, CosmeticLayers.get("hat", loadout.hat()), light);
			matrices.pop();
		}

		if (loadout.cape() != null && cfg.showCape) {
			matrices.push();
			model.body.applyTransform(matrices);
			matrices.translate(0.0F, 0.0F, 0.125F);
			// Simplified swing: the vanilla cape physics fields have no names in Yarn 1.21.11.
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6.0F + 30.0F * Math.min(1.0F, limbDistance)));
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
			submit(queue, CosmeticModels.CAPE, matrices, CosmeticLayers.get("cape", loadout.cape()), light);
			matrices.pop();
		}

		if (loadout.wings() != null && cfg.showWings) {
			RenderLayer layer = CosmeticLayers.get("wings", loadout.wings());
			float flap = (float) Math.sin(state.age * 0.25F) * 12.0F;
			renderWing(matrices, queue, light, model, CosmeticModels.WING_LEFT, layer, 1.0F, 25.0F + flap);
			renderWing(matrices, queue, light, model, CosmeticModels.WING_RIGHT, layer, -1.0F, -(25.0F + flap));
		}

		if (loadout.knife() != null && cfg.showKnife) {
			renderKnife(matrices, queue, light, model, state, uuid, loadout);
		}
	}

	private void renderWing(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityModel model,
							ModelPart wing, RenderLayer layer, float side, float yawDegrees) {
		matrices.push();
		model.body.applyTransform(matrices);
		matrices.translate(side * 0.0625F, 0.0625F, 0.125F);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yawDegrees));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10.0F));
		submit(queue, wing, matrices, layer, light);
		matrices.pop();
	}

	/** Knife in the right fist. Inspect animation (G) plays for your own player only. */
	private void renderKnife(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityModel model,
							 PlayerEntityRenderState state, UUID uuid, Loadout loadout) {
		matrices.push();
		model.rightArm.applyTransform(matrices);
		matrices.translate(-0.0625F, 0.625F, 0.0F); // from shoulder pivot down to the fist

		if (CosmeticManager.isSelfPlayer(uuid)) {
			float t = Inspect.progress(state.age);
			if (t >= 0.0F) {
				float eased = t * t * (3.0F - 2.0F * t);           // smoothstep
				float arc = (float) Math.sin(t * Math.PI);          // 0 -> 1 -> 0
				matrices.translate(0.0F, -0.12F * arc, -0.1F * arc); // lift the knife a little
				matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(40.0F * (float) Math.sin(t * Math.PI * 2.0)));
				matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(30.0F * arc));
				matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(720.0F * eased)); // two full flips
			}
		}

		String finish = loadout.knifeFinish() == null ? "steel" : loadout.knifeFinish();
		submit(queue, CosmeticModels.KNIVES.get(loadout.knife()), matrices, CosmeticLayers.get("knife", finish), light);
		matrices.pop();
	}

	private static void submit(OrderedRenderCommandQueue queue, ModelPart part, MatrixStack matrices,
							   RenderLayer layer, int light) {
		// Last argument = Sprite, null because we use a plain texture file, not an atlas sprite.
		queue.submitModelPart(part, matrices, layer, light, OverlayTexture.DEFAULT_UV, null);
	}
}
