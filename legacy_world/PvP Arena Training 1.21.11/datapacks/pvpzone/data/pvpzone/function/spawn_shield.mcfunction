function pvpzone:spawn_common
item replace entity @a[name=PracticeBot,limit=1] weapon.mainhand with minecraft:shield
player PracticeBot move
player PracticeBot use continuous
player PracticeBot ping 50
tellraw @s {text:"Shield practice bot spawned. It holds its shield up for axe-disable and timing drills.",color:"gold"}
