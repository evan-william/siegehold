function rb:pve/events/cancel_roll
scoreboard players operation #EventPick RB_Event = #AdminDispatchEvent RB_Event
scoreboard players set #EventTimer RB_Event 0
function rb:pve/events/dispatch
