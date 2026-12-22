scoreboard players add @a[team=Defender] PVE_Deaths 0
scoreboard players add @a[team=Defender] PVE_DeathsSeen 0
scoreboard players add @a[team=Defender] PVE_DeathTotal 0
scoreboard players add @a[team=Defender] PVE_Revives 0
scoreboard players add @a[team=Defender] PVE_EmeraldSpent 0
scoreboard players add @a[team=Defender] PVE_EmeraldGained 0
gamemode spectator @a[team=Defender,tag=PVEDead,gamemode=!spectator]
execute as @a[team=Defender] unless score @s PVE_Deaths = @s PVE_DeathsSeen run function rb:pve/players/death
execute if score #Active PVE matches 1 if entity @a[team=Defender] unless entity @a[team=Defender,gamemode=!spectator,tag=!PVEDead] run function rb:pve/lose
