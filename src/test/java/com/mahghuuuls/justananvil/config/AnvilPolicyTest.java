package com.mahghuuuls.justananvil.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AnvilPolicyTest {
    @Test
    void explicitDecorativeModeHasNoExclusions() {
        AnvilPolicy policy = AnvilPolicy.parse("Decorative", new String[0], key -> false, msg -> fail(msg));
        assertEquals(AnvilPolicy.Mode.DECORATIVE, policy.mode());
        assertTrue(policy.blacklist().isEmpty());
    }

    @Test
    void retainsExactRegisteredKeysIncludingSingleCharacterNamespace() {
        Set<ResourceLocation> known = new HashSet<>(Arrays.asList(
                new ResourceLocation("minecraft", "bow"), new ResourceLocation("a", "tool")));
        List<String> warnings = new ArrayList<>();
        AnvilPolicy policy = AnvilPolicy.parse("Repair All",
                new String[]{"minecraft:bow", "a:tool", "minecraft:bow", "bow", "minecraft:*", "missing:tool"},
                known::contains, warnings::add);
        assertEquals(AnvilPolicy.Mode.REPAIR_ALL, policy.mode());
        assertEquals(known, policy.blacklist());
        assertEquals(3, warnings.size());
        for (String invalid : Arrays.asList("bow", "minecraft:*", "missing:tool")) {
            assertTrue(warnings.stream().anyMatch(w -> w.contains("'" + invalid + "'")));
        }
        assertThrows(UnsupportedOperationException.class, () -> policy.blacklist().clear());
    }

    @Test
    void invalidModeFallsBackWithoutLosingValidExclusions() {
        List<String> warnings = new ArrayList<>();
        AnvilPolicy policy = AnvilPolicy.parse("invalid", new String[]{"minecraft:bow"}, key -> true, warnings::add);
        assertEquals(AnvilPolicy.Mode.DECORATIVE, policy.mode());
        assertTrue(policy.blacklist().contains(new ResourceLocation("minecraft:bow")));
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("invalid"));
    }
}
