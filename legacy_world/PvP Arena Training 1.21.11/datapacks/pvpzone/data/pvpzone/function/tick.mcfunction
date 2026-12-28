# First-join welcome and live bot tracking
execute as @a[tag=!pvpzone_ready] run function pvpzone:welcome
execute if entity @a[name=PracticeBot] if entity @a[gamemode=!spectator,name=!PracticeBot] as @a[name=PracticeBot,limit=1] at @s run player PracticeBot look upon @p[gamemode=!spectator,name=!PracticeBot]
