scoreboard players set #MusicMode PVE 0
scoreboard players set #MusicTimer PVE_Timer 0
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEEnemy] if score #SEC_MultiFactionRaid PVE matches 1 run function rb:pve/music/play_recruit_raid_multi
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEEnemy] unless score #SEC_MultiFactionRaid PVE matches 1 run function rb:pve/music/play_recruit_raid
execute unless score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEEnemy] if entity @e[tag=PVEBoss] run function rb:pve/music/play_boss
execute unless score #RecruitRaidActive PVE matches 1 unless score #MusicMode PVE matches 2 if entity @e[tag=PVEEnemy] if entity @e[tag=PVEBattleRam] run function rb:pve/music/play_boss
execute unless score #RecruitRaidActive PVE matches 1 if score #MusicMode PVE matches 0 if entity @e[tag=PVEEnemy] run function rb:pve/music/play_battle
execute if score #MusicMode PVE matches 0 run schedule function rb:pve/music/wave_start_retry 10t replace
