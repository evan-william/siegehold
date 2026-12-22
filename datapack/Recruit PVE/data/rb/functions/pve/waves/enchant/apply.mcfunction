# Random equipment enchant pass. Higher tiers are rarer and checked first.
tag @e[tag=PVEEnemy] remove PVEEnchanted
execute if score #Wave PVE matches 76.. as @e[tag=PVEEnemy,tag=!PVEEnchanted,sort=random,limit=8] if predicate rb:chance_1 run function rb:pve/waves/enchant/legendary
execute if score #Wave PVE matches 51.. as @e[tag=PVEEnemy,tag=!PVEEnchanted,sort=random,limit=12] if predicate rb:chance_3 run function rb:pve/waves/enchant/rare
execute if score #Wave PVE matches 36.. as @e[tag=PVEEnemy,tag=!PVEEnchanted,sort=random,limit=20] if predicate rb:chance_8 run function rb:pve/waves/enchant/high
execute if score #Wave PVE matches 16.. as @e[tag=PVEEnemy,tag=!PVEEnchanted,sort=random,limit=30] if predicate rb:chance_15 run function rb:pve/waves/enchant/mid
execute if score #Wave PVE matches 1.. as @e[tag=PVEEnemy,tag=!PVEEnchanted,sort=random,limit=45] if predicate rb:chance_30 run function rb:pve/waves/enchant/low
# Bosses get a small extra chance, but still respect rarity.
execute if score #Wave PVE matches 26.. as @e[tag=PVEEnemy,tag=PVEBoss,tag=!PVEEnchanted,sort=random,limit=4] if predicate rb:chance_10 run function rb:pve/waves/enchant/high
execute if score #Wave PVE matches 61.. as @e[tag=PVEEnemy,tag=PVEBoss,tag=!PVEEnchanted,sort=random,limit=3] if predicate rb:chance_5 run function rb:pve/waves/enchant/rare
