package net.sbeev.midgard.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.sbeev.midgard.block.ModBlocks;
import net.sbeev.midgard.entity.ModBoatTypes;
import org.apache.commons.lang3.ArrayUtils;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Boat.Type.class)
public class BoatTypeMixin {

    @Shadow
    @Final
    @Mutable
    private static Boat.Type[] $VALUES;

    @Invoker(value = "<init>")
    private static Boat.Type create(String name, int ordinal, Block block, String typeName) {
        throw new UnsupportedOperationException("Unreachable");
    }

    @Inject(method = "<clinit>", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/vehicle/Boat$Type;$VALUES:[Lnet/minecraft/world/entity/vehicle/Boat$Type;", opcode = Opcodes.PUTSTATIC, shift = At.Shift.AFTER))
    private static void midgard$clinit(CallbackInfo ci) {
        // Use oak planks and replace in other mixin
        var pine = create("MIDGARD_PINE", $VALUES.length, Blocks.OAK_PLANKS, "midgard_pine");
        var aspen = create("MIDGARD_ASPEN", $VALUES.length + 1, Blocks.OAK_PLANKS, "midgard_aspen");
        var maple = create("MIDGARD_MAPLE", $VALUES.length + 2, Blocks.OAK_PLANKS, "midgard_maple");

        //noinspection ShadowFinalModification
        $VALUES = ArrayUtils.addAll($VALUES, pine, aspen, maple);
    }

    @WrapMethod(method = "getPlanks")
    private Block midgard$getPlanks(Operation<Block> original) {
        Boat.Type type = (Boat.Type) (Object) this;
        if (type == ModBoatTypes.PINE) {
            return ModBlocks.PINE_PLANKS.get();
        } else if (type == ModBoatTypes.ASPEN) {
            return ModBlocks.ASPEN_PLANKS.get();
        } else if (type == ModBoatTypes.MAPLE) {
            return ModBlocks.MAPLE_PLANKS.get();
        } else {
            return original.call();
        }
    }

}
