tag @s add pvpzone_ready
tp @s 0 104 0
give @s minecraft:compass 1
title @s title {text:"PVP TRAINING HUB",color:"gold",bold:true}
title @s subtitle {text:"Java 1.21.11  •  Fabric + HeroBot",color:"aqua"}
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.8 1.2
tellraw @s [{"text":"\n╔══════════════════════════════════════╗\n","color":"gold","bold":true},{"text":"   PVP ARENA TRAINING 1.21.11\n","color":"yellow","bold":true},{"text":"╚══════════════════════════════════════╝\n","color":"gold","bold":true},{"text":"[ OPEN CONTROL MENU ]","color":"green","bold":true,"clickEvent":{"action":"run_command","command":"/function pvpzone:menu"}},{"text":"   "},{"text":"[ VIEW MAP ]","color":"aqua","bold":true,"clickEvent":{"action":"run_command","command":"/function pvpzone:map"}},{"text":"\nUse the glowing hub portals or the menu to choose an arena." ,"color":"gray"}]
