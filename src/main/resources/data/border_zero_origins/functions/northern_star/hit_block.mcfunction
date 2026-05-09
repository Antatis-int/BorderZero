scoreboard objectives add food dummy
scoreboard players set #hit Northern_star 1
summon minecraft:firework_rocket ~ ~ ~ {LifeTime:0,Motion:[0.0,0.0,0.0],FireworksItem:{id:"minecraft:firework_rocket",Count:1,tag:{Fireworks:{Explosions:[{Type:4,Flicker:1,Colors:[I;14811135,15794175],FadeColors:[I;14811135,15794175]}]}}}}
summon minecraft:firework_rocket ~ ~ ~ {LifeTime:0,Motion:[0.0,0.0,0.0],FireworksItem:{id:"minecraft:firework_rocket",Count:1,tag:{Fireworks:{Explosions:[{Type:4,Flicker:1,Colors:[I;14811135,15794175],FadeColors:[I;14811135,15794175]}]}}}}
effect give @e[type=!minecraft:player,distance=..4] minecraft:wither 5 1 true
effect give @e[type=!minecraft:player,distance=..4] minecraft:weakness 5 5 true
effect give @e[type=!minecraft:player,distance=..4] minecraft:slowness 5 5 true
effect give @e[type=!minecraft:player,distance=..4] minecraft:blindness 5 5 true