execute if entity @a[name=PracticeBot] run player PracticeBot disconnect
data modify storage pvpzone:state bot_active set value 0b
tellraw @s {text:"Practice bot stopped and disconnected.",color:"red"}
