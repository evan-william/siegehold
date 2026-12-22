execute if score #MusicMode PVE matches 1.. unless score #PveBattleTrack RNG matches 1..38 run scoreboard players set #MusicMode PVE 0
scoreboard players add #MusicTimer PVE_Timer 1
execute unless entity @e[tag=PVEEnemy,limit=1] unless score #MusicMode PVE matches 0 run function rb:pve/music/stop
execute if score #RecruitRaidActive PVE matches 1 if score #SEC_MultiFactionRaid PVE matches 1 if entity @e[tag=PVEEnemy,limit=1] unless score #MusicMode PVE matches 4 run function rb:pve/music/play_recruit_raid_multi
execute if score #RecruitRaidActive PVE matches 1 unless score #SEC_MultiFactionRaid PVE matches 1 if entity @e[tag=PVEEnemy,limit=1] unless score #MusicMode PVE matches 3 run function rb:pve/music/play_recruit_raid
execute unless score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEEnemy,limit=1] if entity @e[tag=PVEBoss,limit=1] unless score #MusicMode PVE matches 2 run function rb:pve/music/play_boss
execute unless score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEEnemy,limit=1] if entity @e[tag=PVEBattleRam,limit=1] unless score #MusicMode PVE matches 2 run function rb:pve/music/play_boss
execute unless score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEEnemy,limit=1] unless entity @e[tag=PVEBoss,limit=1] unless entity @e[tag=PVEBattleRam,limit=1] unless score #MusicMode PVE matches 1 run function rb:pve/music/play_battle
