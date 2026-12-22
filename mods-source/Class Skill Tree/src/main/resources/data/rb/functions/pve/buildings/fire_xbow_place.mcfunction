execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 270
summon sniffer ~ ~ ~-4 {CustomName:'{"text":"Fire Xbow Support","color":"red","bold":true}',CustomNameVisible:1b,Tags:["PVEXbow","PVEXbowFire","PVEXbowFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEXbowAnchor"]}
summon armor_stand ~ ~3.15 ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:["PVEXbowVisual"]}
summon armor_stand ~ ~4.2 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Fire Xbow","color":"red","bold":true}',CustomNameVisible:1b,Tags:["PVEXbowLabel"]}
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/fire_xbow_build
defenderstructure legacy_bind
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Fire Xbow deployed.","color":"red"}]
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 1.0
playsound minecraft:item.firecharge.use master @a ~ ~ ~ 10000 0.8
kill @s
