# Just an Anvil

Just an Anvil changes how placed vanilla anvils work in Minecraft 1.12.2 Forge. By default, activating an anvil opens the Repair Items screen. A player can repair one item in the input slot or repair eligible carried and equipped gear for free. Packs can select Decorative mode to disable the screen. Repair All includes the input slot, hotbar, main inventory, armor and offhand. The server controls the mode and exact item-ID blacklist.

Crouch and right-click the air with a vanilla name tag to edit it. Save writes one tag for free. Before saving, use Cancel or Escape to discard the edit. When editing a stack, the written tag joins a matching stack or uses an empty main-inventory slot. A written tag can be passed to another player and used on a creature as usual.

Place a written vanilla name tag and a target item in either crafting grid to preview the new name. Each craft uses one tag and renames one target, keeping its damage, enchantments and other saved item data.

## Mod compatibility

Removing an anvil invalidates its open repair windows. This includes ordinary breaks, falling anvils and replacements that send Forge block-update or neighbor notifications. If another mod silently removes an anvil and restores an identical anvil at the same position within one server tick, an existing repair window can remain usable. This specific replacement pattern is unsupported.
