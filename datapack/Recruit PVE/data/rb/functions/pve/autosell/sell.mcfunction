scoreboard players set #AutoSellTotal PVE 0
scoreboard players set #AutoSellPay PVE 0
scoreboard players set #AutoSellRate PVE 16
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:0b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:1b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:2b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:3b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:4b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:5b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:6b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:7b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:8b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:9b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:10b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:11b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:12b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:13b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:14b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:15b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:16b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:17b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:18b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:19b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:20b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:21b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:22b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:23b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:24b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:25b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players set #AutoSellSlot PVE 0
execute store result score #AutoSellSlot PVE run data get block ~ ~ ~ Items[{Slot:26b}].Count 1
scoreboard players operation #AutoSellTotal PVE += #AutoSellSlot PVE
scoreboard players operation #AutoSellPay PVE = #AutoSellTotal PVE
scoreboard players operation #AutoSellPay PVE /= #AutoSellRate PVE
execute if score #AutoSellPay PVE matches 1.. run function rb:pve/autosell/payout
