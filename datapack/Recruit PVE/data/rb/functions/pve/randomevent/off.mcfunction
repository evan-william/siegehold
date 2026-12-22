scoreboard players set #EventEnabled RB_EventEnabled 0
function rb:pve/events/cancel_roll
tellraw @a [{"text":"[PVE Random Event] ","color":"dark_gray"},{"text":"OFF","color":"red","bold":true},{"text":" - random PVE events disabled.","color":"gray"}]
