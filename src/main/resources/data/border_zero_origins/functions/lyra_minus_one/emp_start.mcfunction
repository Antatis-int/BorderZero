borderzero_lyra_shield_consume_emp
resource change @s border_zero_origins:lyra_minus_one/emp_timer 40
playsound minecraft:block.beacon.deactivate player @a[distance=..16] ~ ~ ~ 1.2 0.7
particle minecraft:flash ~ ~1 ~ 0 0 0 0 1
effect give @s minecraft:resistance 2 4 true
