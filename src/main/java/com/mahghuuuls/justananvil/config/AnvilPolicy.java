package com.mahghuuuls.justananvil.config;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.util.ResourceLocation;

public final class AnvilPolicy {
    public enum Mode {
        DECORATIVE, REPAIR_ALL
    }

    private static final Pattern ITEM_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
    private final Mode mode;
    private final Set<ResourceLocation> blacklist;

    private AnvilPolicy(Mode mode, Set<ResourceLocation> blacklist) {
        this.mode = mode;
        this.blacklist = Collections.unmodifiableSet(blacklist);
    }

    public static AnvilPolicy parse(String modeText, String[] entries, Predicate<ResourceLocation> registered,
                                    Consumer<String> warn) {
        Mode mode = Mode.DECORATIVE;
        if ("Repair All".equalsIgnoreCase(modeText.trim())) {
            mode = Mode.REPAIR_ALL;
        } else if (!"Decorative".equalsIgnoreCase(modeText.trim())) {
            warn.accept("Unknown anvil mode '" + modeText + "'. Using Decorative.");
        }
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        for (String entry : entries) {
            String id = entry.trim();
            if (!ITEM_ID.matcher(id).matches()) {
                warn.accept("Invalid repair blacklist ID '" + entry + "'. Ignoring this entry.");
                continue;
            }
            int separator = id.indexOf(':');
            ResourceLocation key = new ResourceLocation(id.substring(0, separator), id.substring(separator + 1));
            if (registered.test(key)) {
                ids.add(key);
            } else {
                warn.accept("Unknown repair blacklist ID '" + id + "'. Ignoring this entry.");
            }
        }
        return new AnvilPolicy(mode, ids);
    }

    public Mode mode() {
        return mode;
    }

    public Set<ResourceLocation> blacklist() {
        return blacklist;
    }
}
