execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 450
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Regeneration Battle Standard","color":"light_purple","bold":true}',CustomNameVisible:1b,Tags:["PVEBattleStandard","PVEBattleStandardRegen","PVEBattleStandardFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEBattleStandardAnchor"]}
defenderstructure legacy_capture 6 1 14
function rb:pve/buildings/battle_standard_regen_build
defenderstructure legacy_bind
execute as @a at @s run playsound war_horns:horn_sounds master @s ~ ~ ~ 10000 1.1
execute as @a at @s run playsound war_horns:hornofhope record @s ~ ~ ~ 10000 0.75
execute at @s run particle minecraft:flash ~ ~2 ~ 0 0 0 0 1 force @a
tellraw @a {"text":"[DEFENSE] Regeneration Battle Standard raised.","color":"light_purple","bold":true}
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 10000 0.75
kill @s
