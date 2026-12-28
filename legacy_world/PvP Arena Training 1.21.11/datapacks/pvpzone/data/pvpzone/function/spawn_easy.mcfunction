function pvpzone:spawn_common
item replace entity @a[name=PracticeBot,limit=1] weapon.mainhand with minecraft:stone_sword
item replace entity @a[name=PracticeBot,limit=1] armor.head with minecraft:leather_helmet
item replace entity @a[name=PracticeBot,limit=1] armor.chest with minecraft:leather_chestplate
item replace entity @a[name=PracticeBot,limit=1] armor.legs with minecraft:leather_leggings
item replace entity @a[name=PracticeBot,limit=1] armor.feet with minecraft:leather_boots
player PracticeBot sprint
player PracticeBot attack interval 12
player PracticeBot ping 0
tellraw @s {text:"Easy PracticeBot spawned. It tracks you, approaches and attacks slowly.",color:"green"}
