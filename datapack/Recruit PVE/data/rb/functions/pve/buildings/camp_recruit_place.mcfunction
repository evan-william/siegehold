execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 64
summon pig ~ ~1 ~ {CustomName:'{"text":"Defender Recruit Camp","color":"blue","bold":true}',CustomNameVisible:1b,Tags:["PVECampHitbox","PVERecruitCamp","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVECampAnchor","PVERecruitCampAnchor"]}
setblock ~ ~ ~ minecraft:campfire
setblock ~1 ~ ~ minecraft:blue_carpet
setblock ~-1 ~ ~ minecraft:blue_carpet
setblock ~ ~ ~1 minecraft:blue_carpet
setblock ~ ~ ~-1 minecraft:blue_carpet
tellraw @a {"text":"[DEFENSE] Defender Recruit Camp built.","color":"blue","bold":true}
playsound war_horns:horn_sounds master @a ~ ~ ~ 10000 1
kill @s
