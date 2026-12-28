execute if entity @a[name=PracticeBot] run player PracticeBot disconnect
execute at @s run playerspawn PracticeBot at ~ ~ ~8 facing 180 0 in survival on minecraft:overworld
item replace entity @a[name=PracticeBot,limit=1] weapon.mainhand with minecraft:iron_sword
item replace entity @a[name=PracticeBot,limit=1] armor.head with minecraft:iron_helmet
item replace entity @a[name=PracticeBot,limit=1] armor.chest with minecraft:iron_chestplate
item replace entity @a[name=PracticeBot,limit=1] armor.legs with minecraft:iron_leggings
item replace entity @a[name=PracticeBot,limit=1] armor.feet with minecraft:iron_boots
player PracticeBot look upon @s
player PracticeBot move forward
player PracticeBot sprint
player PracticeBot autojump true
player PracticeBot attack interval 6
data modify storage pvpzone:state bot_active set value 1b
