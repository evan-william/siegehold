execute if entity @e[tag=PVEGate,distance=..20,limit=1] run function rb:pve/buildings/gatewright_place
execute unless entity @e[tag=PVEGate,distance=..20,limit=1] if entity @e[tag=PVESideGate,distance=..20,limit=1] run function rb:pve/buildings/gatewright_place
execute unless entity @e[tag=PVEGate,distance=..20,limit=1] unless entity @e[tag=PVESideGate,distance=..20,limit=1] run function rb:pve/buildings/gatewright_reject
