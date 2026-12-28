function pvpzone:spawn_common
item replace entity @a[name=PracticeBot,limit=1] weapon.mainhand with minecraft:netherite_spear
player PracticeBot attack interval 5
player PracticeBot ping 50
tellraw @s {text:"Spear practice bot spawned.",color:"aqua"}
