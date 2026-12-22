execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 270
summon sniffer ~ ~ ~-4 {CustomName:'{"text":"Ice Xbow Support","color":"aqua","bold":true}',CustomNameVisible:1b,Tags:["PVEXbow","PVEXbowIce","PVEXbowFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEXbowAnchor"]}
summon armor_stand ~ ~3.15 ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:["PVEXbowVisual"]}
summon armor_stand ~ ~4.2 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Ice Xbow","color":"aqua","bold":true}',CustomNameVisible:1b,Tags:["PVEXbowLabel"]}
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/ice_xbow_build
defenderstructure legacy_bind
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Ice Xbow deployed.","color":"aqua"}]
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 1.0
playsound minecraft:block.glass.place master @a ~ ~ ~ 10000 0.55
kill @s
