effect give @s minecraft:speed 100 2
playsound minecraft:entity.generic.extinguish_fire player @a[distance=..10] ~ ~ ~ 30 1.1
particle minecraft:cloud ~ ~ ~ 1 1 1 0.1 30
resource change @s border_zero_origins:dream_knight/knight_energy -300