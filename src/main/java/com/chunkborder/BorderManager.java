package com.chunkborder;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda quem está com as bordas ligadas e, a cada tick configurado, envia as
 * partículas SÓ para esses jogadores (Player#spawnParticle é por jogador, ou
 * seja, ninguém mais vê nada).
 *
 * Tudo roda na thread principal do servidor.
 */
public final class BorderManager implements Listener {

    /** Posição de uma chunk (coordenadas de chunk, não de bloco). */
    public record ChunkPos(int x, int z) {
    }

    private record Target(UUID world, int chunkX, int chunkZ) {
    }

    private final ChunkBorderPlugin plugin;
    private final Map<UUID, Target> active = new HashMap<>();
    private BukkitTask task;

    private Particle particle = Particle.HAPPY_VILLAGER;
    private Particle.DustOptions dust;
    private int intervalTicks = 10;
    private int verticalRange = 6;
    private int verticalStep = 3;
    private double maxDistance = 20.0;
    private boolean followPlayer = false;
    private boolean onlyBedrock = false;

    BorderManager(ChunkBorderPlugin plugin) {
        this.plugin = plugin;
    }

    // ------------------------------------------------------------------
    // API usada pelo comando
    // ------------------------------------------------------------------

    /** Liga as bordas na chunk onde o jogador está agora. */
    public ChunkPos enable(Player player) {
        Location loc = player.getLocation();
        int chunkX = loc.getBlockX() >> 4;
        int chunkZ = loc.getBlockZ() >> 4;
        active.put(player.getUniqueId(), new Target(player.getWorld().getUID(), chunkX, chunkZ));
        return new ChunkPos(chunkX, chunkZ);
    }

    /** Desliga as bordas. Retorna false se o jogador não estava com elas ligadas. */
    public boolean disable(Player player) {
        return active.remove(player.getUniqueId()) != null;
    }

    public boolean isActive(Player player) {
        return active.containsKey(player.getUniqueId());
    }

    public boolean isOnlyBedrock() {
        return onlyBedrock;
    }

    /**
     * Jogadores do Bedrock entram pelo Floodgate com UUID do tipo
     * 00000000-0000-0000-xxxx-xxxxxxxxxxxx, ou seja, os 64 bits mais
     * significativos são zero. Não precisa da API do Floodgate.
     */
    public static boolean isBedrock(Player player) {
        return player.getUniqueId().getMostSignificantBits() == 0L;
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    void start() {
        cancelTask();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, intervalTicks, intervalTicks);
    }

    void stop() {
        cancelTask();
        active.clear();
    }

    private void cancelTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    /** Lê o config.yml. Se o intervalo mudou, reinicia a tarefa. */
    void reload() {
        FileConfiguration config = plugin.getConfig();
        intervalTicks = Math.max(1, config.getInt("interval-ticks", 10));
        verticalRange = Math.max(0, config.getInt("vertical-range", 6));
        verticalStep = Math.max(1, config.getInt("vertical-step", 3));
        maxDistance = Math.max(4.0, config.getDouble("max-distance", 20.0));
        followPlayer = config.getBoolean("follow-player", false);
        onlyBedrock = config.getBoolean("only-bedrock", false);
        resolveParticle(config);
        if (task != null) {
            start();
        }
    }

    private void resolveParticle(FileConfiguration config) {
        String name = config.getString("particle", "HAPPY_VILLAGER").trim().toUpperCase(Locale.ROOT);
        Particle chosen;
        try {
            chosen = Particle.valueOf(name);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Partícula '" + name + "' não existe. Usando HAPPY_VILLAGER.");
            chosen = Particle.HAPPY_VILLAGER;
        }

        dust = null;
        Class<?> dataType = chosen.getDataType();
        if (dataType == Particle.DustOptions.class) {
            Color color = parseColor(config.getString("dust-color", "#00FF55"));
            float size = (float) config.getDouble("dust-size", 1.5);
            dust = new Particle.DustOptions(color, size);
        } else if (dataType != Void.class) {
            plugin.getLogger().warning("Partícula '" + name
                    + "' precisa de dados extras e não é suportada aqui. Usando HAPPY_VILLAGER.");
            chosen = Particle.HAPPY_VILLAGER;
        }
        particle = chosen;
    }

    private static Color parseColor(String hex) {
        try {
            String clean = hex.startsWith("#") ? hex.substring(1) : hex;
            return Color.fromRGB(Integer.parseInt(clean, 16) & 0xFFFFFF);
        } catch (NumberFormatException ex) {
            return Color.LIME;
        }
    }

    // ------------------------------------------------------------------
    // Desenho
    // ------------------------------------------------------------------

    private void tick() {
        if (active.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Target>> it = active.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Target> entry = it.next();
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !player.isOnline()) {
                it.remove();
                continue;
            }

            Location loc = player.getLocation();
            Target target = entry.getValue();
            if (followPlayer) {
                target = new Target(player.getWorld().getUID(), loc.getBlockX() >> 4, loc.getBlockZ() >> 4);
                entry.setValue(target);
            }
            // Se o jogador foi para outro mundo, espera ele voltar (ou /c off).
            if (!target.world().equals(player.getWorld().getUID())) {
                continue;
            }
            draw(player, loc, target);
        }
    }

    /**
     * Desenha os blocos de borda da chunk (o anel de 60 colunas na beirada).
     * Os 4 cantos têm linha contínua; nas demais colunas há um anel a cada
     * "vertical-step" blocos de altura.
     */
    private void draw(Player player, Location loc, Target target) {
        World world = player.getWorld();
        int minX = target.chunkX() << 4;
        int minZ = target.chunkZ() << 4;
        int maxX = minX + 15;
        int maxZ = minZ + 15;

        int baseY = loc.getBlockY();
        int yMin = Math.max(world.getMinHeight(), baseY - verticalRange);
        int yMax = Math.min(world.getMaxHeight() - 1, baseY + verticalRange);
        double maxDistSq = maxDistance * maxDistance;

        for (int x = minX; x <= maxX; x++) {
            boolean edgeX = x == minX || x == maxX;
            for (int z = minZ; z <= maxZ; z++) {
                boolean edgeZ = z == minZ || z == maxZ;
                if (!edgeX && !edgeZ) {
                    continue; // bloco do miolo da chunk
                }
                double dx = x + 0.5 - loc.getX();
                double dz = z + 0.5 - loc.getZ();
                if (dx * dx + dz * dz > maxDistSq) {
                    continue;
                }
                boolean corner = edgeX && edgeZ;
                for (int y = yMin; y <= yMax; y++) {
                    if (!corner && Math.floorMod(y, verticalStep) != 0) {
                        continue;
                    }
                    spawn(player, x + 0.5, y + 0.5, z + 0.5);
                }
            }
        }
    }

    private void spawn(Player player, double x, double y, double z) {
        if (dust != null) {
            player.spawnParticle(particle, x, y, z, 1, 0.0, 0.0, 0.0, 0.0, dust);
        } else {
            player.spawnParticle(particle, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        active.remove(event.getPlayer().getUniqueId());
    }
}
