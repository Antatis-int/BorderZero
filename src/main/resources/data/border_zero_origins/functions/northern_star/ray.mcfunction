execute unless block ~ ~ ~ #border_zero_origins:non_solid run function border_zero_origins:northern_star/hit_block
execute if score #hit Northern_star matches 0 as @e[tag=!chainray,distance=..2.0] at @s run function border_zero_origins:northern_star/hit_entity
scoreboard players add #distance Northern_star 1
execute if score #hit Northern_star matches 0 if score #distance Northern_star matches ..1333 positioned ^ ^ ^0.15 if loaded ~ ~ ~ run function border_zero_origins:northern_star/ray
particle minecraft:end_rod ~ ~ ~ 0.2 0.2 0.2 0.2 1