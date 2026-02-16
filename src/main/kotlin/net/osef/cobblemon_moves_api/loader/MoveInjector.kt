package net.osef.cobblemon_moves_api.loader

import com.cobblemon.mod.common.api.moves.MoveTemplate
import com.cobblemon.mod.common.api.moves.Moves
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.api.pokemon.moves.Learnset
import com.google.gson.Gson
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.server.ServerStartedEvent
import java.io.InputStreamReader
import java.lang.reflect.Field
import java.util.ArrayList
import java.util.HashMap
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object MoveInjector {
    private val LOGGER: Logger = LogManager.getLogger("CobblemonMovesApi")
    private val gson = Gson()
    
    // Cache reflection fields
    private val tmMovesField by lazy { getField("tmMoves") }
    private val tutorMovesField by lazy { getField("tutorMoves") }
    private val eggMovesField by lazy { getField("eggMoves") }
    private val legacyMovesField by lazy { getField("legacyMoves") }
    private val levelUpMovesField by lazy { getField("levelUpMoves") }

    fun register() {
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(this)
    }

    @SubscribeEvent
    fun onServerStarted(event: ServerStartedEvent) {
        LOGGER.info("ACMA: Server started, processing moves...")
        processResources(event.server.resourceManager)
    }

    private fun getField(name: String): Field {
        val field = Learnset::class.java.getDeclaredField(name)
        field.isAccessible = true
        return field
    }

    private fun processResources(resourceManager: ResourceManager) {
        val resources = resourceManager.listResources("moves_additions") { loc ->
            loc.path.endsWith(".json")
        }
        
        resources.forEach { (loc, res) ->
            try {
                res.open().use { stream ->
                    InputStreamReader(stream).use { reader ->
                        parseJson(reader, loc.toString())
                    }
                }
            } catch (e: Exception) {
                LOGGER.error("Error processing $loc", e)
            }
        }
    }

    private fun parseJson(reader: InputStreamReader, location: String) {
        val json = gson.fromJson(reader, JsonObject::class.java)
        val targetName = json.get("target").asString
        val movesArray = json.getAsJsonArray("moves")
        
        val species = PokemonSpecies.getByIdentifier(ResourceLocation.parse(targetName))
        if (species == null) {
            LOGGER.error("Species $targetName not found for $location")
            return
        }

        val movesToAdd = movesArray.map { it.asString }
        injectMoves(species.moves, movesToAdd, targetName)
    }

    private fun injectMoves(learnset: Learnset, moves: List<String>, name: String) {
        val tms = ArrayList<MoveTemplate>()
        val tutors = ArrayList<MoveTemplate>()
        val eggs = ArrayList<MoveTemplate>()
        val legacies = ArrayList<MoveTemplate>()
        val levelUps = HashMap<Int, MutableList<MoveTemplate>>()

        moves.forEach { categorizeMove(it, tms, tutors, eggs, legacies, levelUps) }

        if (tms.isNotEmpty()) injectList(learnset, tmMovesField, tms)
        if (tutors.isNotEmpty()) injectList(learnset, tutorMovesField, tutors)
        if (eggs.isNotEmpty()) injectList(learnset, eggMovesField, eggs)
        if (legacies.isNotEmpty()) injectList(learnset, legacyMovesField, legacies)
        if (levelUps.isNotEmpty()) injectLevelUp(learnset, levelUps)
        
        LOGGER.info("Injected moves for $name")
    }

    private fun categorizeMove(entry: String, tms: MutableList<MoveTemplate>, 
                              tutors: MutableList<MoveTemplate>, eggs: MutableList<MoveTemplate>,
                              legacies: MutableList<MoveTemplate>, levelUps: MutableMap<Int, MutableList<MoveTemplate>>) {
        val parts = entry.split(":")
        if (parts.size != 2) return
        
        val move = Moves.getByName(parts[1]) ?: return
        
        when (parts[0]) {
            "tm" -> tms.add(move)
            "tutor" -> tutors.add(move)
            "egg" -> eggs.add(move)
            "legacy" -> legacies.add(move)
            else -> parts[0].toIntOrNull()?.let { 
                levelUps.computeIfAbsent(it) { ArrayList() }.add(move) 
            }
        }
    }

    private fun injectList(learnset: Learnset, field: Field, newMoves: List<MoveTemplate>) {
        try {
            val original = field.get(learnset) as? List<*> ?: emptyList<Any>()
            val mutable = ArrayList<MoveTemplate>()
            
            original.filterIsInstance<MoveTemplate>().forEach { mutable.add(it) }
            
            newMoves.forEach { if (!mutable.contains(it)) mutable.add(it) }
            
            field.set(learnset, mutable)
        } catch (e: Exception) {
            LOGGER.error("Failed to inject list", e)
        }
    }

    private fun injectLevelUp(learnset: Learnset, newMoves: Map<Int, List<MoveTemplate>>) {
        try {
            val original = levelUpMovesField.get(learnset) as? Map<*, *> ?: emptyMap<Any, Any>()
            val mutable = HashMap<Int, MutableList<MoveTemplate>>()

            // Deep copy existing map
            original.forEach { (k, v) ->
                if (k is Int && v is List<*>) {
                    mutable[k] = ArrayList(v.filterIsInstance<MoveTemplate>())
                }
            }

            // Add new moves logic
            newMoves.forEach { (level, moves) -> 
                moves.forEach { move -> addLevelUpMove(mutable, level, move) }
            }
            
            levelUpMovesField.set(learnset, mutable)
        } catch (e: Exception) {
            LOGGER.error("Failed to inject level up", e)
        }
    }

    private fun addLevelUpMove(map: MutableMap<Int, MutableList<MoveTemplate>>, level: Int, move: MoveTemplate) {
        val existingLevels = map.entries.filter { it.value.contains(move) }.map { it.key }
        
        val targetLevel = (existingLevels + level).minOrNull() ?: level
        
        // Remove from higher levels
        existingLevels.filter { it > targetLevel }.forEach { map[it]?.remove(move) }
        
        // Add to target level
        map.computeIfAbsent(targetLevel) { ArrayList() }.apply {
            if (!contains(move)) add(move)
        }
    }
}
