tag @s add ray_caster
tag @s add chainray
tag @s add temppos
scoreboard players set #hit Northern_star 0
scoreboard players set #distance Northern_star 0
effect give @s minecraft:resistance 1 5 true
execute positioned ~ ~1.3 ~ run function border_zero_origins:northern_star/ray
scoreboard objectives add Northern_star dummy
playsound minecraft:entity.illusioner.mirror_move master @a ~ ~ ~ 1 2
resource change @s border_zero_origins:northern_star/energy -50
tag @s remove ray_caster
tag @s remove chainray