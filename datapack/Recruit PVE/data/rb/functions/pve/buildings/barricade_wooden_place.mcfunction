execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 24
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Wooden Barricade","color":"gold","bold":true}',CustomNameVisible:1b,Tags:["PVEBarricade","PVEWoodenBarricade","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEBarricadeAnchor","Type_Wooden"]}
defenderstructure legacy_capture 4 1 4
execute anchored eyes if entity @s[y_rotation=-45..45] run fill ~-2 ~ ~ ~1 ~ ~ mcwfences:spruce_picket_fence replace air
execute anchored eyes if entity @s[y_rotation=135..180] run fill ~-2 ~ ~ ~1 ~ ~ mcwfences:spruce_picket_fence replace air
execute anchored eyes if entity @s[y_rotation=-180..-135] run fill ~-2 ~ ~ ~1 ~ ~ mcwfences:spruce_picket_fence replace air
execute anchored eyes if entity @s[y_rotation=45..135] run fill ~ ~ ~-2 ~ ~ ~1 mcwfences:spruce_picket_fence replace air
execute anchored eyes if entity @s[y_rotation=-135..-45] run fill ~ ~ ~-2 ~ ~ ~1 mcwfences:spruce_picket_fence replace air
playsound minecraft:block.wood.place master @a ~ ~ ~ 10000 0.8
defenderstructure legacy_bind
tellraw @a {"text":"[DEFENSE] Wooden Barricade placed.","color":"gold","bold":true}
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 0.95
kill @s
