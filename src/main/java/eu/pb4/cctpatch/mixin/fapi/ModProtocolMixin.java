package eu.pb4.cctpatch.mixin.fapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.fabricmc.fabric.impl.modprotocol.ModProtocolImpl;
import net.fabricmc.fabric.impl.modprotocol.ModProtocolManager;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;

@SuppressWarnings("UnstableApiUsage")
@Mixin(ModProtocolManager.class)
public class ModProtocolMixin {
    @WrapMethod(method = "add")
    private static ModProtocolImpl makeCCOptional(ModContainer container, ModProtocolImpl protocol, Operation<ModProtocolImpl> original) {
        if (protocol.id()
            .equals(Identifier.fromNamespaceAndPath("computercraft", "id"))
        ) {
            protocol = new ModProtocolImpl(
                protocol.id(), protocol.name(), protocol.version(),
                "", ""
            );
        }
        return original.call(container, protocol);
    }
}
