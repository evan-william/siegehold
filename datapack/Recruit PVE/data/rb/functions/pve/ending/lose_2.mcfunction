playsound minecraft:entity.wither.ambient master @a ~ ~ ~ 10000 0.45
playsound minecraft:block.respawn_anchor.deplete master @a ~ ~ ~ 10000 0.7
playsound minecraft:block.bell.use master @a ~ ~ ~ 10000 0.35
effect give @a[team=Defender] minecraft:darkness 6 0 true
effect give @a[team=Defender] minecraft:mining_fatigue 6 1 true
execute at @a run particle minecraft:ash ~ ~1.4 ~ 24 5 24 0.03 180 force @a
schedule function rb:pve/ending/lose_3 45t
