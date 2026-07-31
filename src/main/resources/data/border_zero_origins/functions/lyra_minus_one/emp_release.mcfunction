tag @s add bzo_lmo_source
playsound border_zero_origins:lyra_minus_one.emp player @a[distance=..24] ~ ~ ~ 1.2 1
particle minecraft:end_rod ~ ~1 ~ 10 2 10 0.15 160
particle minecraft:flash ~ ~1 ~ 0 0 0 0 1
execute at @s as @e[distance=..10,tag=!bzo_lmo_source] unless entity @s[type=#border_zero_origins:non_living_targets] if data entity @s Health run damage @s 5 minecraft:magic by @e[tag=bzo_lmo_source,sort=nearest,limit=1]
execute at @s as @e[distance=..10,tag=!bzo_lmo_source] unless entity @s[type=#border_zero_origins:non_living_targets] if data entity @s Health run effect give @s minecraft:slowness 20 3 true
execute at @s as @e[distance=..10,tag=!bzo_lmo_source] unless entity @s[type=#border_zero_origins:non_living_targets] if data entity @s Health run effect give @s minecraft:weakness 20 3 true
execute at @s as @e[distance=..10,tag=!bzo_lmo_source] unless entity @s[type=#border_zero_origins:non_living_targets] if data entity @s Health run effect give @s border_zero:ender_meltdown 20 0 true
execute at @s as @e[distance=..10,tag=!bzo_lmo_source] unless entity @s[type=#border_zero_origins:non_living_targets] if data entity @s Health run effect give @s minecraft:blindness 20 2 true
tag @s remove bzo_lmo_source
