execute if score #ResumeOnJoin PVE matches 1 if entity @a[limit=1] run function rb:pve/admin/resume
execute if score #Active PVE matches 1 unless entity @a[limit=1] run function rb:pve/admin/auto_hold
# Placement markers are short-lived, so they do not need hundreds of idle scans every tick.
scoreboard players add #MarkerLoop PVE_Timer 1
scoreboard players add #ShopLoop PVE_Timer 1
execute if score #MarkerLoop PVE_Timer matches 20.. run function rb:pve/markers/loop
execute if score #MarkerLoop PVE_Timer matches 20.. run scoreboard players set #MarkerLoop PVE_Timer 0
execute if score #ShopLoop PVE_Timer matches 10.. run function rb:pve/shop/loop
execute if score #ShopLoop PVE_Timer matches 10.. run scoreboard players set #ShopLoop PVE_Timer 0
function rb:pve/autosell/tick
function rb:pve/forceload_tick
function rb:pve/king_loop
function rb:pve/gate/loop
function rb:pve/buildings/loop
execute if score #Active PVE matches 1 run function rb:pve/portals/loop
execute unless score #Active PVE matches 1 run kill @e[tag=PVEBuildingLure]
execute unless entity @e[tag=PVEEnemy,limit=1] run kill @e[tag=PVEBuildingLure]
execute if score #Active PVE matches 1 run function rb:pve/waves/loop
execute if score #Active PVE matches 1 run function rb:pve/path/loop
execute if score #Active PVE matches 1 run function rb:pve/atmosphere/loop
execute if score #Active PVE matches 1 run function rb:pve/mages/loop
execute if score #Active PVE matches 1 run function rb:pve/players/loop
execute if score #Active PVE matches 1 run function rb:pve/music/loop
execute unless score #Active PVE matches 1 unless score #MusicMode PVE matches 0 run function rb:pve/music/stop
