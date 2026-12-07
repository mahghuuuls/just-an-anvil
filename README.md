# Just an Anvil

Just an Anvil changes the vanilla anvil and adds item naming with vanilla name tags. Install it on the server and each client for Minecraft 1.12.2 Forge.

## Pack configuration

The server reads `config/justananvil.cfg` when the world opens. Reopen the world in single player or restart the dedicated server after editing it.

- `general.anvilMode` defaults to `Repair All`. The anvil remains a placeable, falling block and a crafting ingredient. Set the value to `Decorative` to disable the Repair Items screen. Both modes replace vanilla anvil operations, including enchantment merging and enchanted book application.
- `general.repairBlacklist` starts empty. List one exact item registry ID per line, such as `minecraft:bow`, to exclude every stack of that item from both repair buttons. This also lets packs exclude items that store charge as repairable damage.

Repair All covers the repair slot, hotbar, main inventory, armor and offhand. Items inside carried containers and items in extra equipment slots are outside its reach. When a repair window closes, its slotted item returns to the player's inventory. Overflow drops at the player during ordinary closure. A mod that silently removes an anvil and restores an identical anvil at the same position within one server tick can leave the existing repair window usable.

See the [player guide](MOD-PAGE.md), [changelog](CHANGELOG.md), [MIT license](LICENSE), and [third-party notices](THIRD-PARTY-NOTICES.md).
