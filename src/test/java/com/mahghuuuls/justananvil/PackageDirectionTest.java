package com.mahghuuuls.justananvil;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PackageDirectionTest {
    @Test
    void commonSourcesStaySideSafeAndPoliciesDoNotDependOnAdapters() throws Exception {
        Path root = Paths.get("src/main/java/com/mahghuuuls/justananvil");
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : (Iterable<Path>) paths.filter(p -> p.toString().endsWith(".java"))::iterator) {
                String folder = root.relativize(path).getName(0).toString();
                if (folder.equals("client")) continue;
                String source = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
                // A sided-proxy annotation names the client implementation without loading its class.
                String references = source.replace("clientSide=\"com.mahghuuuls.justananvil.client.ClientWindows\"", "");
                assertFalse(references.contains("net.minecraft.client.") || references.contains("justananvil.client."),
                        path.toString());
                if (folder.equals("interaction")) {
                    assertFalse(source.contains("justananvil.network."), path.toString());
                }
                if (folder.equals("repair") || folder.equals("config") || folder.equals("naming")) {
                    for (String downstream : new String[]{"interaction.", "network.", "JustAnAnvilMod"}) {
                        assertFalse(source.contains("justananvil." + downstream), path.toString());
                    }
                }
            }
        }
    }
}
