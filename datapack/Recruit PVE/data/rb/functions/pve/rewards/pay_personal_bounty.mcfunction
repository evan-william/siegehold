give @s minecraft:emerald 1
scoreboard players remove @s PVE_Payout 1
execute if score @s PVE_Payout matches 1.. run function rb:pve/rewards/pay_personal_bounty