scoreboard players set #HexboundWeaknessCD PVE 1700
tellraw @a [{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"Hands cold. Knees hollow. Let the curse carry your weapons for you.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.weakness_01 master @s ~ ~ ~ 10000 1
playsound minecraft:entity.evoker.prepare_attack master @a ~ ~ ~ 10000 0.9 0.55
playsound minecraft:block.respawn_anchor.deplete master @a ~ ~ ~ 10000 0.55 0.75
effect give @e[team=Defender] minecraft:weakness 10 9 true
execute at @e[team=Defender] run particle minecraft:witch ~ ~1 ~ 0.45 0.7 0.45 0.08 28 force @a
execute at @e[team=Defender] run particle minecraft:soul_fire_flame ~ ~1 ~ 0.35 0.5 0.35 0.04 18 force @a
