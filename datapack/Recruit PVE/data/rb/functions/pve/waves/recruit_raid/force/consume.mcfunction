scoreboard players set #RecruitRaidActive PVE 1
scoreboard players operation #RecruitRaidFaction PVE = #RecruitRaidForceFaction PVE
scoreboard players set #RecruitRaidForceFaction PVE 0
execute if score #SEC_AlliedFaction PVE matches 1.. if score #RecruitRaidFaction PVE matches 3 run function rb:pve/waves/recruit_raid/pick_faction
execute if score #SEC_AlliedFaction PVE matches 1.. if score #RecruitRaidFaction PVE = #SEC_AlliedFaction PVE run function rb:pve/waves/recruit_raid/pick_faction
