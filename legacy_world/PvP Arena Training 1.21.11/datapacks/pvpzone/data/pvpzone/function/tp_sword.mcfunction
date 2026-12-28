tp @s -64 104 -64 0 0
playsound minecraft:block.note_block.chime master @s ~ ~ ~ 0.7 1.2
tellraw @s [{"text":"[Arena] ","color":"gold"},{"text":"Teleported. Open the menu for kits and bot controls.","color":"green"},{"text":" [MENU]","color":"aqua","clickEvent":{"action":"run_command","command":"/function pvpzone:menu"}}]
