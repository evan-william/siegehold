scoreboard players set #HexboundVolleyCD PVE 1600
tellraw @a [{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"Break their chant. Mark every helm with the rift.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.volley_01 master @s ~ ~ ~ 10000 1
playsound minecraft:entity.illusioner.cast_spell master @a ~ ~ ~ 10000 0.75 0.8
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 1.0 0.45
execute at @a run particle minecraft:dragon_breath ~ ~1.1 ~ 1.5 0.6 1.5 0.05 80 force @a
execute at @a run particle minecraft:end_rod ~ ~2.2 ~ 1.2 0.4 1.2 0.10 36 force @a
execute at @a as @e[team=Defender,distance=..4,sort=nearest,limit=5] run damage @s 2 minecraft:magic
execute at @a run effect give @e[team=Defender,distance=..4] minecraft:slowness 4 1 true
