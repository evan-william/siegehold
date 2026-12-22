execute store result score @s Cooldown run siegeeventcard spawn_defender_engineer catapult
execute if score @s Cooldown matches 1 as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 56
execute unless score @s Cooldown matches 1 run summon minecraft:item ~ ~0.35 ~ {PickupDelay:10s,Item:{id:"minecraft:armor_stand",Count:1b,tag:{display:{Name:'{"text":"Defender Catapult Engineer","color":"gold","italic":false}',Lore:['{"text":"Deploy in open space. Comes with a catapult and automatic reload.","color":"gray","italic":false}']},EntityTag:{Tags:["PVEBuyDefenderCatapult"],Invisible:1b,Marker:1b,NoGravity:1b}}}}
execute unless score @s Cooldown matches 1 run tellraw @a[distance=..7] {"text":"Siege deployment needs open space. Contract refunded.","color":"red"}
kill @s
