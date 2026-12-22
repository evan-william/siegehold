scoreboard players set #RecruitRaidActive PVE 0
scoreboard players reset #DynastyEmperorWave PVE
scoreboard players set #RecruitRaidFaction PVE 0
scoreboard players set #RecruitRaidPool PVE 0
scoreboard players set #RecruitRaidCap PVE 0
scoreboard players reset RaidCap PVE
execute if score #RecruitRaidForceFaction PVE matches 1.. run function rb:pve/waves/recruit_raid/force/consume
execute unless score #RecruitRaidActive PVE matches 1 if predicate rb:chance_10 run scoreboard players set #RecruitRaidActive PVE 1
execute unless score #RecruitRaidActive PVE matches 1 if score #RecruitRaidDryWaves PVE matches 8.. run scoreboard players set #RecruitRaidActive PVE 1
execute if score #RecruitRaidActive PVE matches 1 unless score #RecruitRaidFaction PVE matches 1.. run function rb:pve/waves/recruit_raid/pick_faction
execute if score #RecruitRaidActive PVE matches 1 run scoreboard players set #RecruitRaidDryWaves PVE 0
execute unless score #RecruitRaidActive PVE matches 1 run scoreboard players add #RecruitRaidDryWaves PVE 1
