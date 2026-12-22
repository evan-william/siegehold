scoreboard players set #RecruitRaidFaction PVE 1
execute if predicate rb:chance_50 run scoreboard players set #RecruitRaidFaction PVE 2
execute if predicate rb:chance_25 run scoreboard players set #RecruitRaidFaction PVE 3
execute if predicate rb:chance_25 run scoreboard players set #RecruitRaidFaction PVE 4
execute if predicate rb:chance_20 run scoreboard players set #RecruitRaidFaction PVE 5
execute if predicate rb:chance_15 run scoreboard players set #RecruitRaidFaction PVE 6
execute unless score #Wave PVE matches 20.. if score #RecruitRaidFaction PVE matches 2 run scoreboard players set #RecruitRaidFaction PVE 1
execute unless score #Wave PVE matches 30.. if score #RecruitRaidFaction PVE matches 6 run scoreboard players set #RecruitRaidFaction PVE 1
execute unless score #Wave PVE matches 40.. if score #RecruitRaidFaction PVE matches 5 run scoreboard players set #RecruitRaidFaction PVE 1
execute if score #SEC_AlliedFaction PVE matches 1.. if score #RecruitRaidFaction PVE matches 3 run scoreboard players set #RecruitRaidFaction PVE 1
execute if score #SEC_AlliedFaction PVE matches 1 if score #Wave PVE matches ..19 if score #RecruitRaidFaction PVE matches 1 run scoreboard players set #RecruitRaidFaction PVE 4
execute if score #SEC_AlliedFaction PVE matches 1 if score #Wave PVE matches 20.. if score #RecruitRaidFaction PVE matches 1 run scoreboard players set #RecruitRaidFaction PVE 2
execute if score #SEC_AlliedFaction PVE matches 2 if score #RecruitRaidFaction PVE matches 2 run scoreboard players set #RecruitRaidFaction PVE 4
execute if score #SEC_AlliedFaction PVE matches 4 if score #RecruitRaidFaction PVE matches 4 run scoreboard players set #RecruitRaidFaction PVE 1
execute if score #SEC_AlliedFaction PVE matches 5 if score #RecruitRaidFaction PVE matches 5 run scoreboard players set #RecruitRaidFaction PVE 1
execute if score #SEC_AlliedFaction PVE matches 6 if score #RecruitRaidFaction PVE matches 6 run scoreboard players set #RecruitRaidFaction PVE 1
execute unless score #Wave PVE matches 20.. if score #RecruitRaidFaction PVE matches 2 run scoreboard players set #RecruitRaidFaction PVE 4
execute unless score #Wave PVE matches 30.. if score #RecruitRaidFaction PVE matches 6 run scoreboard players set #RecruitRaidFaction PVE 1
execute unless score #Wave PVE matches 40.. if score #RecruitRaidFaction PVE matches 5 run scoreboard players set #RecruitRaidFaction PVE 1
