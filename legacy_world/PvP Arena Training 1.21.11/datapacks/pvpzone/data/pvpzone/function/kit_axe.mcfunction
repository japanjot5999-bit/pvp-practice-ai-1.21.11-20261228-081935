clear @s
item replace entity @s armor.head with minecraft:iron_helmet
item replace entity @s armor.chest with minecraft:iron_chestplate
item replace entity @s armor.legs with minecraft:iron_leggings
item replace entity @s armor.feet with minecraft:iron_boots
item replace entity @s weapon.mainhand with minecraft:diamond_axe
item replace entity @s weapon.offhand with minecraft:shield
item replace entity @s hotbar.1 with minecraft:golden_apple 8
item replace entity @s hotbar.2 with minecraft:water_bucket
item replace entity @s hotbar.3 with minecraft:cooked_beef 32
tellraw @s {text:"Axe / Shield kit equipped.",color:"green"}
