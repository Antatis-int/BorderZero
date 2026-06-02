borderzero_lyra_shield_deplete
resource change @s border_zero_origins:lyra_minus_one/barrier -50
resource change @s border_zero_origins:lyra_minus_one/meltdown_timer -114
resource change @s border_zero_origins:lyra_minus_one/emp_timer 40
playsound minecraft:block.beacon.deactivate player @a[distance=..16] ~ ~ ~ 1.2 0.7
particle minecraft:flash ~ ~1 ~ 0 0 0 0 1
effect give @s minecraft:resistance 1 4 true
