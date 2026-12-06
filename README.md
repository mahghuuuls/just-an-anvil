# Just an Anvil

Just an Anvil changes how placed vanilla anvils work in Minecraft 1.12.2 Forge. In Decorative mode, activating an anvil opens no screen. In Repair All mode, the Repair Items screen lets a player repair one item in the input slot or repair eligible carried and equipped gear for free. Repair All includes the input slot, hotbar, main inventory, armor and offhand. The server controls the mode and exact item-ID blacklist.

## Mod compatibility

Removing an anvil invalidates its open repair windows. This includes ordinary breaks, falling anvils and replacements that send Forge block-update or neighbor notifications. If another mod silently removes an anvil and restores an identical anvil at the same position within one server tick, an existing repair window can remain usable. This specific replacement pattern is unsupported.
