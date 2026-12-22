execute as @a[team=Defender] at @s run particle minecraft:ash ~ ~1.2 ~ 7 1.3 7 0.015 28 force @s
execute as @a[team=Defender] at @s run particle minecraft:campfire_cosy_smoke ~ ~1.4 ~ 2 0.6 2 0.015 6 force @s
execute as @a[team=Defender] at @s run particle minecraft:soul_fire_flame ~ ~1.1 ~ 1.8 0.5 1.8 0.015 5 force @s
execute as @a[team=Defender] at @s run playsound minecraft:ambient.cave master @s ~ ~ ~ 0.24 0.62
execute as @a[team=Defender] at @s if entity @e[tag=PVEEnemy,distance=..70] run playsound minecraft:block.chain.step master @s ~ ~ ~ 0.18 0.55
execute if score #Threat PVE matches 4.. as @a[team=Defender] at @s run playsound minecraft:block.note_block.bass master @s ~ ~ ~ 0.35 0.5
execute if score #Threat PVE matches 9.. as @a[team=Defender] at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 0.35 0.55
execute if score #Threat PVE matches 16.. as @a[team=Defender] at @s run playsound minecraft:entity.wither.ambient master @s ~ ~ ~ 0.22 0.75
execute if score #Threat PVE matches 12.. as @a[team=Defender] at @s if entity @e[tag=PVEEnemy,distance=..48] run particle minecraft:warped_spore ~ ~1.3 ~ 5 1.1 5 0.025 18 force @s
execute if score #Threat PVE matches 18.. as @a[team=Defender] at @s run playsound minecraft:entity.lightning_bolt.thunder weather @s ~ ~ ~ 0.18 1.8
