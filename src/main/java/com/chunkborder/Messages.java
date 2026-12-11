package com.chunkborder;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

/** Lê as mensagens do config.yml (seção "messages") e envia com cores &. */
final class Messages {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    private final ChunkBorderPlugin plugin;

    Messages(ChunkBorderPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * @param replacements pares chave, valor. Ex.: "{x}", "3", "{z}", "-2"
     */
    Component get(String key, String... replacements) {
        FileConfiguration config = plugin.getConfig();
        String prefix = config.getString("messages.prefix", "");
        String text = config.getString("messages." + key, "&cMensagem ausente no config.yml: " + key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return SERIALIZER.deserialize(prefix + text);
    }

    void send(CommandSender to, String key, String... replacements) {
        to.sendMessage(get(key, replacements));
    }
}
