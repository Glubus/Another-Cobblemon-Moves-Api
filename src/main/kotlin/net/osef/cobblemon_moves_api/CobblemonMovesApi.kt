package net.osef.cobblemon_moves_api

import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.osef.cobblemon_moves_api.loader.MoveInjector
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Mod("cobblemon_moves_api")
class CobblemonMovesApi(modEventBus: IEventBus) {
    private val LOGGER: Logger = LogManager.getLogger("CobblemonMovesApi")

    init {
        LOGGER.info("Cobblemon Moves API Initialized")
        MoveInjector.register()
    }
}
