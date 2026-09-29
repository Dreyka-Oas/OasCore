gamerule advance_time false
gamerule advance_weather false
gamerule spawn_mobs false
gamerule respawn_radius 0
difficulty peaceful
time set 6000
weather clear
forceload add -16 -16 16 16
fill -8 63 -8 8 63 8 minecraft:smooth_stone
fill -8 64 -8 8 70 8 minecraft:air
setblock -1 64 3 minecraft:oak_sign[rotation=8]{front_text:{messages:["Menu pause :","le bouton OAS","à gauche","d'Options"]}}
setblock 1 64 3 minecraft:oak_sign[rotation=8]{front_text:{messages:["Dans le chat :","/oas","ou /oas suivi","du nom du mod"]}}
setworldspawn 0 64 0
say OasCore test world ready
