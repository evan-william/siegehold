execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 128
summon pig ~ ~1 ~ {CustomName:'{"text":"Defender Cavalry Camp","color":"aqua","bold":true}',CustomNameVisible:1b,Tags:["PVECampHitbox","PVECavalryCamp","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVECampAnchor","PVECavalryCampAnchor"]}
setblock ~ ~ ~ minecraft:campfire
setblock ~1 ~ ~ minecraft:light_blue_carpet
setblock ~-1 ~ ~ minecraft:light_blue_carpet
setblock ~ ~ ~1 minecraft:blue_carpet
setblock ~ ~ ~-1 minecraft:blue_carpet
tellraw @a {"text":"[DEFENSE] Defender Cavalry Camp built.","color":"aqua","bold":true}
playsound war_horns:horn_sounds master @a ~ ~ ~ 10000 0.8
kill @s
