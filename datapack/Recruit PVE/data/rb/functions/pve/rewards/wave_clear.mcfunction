scoreboard players set #WaveRewarded PVE 1
scoreboard players set #NextWave PVE 300
execute if score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/cleanup
execute if score #RecruitRaidActive PVE matches 1 run scoreboard players set #RecruitRaidActive PVE 0
execute if score #RecruitRaidCap PVE matches 1.. run scoreboard players set #RecruitRaidCap PVE 0
scoreboard players reset RaidCap PVE
execute as @a[team=Defender] run scoreboard players operation @s PVE_WaveKills = @s PVE_MobKills
execute as @a[team=Defender] run scoreboard players operation @s PVE_WaveKills -= @s PVE_KillStart
scoreboard players set #WaveReward PVE 6
give @a[team=Defender] minecraft:emerald 6
execute if score #Wave PVE matches 5.. run scoreboard players add #WaveReward PVE 2
execute if score #Wave PVE matches 5.. run give @a[team=Defender] minecraft:emerald 2
execute if score #Wave PVE matches 10.. run scoreboard players add #WaveReward PVE 3
execute if score #Wave PVE matches 10.. run give @a[team=Defender] minecraft:emerald 3
execute if score #Wave PVE matches 20.. run scoreboard players add #WaveReward PVE 4
execute if score #Wave PVE matches 20.. run give @a[team=Defender] minecraft:emerald 4
execute if score #Wave PVE matches 35.. run scoreboard players add #WaveReward PVE 5
execute if score #Wave PVE matches 35.. run give @a[team=Defender] minecraft:emerald 5
execute if score #Wave PVE matches 50.. run scoreboard players add #WaveReward PVE 6
execute if score #Wave PVE matches 50.. run give @a[team=Defender] minecraft:emerald 6
execute if score #Wave PVE matches 75.. run scoreboard players add #WaveReward PVE 12
execute if score #Wave PVE matches 75.. run give @a[team=Defender] minecraft:emerald 12
execute if score #Wave PVE matches 100.. run scoreboard players add #WaveReward PVE 16
execute if score #Wave PVE matches 100.. run give @a[team=Defender] minecraft:emerald 16
execute if score #Difficulty PVE matches 3.. run scoreboard players add #WaveReward PVE 3
execute if score #Difficulty PVE matches 3.. run give @a[team=Defender] minecraft:emerald 3
execute if score #Difficulty PVE matches 4.. run scoreboard players add #WaveReward PVE 5
execute if score #Difficulty PVE matches 4.. run give @a[team=Defender] minecraft:emerald 5
execute if score #Difficulty PVE matches 5.. run scoreboard players add #WaveReward PVE 8
execute if score #Difficulty PVE matches 5.. run give @a[team=Defender] minecraft:emerald 8
execute as @a[team=Defender] run scoreboard players operation @s PVE_EmeraldGained += #WaveReward PVE
execute as @a[team=Defender] run scoreboard players operation @s PVE_Buy = @s PVE_WaveKills
execute as @a[team=Defender] run scoreboard players operation @s PVE_Buy *= #Six PVE
execute as @a[team=Defender] run scoreboard players operation @s PVE_Buy /= #Ten PVE
execute as @a[team=Defender] run scoreboard players operation @s PVE_Payout = @s PVE_Buy
execute as @a[team=Defender] run scoreboard players operation @s PVE_EmeraldGained += @s PVE_Buy
execute as @a[team=Defender,scores={PVE_Payout=1..}] run function rb:pve/rewards/pay_personal_bounty
title @a times 5 55 15
title @a title {"text":"WAVE CLEARED","color":"green","bold":true}
title @a subtitle [{"text":"+","color":"gold","bold":true},{"score":{"name":"#WaveReward","objective":"PVE"},"color":"gold","bold":true},{"text":" emerald gained","color":"yellow"}]
tellraw @a [{"text":"[Wave Cleared] ","color":"green","bold":true},{"text":"Defenders gained ","color":"gray"},{"score":{"name":"#WaveReward","objective":"PVE"},"color":"gold","bold":true},{"text":" emerald each. Next horn in 15 seconds.","color":"gray"}]
execute as @a[team=Defender] run tellraw @a [{"selector":"@s","color":"aqua","bold":true},{"text":" killed ","color":"gray"},{"score":{"name":"@s","objective":"PVE_WaveKills"},"color":"red","bold":true},{"text":" mobs this wave and gained +","color":"gray"},{"score":{"name":"@s","objective":"PVE_Buy"},"color":"gold","bold":true},{"text":" personal bounty emerald.","color":"yellow"}]
function rb:pve/rewards/combat_report
execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 2.0 1
execute as @a at @s run playsound minecraft:entity.player.levelup master @s ~ ~ ~ 2.0 1.2
execute at @a run particle minecraft:totem_of_undying ~ ~1.2 ~ 1 1 1 0.08 45 force @a
