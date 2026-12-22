tp @s ^ ^ ^1.65
particle minecraft:crit ~ ~ ~ 0.02 0.02 0.02 0.01 2 normal
execute if entity @e[team=Defender,distance=..1.2] run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_shot_impact
execute unless block ~ ~ ~ minecraft:air unless block ~ ~ ~ minecraft:cave_air unless block ~ ~ ~ minecraft:void_air run kill @s
execute if entity @s[nbt={inGround:1b}] run kill @s
scoreboard players add @s Cooldown 1
kill @s[scores={Cooldown=45..}]
