package fi.larp.cosmetics.render;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

import java.util.Map;

/**
 * Static, never-mutated ModelParts (the render queue draws them later, so all animation
 * is done with the MatrixStack). Coordinates are in pixels, model space: +Y down, front = -Z.
 */
public final class CosmeticModels {
	public static final ModelPart CAPE = single(ModelPartBuilder.create()
			.uv(0, 0).cuboid(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F));

	public static final ModelPart WING_LEFT = single(ModelPartBuilder.create()
			.uv(0, 0).cuboid(0.0F, 0.0F, 0.0F, 18.0F, 20.0F, 1.0F));

	public static final ModelPart WING_RIGHT = single(ModelPartBuilder.create()
			.uv(0, 0).mirrored().cuboid(-18.0F, 0.0F, 0.0F, 18.0F, 20.0F, 1.0F));

	/** Hats sit on the head pivot; the head box spans y -8..0. */
	public static final Map<String, ModelPart> HATS = Map.of(
			"crown", single(ModelPartBuilder.create().uv(0, 0)
					.cuboid(-4.5F, -9.5F, -4.5F, 9.0F, 1.5F, 1.0F)
					.cuboid(-4.5F, -9.5F, 3.5F, 9.0F, 1.5F, 1.0F)
					.cuboid(-4.5F, -9.5F, -3.5F, 1.0F, 1.5F, 7.0F)
					.cuboid(3.5F, -9.5F, -3.5F, 1.0F, 1.5F, 7.0F)
					.cuboid(-4.5F, -12.5F, -4.5F, 1.5F, 3.0F, 1.5F)
					.cuboid(3.0F, -12.5F, -4.5F, 1.5F, 3.0F, 1.5F)
					.cuboid(-4.5F, -12.5F, 3.0F, 1.5F, 3.0F, 1.5F)
					.cuboid(3.0F, -12.5F, 3.0F, 1.5F, 3.0F, 1.5F)
					.cuboid(-0.75F, -13.5F, -4.5F, 1.5F, 4.0F, 1.5F)),
			"tophat", single(ModelPartBuilder.create().uv(0, 0)
					.cuboid(-6.0F, -9.0F, -6.0F, 12.0F, 1.0F, 12.0F)
					.cuboid(-4.0F, -17.0F, -4.0F, 8.0F, 8.0F, 8.0F)),
			"wizard", single(ModelPartBuilder.create().uv(0, 0)
					.cuboid(-5.5F, -9.0F, -5.5F, 11.0F, 1.0F, 11.0F)
					.cuboid(-3.5F, -12.0F, -3.5F, 7.0F, 3.0F, 7.0F)
					.cuboid(-2.5F, -15.0F, -2.5F, 5.0F, 3.0F, 5.0F)
					.cuboid(-1.5F, -18.0F, -1.5F, 3.0F, 3.0F, 3.0F)
					.cuboid(-0.75F, -20.0F, -0.75F, 1.5F, 2.0F, 1.5F)),
			"halo", single(ModelPartBuilder.create().uv(0, 0)
					.cuboid(-3.5F, -12.5F, -4.5F, 7.0F, 0.8F, 1.0F)
					.cuboid(-3.5F, -12.5F, 3.5F, 7.0F, 0.8F, 1.0F)
					.cuboid(-4.5F, -12.5F, -3.5F, 1.0F, 0.8F, 7.0F)
					.cuboid(3.5F, -12.5F, -3.5F, 1.0F, 0.8F, 7.0F)),
			"horns", single(ModelPartBuilder.create().uv(0, 0)
					.cuboid(-5.0F, -9.0F, -1.0F, 1.5F, 2.0F, 2.0F)
					.cuboid(-6.0F, -11.0F, -1.0F, 1.5F, 2.0F, 2.0F)
					.cuboid(-6.5F, -13.0F, -1.0F, 1.2F, 2.0F, 1.5F)
					.cuboid(3.5F, -9.0F, -1.0F, 1.5F, 2.0F, 2.0F)
					.cuboid(4.5F, -11.0F, -1.0F, 1.5F, 2.0F, 2.0F)
					.cuboid(5.3F, -13.0F, -1.0F, 1.2F, 2.0F, 1.5F))
	);

