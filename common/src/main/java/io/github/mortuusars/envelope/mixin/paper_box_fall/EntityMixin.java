package io.github.mortuusars.envelope.mixin.paper_box_fall;

import net.minecraft.world.phys.Vec3;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.mortuusars.envelope.world.block.PaperBoxBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Entity.class)
public class EntityMixin {
    @Shadow
    public double fallDistance; // 1.21.11: Entity#fallDistance is a double (was float); a wrong type fails the mixin at startup

    @WrapMethod(method = "checkFallDamage")
    private void onCheckFallDamage(boolean onGround, BlockState state, BlockPos pos, Operation<Void> original) {
        @Nullable Float distance = null;
        Entity entity = (Entity)(Object)this;

        if (state.getBlock() instanceof PaperBoxBlock block && fallDistance > block.getFallDistanceToBreak(state, pos, entity)) {
            distance = block.reduceFallDistance(state, pos, entity, (float) fallDistance);
        }

        original.call(onGround, state, pos);

        if (distance != null) {
            fallDistance = distance;
        }
    }

    /**
     * Entity that has just broken a paper box keeps falling, instead of stopping dead where the box was.
     */
    @WrapMethod(method = "restituteMovementAfterCollisions")
    private void onRestituteMovement(BlockState effectState, boolean xCollision, boolean zCollision, Vec3 movement, Operation<Void> original) {
        Entity entity = (Entity) (Object) this;
        double fallSpeed = entity.getDeltaMovement().y;
        original.call(effectState, xCollision, zCollision, movement);

        if (!entity.verticalCollisionBelow || !(effectState.getBlock() instanceof PaperBoxBlock block)) {
            return;
        }

        // Fall distance is updated (and the box is broken) only after the movement is resolved, so this tick's part is added here.
        float distanceToBreak = block.getFallDistanceToBreak(effectState, entity.getOnPosLegacy(), entity);
        if (distanceToBreak > 0 && fallDistance - movement.y > distanceToBreak) {
            Vec3 current = entity.getDeltaMovement();
            entity.setDeltaMovement(current.x, fallSpeed * 0.75, current.z);
        }
    }
}
