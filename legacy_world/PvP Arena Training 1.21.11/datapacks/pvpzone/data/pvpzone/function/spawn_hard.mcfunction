function pvpzone:spawn_common
item replace entity @a[name=PracticeBot,limit=1] weapon.mainhand with minecraft:netherite_sword
item replace entity @a[name=PracticeBot,limit=1] armor.head with minecraft:diamond_helmet
item replace entity @a[name=PracticeBot,limit=1] armor.chest with minecraft:diamond_chestplate
item replace entity @a[name=PracticeBot,limit=1] armor.legs with minecraft:diamond_leggings
item replace entity @a[name=PracticeBot,limit=1] armor.feet with minecraft:diamond_boots
player PracticeBot sprint
player PracticeBot attack interval 2
player PracticeBot ping 100
tellraw @s {text:"Hard PracticeBot spawned. Fast pressure, sprint and low attack interval.",color:"red"}
