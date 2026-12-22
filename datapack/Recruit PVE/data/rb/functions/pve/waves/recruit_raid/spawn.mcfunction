scoreboard players operation #RecruitRaidCap PVE = #EnemyCap PVE
scoreboard players operation #RecruitRaidCap PVE -= #SideExtraSpawnCap PVE
scoreboard players operation #RecruitRaidCap PVE /= #Two PVE
scoreboard players operation RaidCap PVE = #RecruitRaidCap PVE
scoreboard players operation #RecruitRaidCount PVE = #RecruitRaidCap PVE
scoreboard players set #SpawnQueueActive PVE 1
execute if score #RecruitRaidFaction PVE matches 1 run function rb:pve/waves/recruit_raid/announce_general
execute if score #RecruitRaidFaction PVE matches 2 run function rb:pve/waves/recruit_raid/announce_japanese
execute if score #RecruitRaidFaction PVE matches 3 run function rb:pve/waves/recruit_raid/announce_mixed
execute if score #RecruitRaidFaction PVE matches 4 run function rb:pve/waves/recruit_raid/announce_pirate
execute if score #RecruitRaidFaction PVE matches 5 run function rb:pve/waves/recruit_raid/announce_hexbound
execute if score #RecruitRaidFaction PVE matches 6 run function rb:pve/waves/recruit_raid/announce_dragon
function rb:pve/waves/recruit_raid/commanders/spawn
execute if score #RecruitRaidFaction PVE matches 5 run function rb:pve/waves/recruit_raid/hexbound/guarantee_start
function rb:pve/waves/recruit_raid/spawn_loop
