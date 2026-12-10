package phomes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Teleporte {

    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Pendente> PENDENTES = new HashMap<>();

    private Teleporte() {
    }

    private static final class Pendente {
        private final List<BukkitTask> tarefas = new ArrayList<>();
    }

    public static void para(PHomes plugin, Player jogador, Home casa) {
        Configuracao config = plugin.getConfiguracao();
        if (casa.getLocal() == null || casa.getLocal().getWorld() == null) {
            config.enviar(jogador, "mundo-invalido");
            Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
            return;
        }
        UUID uuid = jogador.getUniqueId();
        Long expiracao = COOLDOWNS.get(uuid);
        long agora = System.currentTimeMillis();
        if (expiracao != null && expiracao > agora) {
            int segundos = (int) Math.ceil((expiracao - agora) / 1000.0);
            config.enviar(jogador, "cooldown", "%segundos%", String.valueOf(segundos));
            Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
            return;
        }
        int segundosCooldown = config.cooldownTeleporte();
        if (segundosCooldown > 0) {
            COOLDOWNS.put(uuid, agora + segundosCooldown * 1000L);
        }
        jogador.closeInventory();

        cancelar(uuid);
        Pendente pendente = new Pendente();
        PENDENTES.put(uuid, pendente);

        Runnable tarefa = () -> {
            if (PENDENTES.get(uuid) != pendente) {
                return;
            }
            PENDENTES.remove(uuid);
            if (!jogador.isOnline()) {
                return;
            }
            jogador.teleport(casa.getLocal());
            if (config.somTeleporte()) {
                Texto.som(jogador, Sound.ENTITY_ENDERMAN_TELEPORT, 0.6F, 1.2F);
            }
            if (config.tituloTeleporte()) {
                Texto.titulo(jogador, "&a" + casa.getNome(), "&7Bem-vindo de volta");
            }
            config.enviar(jogador, "teleportado", "%nome%", casa.getNome());
        };

        List<String> contagem = config.contagemTeleporte();
        if (contagem.isEmpty()) {
            tarefa.run();
            return;
        }
        for (int i = 0; i < contagem.size(); i++) {
            final int indice = i;
            String numero = contagem.get(i);
            long delay = indice * 20L;
            BukkitTask tarefaContagem = Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!jogador.isOnline() || PENDENTES.get(uuid) != pendente) {
                    return;
                }
                String template = config.texto("mensagens.teleportando");
                String mensagem = template.contains("%numero%")
                        ? config.texto("mensagens.teleportando", "%numero%", numero)
                        : template + " &f" + numero + "s";
                jogador.sendActionBar(Texto.semItalico(Texto.cor(mensagem)));
                if (config.somContagem()) {
                    Texto.som(jogador, Sound.BLOCK_NOTE_BLOCK_PLING, 0.5F, 1.2F + indice * 0.1F);
                }
            }, delay);
            pendente.tarefas.add(tarefaContagem);
        }
        pendente.tarefas.add(Bukkit.getScheduler().runTaskLater(plugin, tarefa, contagem.size() * 20L));
    }

    public static void cancelar(UUID uuid) {
        Pendente pendente = PENDENTES.remove(uuid);
        if (pendente == null) {
            return;
        }
        for (BukkitTask tarefa : pendente.tarefas) {
            if (tarefa != null) {
                tarefa.cancel();
            }
        }
    }

    public static void cancelarPorMovimento(PlayerMoveEvent evento, PHomes plugin) {
        Player jogador = evento.getPlayer();
        Pendente pendente = PENDENTES.get(jogador.getUniqueId());
        if (pendente == null || evento.getTo() == null) {
            return;
        }
        Location de = evento.getFrom();
        Location para = evento.getTo();

        if (Math.abs(de.getX() - para.getX()) < 0.05
                && Math.abs(de.getY() - para.getY()) < 0.05
                && Math.abs(de.getZ() - para.getZ()) < 0.05) {
            return;
        }
        cancelar(jogador.getUniqueId());
        if (!jogador.isOnline()) {
            return;
        }
        String mensagem = plugin.getConfiguracao().texto("mensagens.teleporte-cancelado");
        jogador.sendActionBar(Texto.semItalico(Texto.cor(mensagem)));
        Texto.som(jogador, Sound.ENTITY_VILLAGER_NO, 0.6F, 1.0F);
    }
}

