package donkey.dup

import org.bukkit.event.Listener
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityPortalEvent
import org.bukkit.entity.Donkey
import org.bukkit.entity.Llama
import org.bukkit.inventory.Inventory
import kotlin.random.Random

class DonkeyPortalListener(private val plugin: DonkeyDupPlugin) : Listener {

    @EventHandler
    fun onEntityPortal(event: EntityPortalEvent) {
        val entity = event.entity
        
        // Check if entity is a donkey or llama (both have chests)
        if (entity !is Donkey && entity !is Llama) {
            return
        }
        
        // Check if traveling to nether
        if (event.to?.world?.environment != org.bukkit.World.Environment.NETHER) {
            return
        }
        
        // 50% chance to duplicate
        if (Random.nextFloat() > 0.5) {
            return
        }
        
        plugin.logger.info("Donkey/Llama entering nether portal - duplicating!")
        
        // Schedule duplication after portal travel completes
        plugin.server.scheduler.runTaskLater(plugin, Runnable {
            duplicateDonkey(entity)
        }, 1L)
    }
    
    private fun duplicateDonkey(original: org.bukkit.entity.Entity) {
        if (original.isDead) {
            return
        }
        
        val world = original.world
        val location = original.location
        
        // Create new donkey/llama at the same location
        val duplicated = world.spawn(location, original.javaClass)
        
        // Copy attributes
        duplicated.customName = original.customName
        duplicated.isCustomNameVisible = original.isCustomNameVisible
        duplicated.setAI(original.hasAI())
        duplicated.setSilent(original.isSilent)
        
        if (original is Donkey && duplicated is Donkey) {
            // Copy donkey-specific attributes
            duplicated.domestication = original.domestication
            duplicated.inventory.setSaddle(original.inventory.saddle != null)
            duplicated.isCarryingChest = original.isCarryingChest
            duplicated.tamed = original.isTamed
            duplicated.owner = original.owner
            
            // Copy chest inventory if carrying chest
            if (original.isCarryingChest) {
                duplicated.isCarryingChest = true
                copyInventory(original.inventory, duplicated.inventory)
            }
        } else if (original is Llama && duplicated is Llama) {
            // Copy llama-specific attributes
            duplicated.domestication = original.domestication
            duplicated.inventory.setSaddle(original.inventory.saddle != null)
            duplicated.isCarryingChest = original.isCarryingChest
            duplicated.tamed = original.isTamed
            duplicated.owner = original.owner
            duplicated.color = original.color
            duplicated.strength = original.strength
            
            // Copy chest inventory if carrying chest
            if (original.isCarryingChest) {
                duplicated.isCarryingChest = true
                copyInventory(original.inventory, duplicated.inventory)
            }
        }
        
        // Copy health
        duplicated.health = original.health
        
        plugin.logger.info("Successfully duplicated ${original.name} at ${location}")
    }
    
    private fun copyInventory(source: Inventory, target: Inventory) {
        target.clear()
        for (i in 0 until source.size) {
            val item = source.getItem(i)
            if (item != null && !item.type.isAir) {
                target.setItem(i, item.clone())
            }
        }
    }
}
