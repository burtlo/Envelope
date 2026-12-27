package io.github.mortuusars.envelope.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Makes a baby model from the adult one: smaller body, and a head that is scaled separately.
 * Vanilla had the same transform until it got dedicated baby models.
 */
public record BabyModelTransform(boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset,
                                 float babyHeadScale, float babyBodyScale, float bodyYOffset,
                                 Set<String> headParts) implements MeshTransformer {
    @Override
    public @NotNull MeshDefinition apply(MeshDefinition mesh) {
        float headFactor = scaleHead ? 1.5F / babyHeadScale : 1.0F;
        float bodyFactor = 1.0F / babyBodyScale;
        UnaryOperator<PartPose> headTransform = pose -> pose.translated(0.0F, babyYHeadOffset, babyZHeadOffset).scaled(headFactor);
        UnaryOperator<PartPose> bodyTransform = pose -> pose.translated(0.0F, bodyYOffset, 0.0F).scaled(bodyFactor);

        MeshDefinition result = new MeshDefinition();
        for (Map.Entry<String, PartDefinition> entry : mesh.getRoot().getChildren()) {
            UnaryOperator<PartPose> transform = headParts.contains(entry.getKey()) ? headTransform : bodyTransform;
            result.getRoot().addOrReplaceChild(entry.getKey(), entry.getValue().transformed(transform));
        }
        return result;
    }
}
