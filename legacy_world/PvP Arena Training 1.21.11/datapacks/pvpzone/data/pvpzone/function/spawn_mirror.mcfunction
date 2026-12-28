function pvpzone:spawn_common
player PracticeBot copycat @s
player PracticeBot ping 50
tellraw @s {text:"PracticeBot copied your inventory and action pack. Switch to your preferred kit first.",color:"aqua"}
