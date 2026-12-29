package meteordevelopment.meteorclient.utils.render;

import net.minecraft.client.render.VertexConsumer;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

/** Limits vertex alpha without changing the model's color, lighting or UV data. */
public final class OpacityVertexConsumer extends VertexConsumerWrapper {
    private final int alpha;

    public OpacityVertexConsumer(VertexConsumer parent, int alpha) {
        super(parent);
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int originalAlpha) {
        parent.color(red, green, blue, Math.min(originalAlpha, alpha));
        return this;
    }
}
