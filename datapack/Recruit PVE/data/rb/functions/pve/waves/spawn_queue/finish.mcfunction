function rb:pve/waves/spread_spawned
function rb:pve/waves/boost_dragons
function rb:pve/waves/enchant/apply
function rb:pve/waves/cap_enemies
scoreboard players set #SpawnQueueActive PVE 0
scoreboard players set #SpawnQueuePhase PVE 0
scoreboard players set #SpawnQueueStage PVE 0
execute if score #AdminRare PVE matches 1..7 run function rb:pve/admin/consume_rare
