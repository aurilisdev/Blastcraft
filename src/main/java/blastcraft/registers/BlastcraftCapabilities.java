package blastcraft.registers;

import blastcraft.Blastcraft;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import voltaic.prefab.tile.GenericTile;
import voltaic.registers.VoltaicCapabilities;

@EventBusSubscriber(modid = Blastcraft.ID)
public class BlastcraftCapabilities {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {

	BlastcraftTiles.BLOCK_ENTITY_TYPES.getEntries().forEach(entry -> {
	    BlockEntityType<? extends GenericTile> type = (BlockEntityType<? extends GenericTile>) entry.get();
	    if (type == null) {
		throw new IllegalStateException("Missing block entity type: " + entry.getId());
	    }
	    event.registerBlockEntity(VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK,
		    type, GenericTile::getElectrodynamicCapability);
	    event.registerBlockEntity(Capabilities.Fluid.BLOCK,
		    type, GenericTile::getFluidHandlerCapability);
	    event.registerBlockEntity(VoltaicCapabilities.CAPABILITY_GASHANDLER_BLOCK,
		    type, GenericTile::getGasHandlerCapability);
	    event.registerBlockEntity(Capabilities.Item.BLOCK,
		    type, GenericTile::getItemHandlerCapability);
	    event.registerBlockEntity(Capabilities.Energy.BLOCK,
		    type, GenericTile::getForgeEnergyCapability);
	});

    }

}