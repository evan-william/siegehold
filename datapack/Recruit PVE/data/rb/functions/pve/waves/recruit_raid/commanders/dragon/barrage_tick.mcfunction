kill @e[type=arrow,tag=PVEDragonArrow,nbt={inGround:1b}]
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander] run playsound minecraft:entity.arrow.shoot master @a ~ ~ ~ 10000 0.75
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/dragon/barrage_grid
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander] run scoreboard players remove #DragonBarrageStep PVE 1
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander] if score #DragonBarrageStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/dragon/barrage_tick 8t replace
schedule function rb:pve/waves/recruit_raid/commanders/dragon/barrage_cleanup 100t replace
execute unless score #RecruitRaidActive PVE matches 1 run scoreboard players set #DragonBarrageStep PVE 0
