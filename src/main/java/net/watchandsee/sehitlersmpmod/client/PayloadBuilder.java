package net.watchandsee.sehitlersmpmod.client;

import net.minecraft.client.Minecraft;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Builds the payload that is sent to the Sehitler SMP server.
 *
 * Format (UTF-8, no length prefix):
 *   MODS:mod1\nmod2|PACKS:pack1\npack2
 */
public final class PayloadBuilder {
    private PayloadBuilder() {
    }

    public static String build(Minecraft client) {
        return "MODS:" + list(new File(client.gameDirectory, "mods"), ".jar")
                + "|PACKS:" + list(new File(client.gameDirectory, "resourcepacks"), null);
    }

    private static String list(File directory, String extension) {
        String[] entries = directory.list();
        if (entries == null) {
            return "";
        }

        List<String> names = new ArrayList<>();
        for (String entry : entries) {
            if (entry == null || entry.isEmpty() || entry.startsWith(".")) {
                continue;
            }
            if (extension != null && !entry.toLowerCase(Locale.ROOT).endsWith(extension)) {
                continue;
            }
            // The protocol uses '|' and newlines as separators, so keep names safe.
            names.add(entry.replace('\n', ' ')
                    .replace('\r', ' ')
                    .replace('|', ' ')
                    .replace(',', ' '));
        }

        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return String.join("\n", names);
    }
}
