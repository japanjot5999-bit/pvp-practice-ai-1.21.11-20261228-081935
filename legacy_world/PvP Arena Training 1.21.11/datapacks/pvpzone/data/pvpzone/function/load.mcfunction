# PvP Arena Training datapack bootstrap
execute unless data storage pvpzone:state built run forceload add -96 -96 96 96
data modify storage pvpzone:state bot_active set value 0b
gamerule keep_inventory true
gamerule spawn_mobs false
gamerule mob_griefing false
gamerule fire_spread_radius_around_player 0
gamerule advance_time false
gamerule advance_weather false
gamerule show_advancement_messages false
time set noon
weather clear
worldborder center 0 0
worldborder set 240
execute unless data storage pvpzone:state built run schedule function pvpzone:build 5t replace
