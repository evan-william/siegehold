function rb:pve/waves/refresh_indoor_spawns
execute if score #Active PVE matches 1 if entity @a[limit=1] unless score #EventEnabled RB_EventEnabled matches 0 if score #EventRolling RB_Event matches 0 run function rb:pve/events/loop
team join Attacker @e[tag=PVEEnemy,tag=!PVETeamReady]
tag @e[tag=PVEEnemy,tag=!PVETeamReady] add PVETeamReady
effect give @e[tag=PVEEnemy] minecraft:fire_resistance 3 0 true
effect give @e[tag=PVEEnemy] minecraft:glowing 3 0 true
execute if score #RecruitRaidActive PVE matches 1 run effect give @e[tag=PVERecruitEnemy] minecraft:strength 5 0 true
execute if score #RecruitRaidActive PVE matches 1 run effect give @e[tag=PVERecruitEnemy,tag=!PVEWarbrandCommander,tag=!PVEDynastyCommander,tag=!PVEHexboundArchon,tag=!PVEDragonRecruit] minecraft:speed 5 0 true
execute if score #RecruitRaidFaction PVE matches 6 run effect give @e[tag=PVEDragonRecruit] minecraft:slowness 5 0 true
execute if score #RecruitRaidFaction PVE matches 6 run effect give @e[tag=PVEDragonMarshal] minecraft:slowness 5 0 true
execute if score #RecruitRaidFaction PVE matches 6 run effect give @e[tag=PVEDragonRaidSummon] minecraft:slowness 5 0 true
execute as @e[tag=PVEEnemy,tag=!PVENavReady] run attribute @s minecraft:generic.follow_range base set 128
execute as @e[tag=PVEEnemy,tag=!PVEDiffApplied] run function rb:pve/waves/apply_difficulty
execute as @e[tag=PVEEnemy,tag=!PVEWaveGearApplied] run function rb:pve/waves/apply_wave_gear
execute as @e[tag=PVELord] at @s run function rb:pve/waves/lord_loop
function rb:pve/waves/fantasy_healer_loop
tag @e[tag=PVEEnemy,tag=!PVENavReady] add PVENavReady
