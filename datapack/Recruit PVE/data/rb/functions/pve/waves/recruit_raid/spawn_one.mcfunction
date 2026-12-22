function rb:pve/waves/recruit_raid/select_spawn_abc
execute if score #RecruitRaidFaction PVE matches 1 run function rb:pve/waves/recruit_raid/pool_general
execute if score #RecruitRaidFaction PVE matches 2 run function rb:pve/waves/recruit_raid/pool_japanese
execute if score #RecruitRaidFaction PVE matches 3 run function rb:pve/waves/recruit_raid/pool_mixed
execute if score #RecruitRaidFaction PVE matches 4 run function rb:pve/waves/recruit_raid/pool_pirate
execute if score #RecruitRaidFaction PVE matches 5 run function rb:pve/waves/recruit_raid/pool_hexbound
execute if score #RecruitRaidFaction PVE matches 6 run function rb:pve/waves/recruit_raid/pool_dragon
function rb:pve/waves/recruit_raid/restore_spawn_c
