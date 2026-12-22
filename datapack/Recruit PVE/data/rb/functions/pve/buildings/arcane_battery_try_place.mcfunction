execute if entity @e[tag=PVEArcaneBattery,distance=..40,limit=1] run function rb:pve/buildings/arcane_battery_reject
execute unless entity @e[tag=PVEArcaneBattery,distance=..40,limit=1] run function rb:pve/buildings/arcane_battery_place