	/**
	 * Knives are built in right-arm space: origin = the fist, blade points forward (-Z).
	 * Texture 64x32: top (v 0..19) = blade finish, bottom (v 20..31) = handle.
	 */
	public static final Map<String, ModelPart> KNIVES = Map.of(
			"bayonet", knife(root -> {
				handle(root, ModelPartBuilder.create().uv(0, 20)
						.cuboid(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 5.0F)
						.cuboid(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 1.0F));
				blade(root, "b1", ModelPartBuilder.create().uv(0, 0)
						.cuboid(-0.5F, -1.0F, -13.0F, 1.0F, 2.0F, 10.0F)
						.cuboid(-0.5F, -0.5F, -15.0F, 1.0F, 1.0F, 2.0F), ModelTransform.NONE);
			}),
			"katana", knife(root -> {
				handle(root, ModelPartBuilder.create().uv(0, 20)
						.cuboid(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 6.0F)
						.cuboid(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 1.0F));        // tsuba (guard)
				blade(root, "b1", ModelPartBuilder.create().uv(0, 0)
						.cuboid(-0.4F, -1.0F, -19.0F, 0.8F, 2.0F, 16.0F)
						.cuboid(-0.4F, -0.5F, -21.0F, 0.8F, 1.0F, 2.0F), ModelTransform.NONE);
			}),
			"plasma", knife(root -> {
				handle(root, ModelPartBuilder.create().uv(0, 20)
						.cuboid(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 5.0F)
						.cuboid(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 1.0F));        // emitter
				blade(root, "b1", ModelPartBuilder.create().uv(0, 0)
						.cuboid(-1.0F, -1.0F, -20.0F, 2.0F, 2.0F, 17.0F), ModelTransform.NONE);
			}),
			"butterfly", knife(root -> {
				handle(root, ModelPartBuilder.create().uv(0, 20)
						.cuboid(-2.0F, -1.0F, -2.0F, 1.2F, 2.0F, 6.0F)
						.cuboid(0.8F, -1.0F, -2.0F, 1.2F, 2.0F, 6.0F));
				blade(root, "b1", ModelPartBuilder.create().uv(0, 0)
						.cuboid(-0.5F, -1.2F, -14.0F, 1.0F, 2.4F, 12.0F)
						.cuboid(-0.5F, -0.6F, -16.0F, 1.0F, 1.2F, 2.0F), ModelTransform.NONE);
			}),
			"karambit", knife(root -> {
				handle(root, ModelPartBuilder.create().uv(0, 20)
						.cuboid(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 5.0F)
						.cuboid(-0.5F, 1.5F, 2.0F, 1.0F, 3.0F, 1.0F)   // finger ring
						.cuboid(-0.5F, 4.0F, 0.5F, 1.0F, 1.0F, 2.5F));
				ModelPartData a = blade(root, "b1", ModelPartBuilder.create().uv(0, 0)
						.cuboid(-0.5F, -1.0F, -5.0F, 1.0F, 2.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
				ModelPartData b = blade(a, "b2", ModelPartBuilder.create().uv(0, 0)
						.cuboid(-0.5F, -1.0F, -5.0F, 1.0F, 1.8F, 5.0F), ModelTransform.of(0.0F, 0.0F, -5.0F, 0.5F, 0.0F, 0.0F));
				blade(b, "b3", ModelPartBuilder.create().uv(0, 0)
						.cuboid(-0.5F, -0.8F, -4.0F, 1.0F, 1.2F, 4.0F), ModelTransform.of(0.0F, 0.0F, -5.0F, 0.5F, 0.0F, 0.0F));
			})
	);

	private CosmeticModels() {
	}

	private static ModelPart single(ModelPartBuilder builder) {
		ModelData data = new ModelData();
		data.getRoot().addChild("part", builder, ModelTransform.NONE);
		return TexturedModelData.of(data, 64, 32).createModel().getChild("part");
	}

	private static ModelPart knife(java.util.function.Consumer<ModelPartData> fill) {
		ModelData data = new ModelData();
		ModelPartData knife = data.getRoot().addChild("knife", ModelPartBuilder.create(), ModelTransform.NONE);
		fill.accept(knife);
		return TexturedModelData.of(data, 64, 32).createModel().getChild("knife");
	}

	private static void handle(ModelPartData parent, ModelPartBuilder builder) {
		parent.addChild("handle", builder, ModelTransform.NONE);
	}

	private static ModelPartData blade(ModelPartData parent, String name, ModelPartBuilder builder, ModelTransform transform) {
		return parent.addChild(name, builder, transform);
	}
}
