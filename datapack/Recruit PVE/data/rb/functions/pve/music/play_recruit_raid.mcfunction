scoreboard players set #MusicMode PVE 3
scoreboard players set #MusicTimer PVE_Timer 0
stopsound @a music
stopsound @a record
execute if score #RecruitRaidFaction PVE matches 2 run function rb:pve/music/play_recruit_raid_japanese
execute if score #RecruitRaidFaction PVE matches 4 run function rb:pve/music/play_recruit_raid_pirate
execute if score #RecruitRaidFaction PVE matches 5 run function rb:pve/music/play_recruit_raid_hexbound
execute if score #RecruitRaidFaction PVE matches 6 run function rb:pve/music/play_recruit_raid_dragon
execute unless score #RecruitRaidFaction PVE matches 2 unless score #RecruitRaidFaction PVE matches 4 unless score #RecruitRaidFaction PVE matches 5 unless score #RecruitRaidFaction PVE matches 6 run function rb:pve/music/play_recruit_raid_general
