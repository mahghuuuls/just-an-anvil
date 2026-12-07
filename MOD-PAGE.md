Adds an editor for writing vanilla name tags without an anvil and a crafting recipe that transfers a tag's name to an item. By default, a placed anvil opens a free repair screen. Packs can also make the anvil decorative. Both modes replace the vanilla anvil screen, removing access to enchantment merging, enchanted book application, and modded recipes that rely on that screen.
<br>

<span style="color:#d6a100">**AI usage disclaimer:** This mod was developed with AI-agent assistance using [this agent workflow](https://github.com/mahghuuuls/minecraft-1.12.2-mod-agent-workflow). The project owner reviewed the work during development.</span>

### Name tag editor

The editor opens when a player crouches and right-clicks the air with a vanilla name tag in either hand. A blank tag starts with an empty field. A written tag opens with its current name. **Save** writes the name at no level cost, and **Cancel** discards the edit. When a new name is saved on a stack, the editor separates one tag. If the inventory has no room for it, the stack stays intact.

![Edit Name Tag screen with Bramble entered above Save and Cancel](https://raw.githubusercontent.com/mahghuuuls/just-an-anvil/main/docs/images/writing-bramble.png)

### Item naming recipe

The recipe pairs one written tag with one item, in any order, in either the inventory's 2×2 grid or a crafting table. The output slot previews the new name. Taking the result consumes one tag and changes only the item's name, preserving its durability, enchantments, and saved mod data, including item qualities.

![Crafting preview of a damaged iron pickaxe named Bramble](https://raw.githubusercontent.com/mahghuuuls/just-an-anvil/main/docs/images/named-pickaxe.png)

*The output is named Bramble and still shows the pickaxe's original durability bar.*

### Anvil repairs

In the default **Repair All** mode, right-clicking a placed anvil opens **Repair Items**. Both repair actions restore eligible damaged gear to full durability without XP, materials, or wear on the anvil.

![Repair Items screen with a damaged pickaxe beside the iron and gold anvil buttons](https://raw.githubusercontent.com/mahghuuuls/just-an-anvil/main/docs/images/repair-items.png)

- **Repair One** (iron anvil) repairs the item in the slot and leaves it there for pickup.
- **Repair All** (gold anvil) repairs eligible items in the hotbar, main inventory, armor slots, offhand, and repair slot. It works even when the repair slot is empty. Gear inside backpacks or in extra modded equipment slots keeps its current durability.

Each button has a tooltip and turns gray when it has nothing eligible to repair.

### Pack settings and installation

Just an Anvil requires installation on the server and each client. The server controls the mode and repair exclusions. Setting `anvilMode` to `Decorative` disables the repair screen. Anvils still fall and work as crafting ingredients, and the name tag editor and naming recipe work in either mode.

The `repairBlacklist` setting starts empty and accepts one exact item registry ID per line. An entry of `minecraft:bow` excludes every vanilla bow from both repair actions. [Configuration and source](https://github.com/mahghuuuls/just-an-anvil#pack-configuration)
