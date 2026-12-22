tp @s ^ ^ ^1.25
particle minecraft:smoke ~ ~ ~ 0.08 0.08 0.08 0.02 5 normal
particle minecraft:ash ~ ~ ~ 0.08 0.08 0.08 0.02 4 normal
execute if entity @e[team=Defender,distance=..2.4] run function rb:pve/waves/recruit_raid/siege/pirate_cannon_shell_impact
execute unless block ~ ~ ~ minecraft:air unless block ~ ~ ~ minecraft:cave_air unless block ~ ~ ~ minecraft:void_air run function rb:pve/waves/recruit_raid/siege/pirate_cannon_shell_impact
execute if entity @s[nbt={inGround:1b}] run function rb:pve/waves/recruit_raid/siege/pirate_cannon_shell_impact
scoreboard players add @s Cooldown 1
kill @s[scores={Cooldown=90..}]

