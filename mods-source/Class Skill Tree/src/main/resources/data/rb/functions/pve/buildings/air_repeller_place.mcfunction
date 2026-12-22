execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 55
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Skyhook Air Repeller","color":"aqua","bold":true}',CustomNameVisible:0b,Tags:["PVEAirRepeller","PVEAirRepellerFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEAirRepellerAnchor"]}
summon armor_stand ~ ~5 ~ {Marker:1b,Invisible:1b,Tags:["PVEAirRepellerCore"]}
summon armor_stand ~ ~6.6 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Skyhook Air Repeller","color":"aqua","bold":true}',CustomNameVisible:1b,Tags:["PVEAirRepellerLabel"]}
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/air_repeller_build
defenderstructure legacy_bind
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Skyhook Air Repeller deployed.","color":"aqua"}]
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 10000 0.9
playsound minecraft:block.conduit.activate master @a ~ ~ ~ 10000 0.75
kill @s
