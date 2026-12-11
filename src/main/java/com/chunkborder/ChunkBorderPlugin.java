package com.chunkborder;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * ChunkBorder: /c on mostra as bordas da chunk com partículas enviadas só para
 * o jogador que ativou; /c off para de enviar.
 *
 * As partículas são pacotes normais do Java. O Geyser traduz para o Bedrock,
 * então o mesmo código funciona para os dois tipos de jogador.
 */
public final class ChunkBorderPlugin extends JavaPlugin {

    private BorderManager manager;
    private Messages messages;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        messages = new Messages(this);
        manager = new BorderManager(this);
        manager.reload();

        PluginCommand command = getCommand("c");
        if (command == null) {
            getLogger().severe("Comando 'c' não encontrado no plugin.yml. Desativando o plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        ChunkBorderCommand handler = new ChunkBorderCommand(this, manager, messages);
        command.setExecutor(handler);
        command.setTabCompleter(handler);

        getServer().getPluginManager().registerEvents(manager, this);
        manager.start();
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.stop();
        }
    }

    /** Recarrega config.yml e reaplica as opções. */
    public void reloadAll() {
        reloadConfig();
        manager.reload();
    }
}
