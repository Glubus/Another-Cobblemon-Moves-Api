package net.osef.cobblemon_moves_api

import net.fabricmc.api.ModInitializer
import net.osef.cobblemon_moves_api.loader.MoveInjector
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

class CobblemonMovesApi : ModInitializer {
    private val LOGGER: Logger = LogManager.getLogger("CobblemonMovesApi")

    override fun onInitialize() {
        LOGGER.info("Cobblemon Moves API Initialized")
        MoveInjector.register()
    }
}
