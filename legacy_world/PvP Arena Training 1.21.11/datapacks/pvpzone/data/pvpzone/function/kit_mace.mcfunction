clear @s
item replace entity @s armor.head with minecraft:diamond_helmet
item replace entity @s armor.chest with minecraft:diamond_chestplate
item replace entity @s armor.legs with minecraft:diamond_leggings
item replace entity @s armor.feet with minecraft:diamond_boots
item replace entity @s weapon.mainhand with minecraft:mace
item replace entity @s weapon.offhand with minecraft:wind_charge 16
item replace entity @s hotbar.1 with minecraft:wind_charge 32
item replace entity @s hotbar.2 with minecraft:water_bucket
item replace entity @s hotbar.3 with minecraft:golden_apple 8
tellraw @s {text:"Mace / slam kit equipped.",color:"light_purple"}
