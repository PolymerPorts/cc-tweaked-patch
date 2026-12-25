package eu.pb4.cctpatch.impl.util;

import dan200.computercraft.api.ComputerCraftAPI;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.api.networking.v1.context.PacketContextProvider;
import net.fabricmc.fabric.impl.modprotocol.ModProtocolManager;
import net.minecraft.resources.Identifier;

import java.util.Map;


public class OptionalClientNetworking {
    public static final Identifier PROTOCOL_ID = Identifier.fromNamespaceAndPath(ComputerCraftAPI.MOD_ID, "id");

    public static boolean canSyncRawToClient(PacketContextProvider context) {
        return context != null && context.getPacketContext().orElse(ModProtocolManager.REMOTE_MOD_VERSIONS_KEY, Map.of()).containsKey(PROTOCOL_ID);
    }

    public static boolean canSyncRawToClient(PacketContext context) {
        return context != null && context.orElse(ModProtocolManager.REMOTE_MOD_VERSIONS_KEY, Map.of()).containsKey(PROTOCOL_ID);
    }
}
