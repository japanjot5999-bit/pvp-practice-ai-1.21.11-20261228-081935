# Build hub and 8 practice zones at y=100. Safe to run once.
# Hub clearing and floor
fill -23 101 -23 23 114 23 air
fill -22 100 -22 22 100 22 minecraft:polished_deepslate
fill -23 100 -23 23 100 23 minecraft:quartz_block outline
fill -21 101 -21 21 101 21 minecraft:deepslate_tiles outline
fill -4 101 -4 4 101 4 minecraft:sea_lantern
fill -3 101 -3 3 101 3 minecraft:yellow_concrete outline
fill -1 101 -1 1 101 1 minecraft:gold_block
# Hub pillars and beacon-style markers
fill -18 101 -18 -17 106 -17 minecraft:quartz_pillar
fill 17 101 -18 18 106 -17 minecraft:quartz_pillar
fill -18 101 17 -17 106 18 minecraft:quartz_pillar
fill 17 101 17 18 106 18 minecraft:quartz_pillar
setblock -18 107 -18 minecraft:sea_lantern
setblock 18 107 -18 minecraft:sea_lantern
setblock -18 107 18 minecraft:sea_lantern
setblock 18 107 18 minecraft:sea_lantern
# Wall-map board and coloured map field
fill -8 102 -20 8 112 -20 minecraft:black_concrete
fill -6 103 -19 6 111 -19 minecraft:gray_concrete
setblock 0 107 -18 minecraft:yellow_concrete
setblock 0 110 -18 minecraft:lime_concrete
setblock 0 104 -18 minecraft:blue_concrete
setblock -3 107 -18 minecraft:orange_concrete
setblock 3 107 -18 minecraft:purple_concrete
setblock -3 110 -18 minecraft:red_concrete
setblock 3 110 -18 minecraft:cyan_concrete
setblock -3 104 -18 minecraft:magenta_concrete
setblock 3 104 -18 minecraft:green_concrete
# Hub info board (sign text)
setblock -5 102 -19 minecraft:oak_wall_sign[facing=south]{front_text:{messages:[{text:"PVP HUB",color:"gold",bold:1b},{text:"N Combo | S Cart",color:"white"},{text:"W Axe | E Crystal",color:"white"},{text:"Menu: /function pvpzone:menu",color:"aqua"}],color:"black",has_glowing_text:1b}}
setblock 5 102 -19 minecraft:oak_wall_sign[facing=south]{front_text:{messages:[{text:"PRACTICE MODES",color:"gold",bold:1b},{text:"Sword • Shield • Crystal",color:"white"},{text:"Mace • Spear • Cart",color:"white"},{text:"Parkour • Combo",color:"white"}],color:"black",has_glowing_text:1b}}
# North: combo arena (0,-64)
fill -17 101 -81 17 115 -47 air
fill -17 100 -81 17 100 -47 minecraft:lime_concrete
fill -17 100 -81 17 100 -47 minecraft:lime_concrete outline
fill -17 101 -81 17 103 -47 minecraft:lime_stained_glass outline
fill -8 101 -72 -5 104 -69 minecraft:slime_block
fill 5 101 -59 8 104 -56 minecraft:slime_block
fill -2 101 -68 2 102 -60 minecraft:iron_block
# West: axe and shield arena (-64,0)
fill -81 101 -17 -47 115 17 air
fill -81 100 -17 -47 100 17 minecraft:stone_bricks
fill -81 100 -17 -47 100 17 minecraft:gold_block outline
fill -81 101 -17 -47 103 17 minecraft:stone_brick_wall outline
fill -70 101 -4 -69 104 4 minecraft:polished_andesite
fill -59 101 -4 -58 104 4 minecraft:polished_andesite
# East: crystal PvP arena (64,0)
fill 47 101 -17 81 115 17 air
fill 47 100 -17 81 100 17 minecraft:obsidian
fill 47 100 -17 81 100 17 minecraft:crying_obsidian outline
fill 47 101 -17 81 103 17 minecraft:obsidian outline
fill 61 101 -3 67 103 3 minecraft:obsidian
setblock 64 105 0 minecraft:crying_obsidian
setblock 59 101 0 minecraft:respawn_anchor[charges=4]
setblock 69 101 0 minecraft:respawn_anchor[charges=4]
# South: minecart PvP arena (0,64)
fill -17 101 47 17 115 81 air
fill -17 100 47 17 100 81 minecraft:gray_concrete
fill -17 100 47 17 100 81 minecraft:iron_block outline
fill -17 101 47 17 103 81 minecraft:iron_bars outline
fill -12 101 64 12 101 64 minecraft:powered_rail[shape=east_west,powered=true]
fill 0 101 53 0 101 75 minecraft:rail[shape=north_south]
setblock -10 101 64 minecraft:activator_rail[shape=east_west,powered=true]
setblock 10 101 64 minecraft:activator_rail[shape=east_west,powered=true]
# Northwest: classic sword arena (-64,-64)
fill -81 101 -81 -47 115 -47 air
fill -81 100 -81 -47 100 -47 minecraft:polished_andesite
fill -81 100 -81 -47 100 -47 minecraft:quartz_block outline
fill -81 101 -81 -47 103 -47 minecraft:glass outline
fill -74 101 -74 -72 106 -72 minecraft:quartz_pillar
fill -56 101 -74 -54 106 -72 minecraft:quartz_pillar
fill -74 101 -56 -72 106 -54 minecraft:quartz_pillar
fill -56 101 -56 -54 106 -54 minecraft:quartz_pillar
# Northeast: spear/long-range arena (64,-64)
fill 47 101 -81 81 115 -47 air
fill 47 100 -81 81 100 -47 minecraft:cyan_concrete
fill 47 100 -81 81 100 -47 minecraft:sea_lantern outline
fill 47 101 -81 81 103 -47 minecraft:cyan_stained_glass outline
fill 58 101 -69 70 103 -69 minecraft:hay_block
fill 58 101 -56 70 103 -56 minecraft:hay_block
fill 63 101 -62 65 105 -60 minecraft:target
# Southwest: mace slam arena (-64,64)
fill -81 101 47 -47 115 81 air
fill -81 100 47 -47 100 81 minecraft:purple_concrete
fill -81 100 47 -47 100 81 minecraft:amethyst_block outline
fill -81 101 47 -47 103 81 minecraft:purple_stained_glass outline
fill -77 101 61 -74 108 69 minecraft:polished_deepslate
fill -76 109 62 -75 109 68 minecraft:slime_block
# Southeast: movement / parkour arena (64,64)
fill 47 101 47 81 115 81 air
fill 47 100 47 81 100 81 minecraft:moss_block
fill 47 100 47 81 100 81 minecraft:lime_concrete outline
fill 47 101 47 81 103 81 minecraft:lime_stained_glass outline
setblock 53 101 75 minecraft:stone
setblock 57 102 70 minecraft:stone
setblock 62 103 65 minecraft:stone
setblock 67 104 60 minecraft:stone
setblock 72 105 55 minecraft:stone
setblock 76 106 51 minecraft:gold_block
# Directional floor arrows in hub
fill -2 101 -15 2 101 -13 minecraft:lime_concrete
fill -2 101 13 2 101 15 minecraft:blue_concrete
fill -15 101 -2 -13 101 2 minecraft:orange_concrete
fill 13 101 -2 15 101 2 minecraft:purple_concrete
# Set safe spawn and mark successful build
setworldspawn 0 104 0
forceload remove -96 -96 96 96
data modify storage pvpzone:state built set value 1b
tellraw @a [{"text":"[PvP Arena] ","color":"gold","bold":true},{"text":"Hub and 8 arenas built! Use ","color":"green"},{"text":"/function pvpzone:menu","color":"aqua","clickEvent":{"action":"run_command","command":"/function pvpzone:menu"}},{"text":" to start.","color":"green"}]
