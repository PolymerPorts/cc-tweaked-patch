package eu.pb4.cctpatch.impl.poly;

import eu.pb4.cctpatch.impl.util.OptionalClientNetworking;
import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.factorytools.api.block.model.generic.BSMMParticleBlock;
import eu.pb4.factorytools.api.block.model.generic.BlockStateModel;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.blocks.api.PolymerBlockResourceUtils;
import eu.pb4.polymer.virtualentity.api.ElementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;

import java.util.Locale;
import java.util.Map;

public interface AutoModeledPolymerBlock extends FactoryBlock, BSMMParticleBlock {
    public static final Map<Direction, BlockState> TRAPDOOR_REGULAR = Util.makeEnumMap(Direction.class, x -> PolymerBlockResourceUtils.requestEmpty(BlockModelType.valueOf("TRAPDOOR_" + switch (x) {
        case UP -> "BOTTOM";
        case DOWN -> "TOP";
        default -> x.getSerializedName().toUpperCase(Locale.ROOT);
    })));

    public static final Map<Direction, BlockState> TRAPDOOR_WATERLOGGED = Util.makeEnumMap(Direction.class, x -> PolymerBlockResourceUtils.requestEmpty(BlockModelType.valueOf("TRAPDOOR_" + switch (x) {
        case UP -> "BOTTOM";
        case DOWN -> "TOP";
        default -> x.getSerializedName().toUpperCase(Locale.ROOT);
    } + "_WATERLOGGED")));

    @Override
    default BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        if (OptionalClientNetworking.canSyncRawToClient(context)) return state;
        return Blocks.BARRIER.defaultBlockState();
    }

    @Override
    default @Nullable ElementHolder createElementHolder(ServerLevel world, BlockPos pos, BlockState initialBlockState) {
        return new BlockStateModel(initialBlockState, pos, 100) {
            @Override
            public boolean startWatching(ServerGamePacketListenerImpl player) {
                if (OptionalClientNetworking.canSyncRawToClient(player)) return false;
                return super.startWatching(player);
            }
        };
    }
}
