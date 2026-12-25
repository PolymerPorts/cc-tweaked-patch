package eu.pb4.cctpatch.mixin.mod.block;

import dan200.computercraft.shared.peripheral.modem.wired.CableBlock;
import eu.pb4.cctpatch.impl.poly.AutoModeledPolymerBlock;
import eu.pb4.cctpatch.impl.util.OptionalClientNetworking;
import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CableBlock.class)
public class CableBlockMixin implements AutoModeledPolymerBlock, PolymerTexturedBlock {

    @Unique
    private static final VoxelShape[] MODEM_SHAPES = new VoxelShape[]{
            Shapes.box(0, 0.0, 0, 1, 0.3, 1), // Down
            Shapes.box(0, 0.7, 0, 1, 1.0, 1), // Up
            Shapes.box(0, 0, 0.0, 1, 1, 0.3), // North
            Shapes.box(0, 0, 0.7, 1, 1, 1.0), // South
            Shapes.box(0.0, 0, 0, 0.3, 1, 1), // West
            Shapes.box(0.7, 0, 0, 1.0, 1, 1), // East
    };

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        if (OptionalClientNetworking.canSyncRawToClient(context)) return state;

        var modem = state.getValue(CableBlock.MODEM);

        if (!state.getValue(CableBlock.CABLE) && modem.getFacing() != null) {
            return (state.getValue(BlockStateProperties.WATERLOGGED) ? TRAPDOOR_WATERLOGGED : TRAPDOOR_REGULAR).get(modem.getFacing().getOpposite());
        }

        return Blocks.BARRIER.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED));
    }

    @Redirect(method = "getCablePart", at = @At(value = "INVOKE", target = "Ldan200/computercraft/shared/peripheral/modem/wired/CableShapes;getModemShape(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private static VoxelShape remapModemShape(BlockState state) {
        var modem = state.getValue(CableBlock.MODEM).getFacing();
        
        return modem != null ? (modem.ordinal() <  MODEM_SHAPES.length ?  MODEM_SHAPES[modem.ordinal()] : Shapes.block()) : Shapes.empty();
    }
}
