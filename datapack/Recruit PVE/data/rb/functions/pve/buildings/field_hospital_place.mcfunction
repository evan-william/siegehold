execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 202
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Field Hospital","color":"green","bold":true}',CustomNameVisible:1b,Tags:["PVEFieldHospital","PVEAdvancedBuilding","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEFieldHospitalAnchor"]}
function rb:pve/buildings/field_hospital_build
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Field Hospital deployed with 12 Medical Charges.","color":"green"}]
playsound minecraft:block.brewing_stand.brew master @a ~ ~ ~ 1.8 1.1
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 1.2 1.35
kill @s
