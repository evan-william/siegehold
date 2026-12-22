execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run tp @s ~ ~0.22 ~
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run effect give @s minecraft:slow_falling 4 0 true
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run particle minecraft:end_rod ~ ~1 ~ 1.5 1.5 1.5 0.08 48 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run particle minecraft:flash ~ ~1.5 ~ 0 0 0 0 1 force @a
execute if score #DynastyAscendStep PVE matches 60 run time set night
execute if score #DynastyAscendStep PVE matches 52 run time set day
execute if score #DynastyAscendStep PVE matches 44 run time set night
execute if score #DynastyAscendStep PVE matches 36 run time set day
execute if score #DynastyAscendStep PVE matches 28 run time set night
execute if score #DynastyAscendStep PVE matches 20 run time set day
execute if score #DynastyAscendStep PVE matches 12 run time set night
execute if score #DynastyAscendStep PVE matches 4 run time set day
execute if score #DynastyAscendStep PVE matches 60 at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run summon lightning_bolt ~4 ~ ~
execute if score #DynastyAscendStep PVE matches 44 at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run summon lightning_bolt ~-4 ~ ~
execute if score #DynastyAscendStep PVE matches 28 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~ ~ ~4
execute if score #DynastyAscendStep PVE matches 12 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~ ~ ~-4
execute if score #DynastyAscendStep PVE matches 60 run playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 0.7
execute if score #DynastyAscendStep PVE matches 36 run playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 1.0
execute if score #DynastyAscendStep PVE matches 12 run playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 1.3
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run playsound minecraft:block.beacon.power_select master @a ~ ~ ~ 10000 0.35
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] as @a[tag=PVEDynastyUltTarget] at @s run tp @s ~ ~ ~ facing entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] eyes
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] run scoreboard players remove #DynastyAscendStep PVE 1
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if score #DynastyAscendStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/dynasty/ultimate_ascend 1t replace
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] unless score #DynastyAscendStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/dynasty/ultimate_charge 1t replace
execute unless score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/cleanup
execute unless entity @a[tag=PVEDynastyUltTarget] run function rb:pve/waves/recruit_raid/commanders/cleanup
