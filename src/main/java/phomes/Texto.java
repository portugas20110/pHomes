package phomes;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Texto {

    private static final LegacyComponentSerializer SERIALIZADOR = LegacyComponentSerializer.builder()
            .character('§')
            .hexCharacter('#')
            .hexColors()
            .build();

    private static final Pattern URL = Pattern.compile(
            "(?:https?://|www\\.)\\S+", Pattern.CASE_INSENSITIVE);
    private static final Pattern URL_CLICAVEL = Pattern.compile(
            "(?:https?://|www\\.)\\S*[^\\s.,;:!?)\\]}]", Pattern.CASE_INSENSITIVE);
    private static final char AMPERSAND_PROTEGIDO = '\u0001';
    private static final Pattern ESCAPE_UNICODE = Pattern.compile("\\\\u([0-9A-Fa-f]{4})|\\\\U([0-9A-Fa-f]{8})");

    private Texto() {
    }

    public static Component cor(String texto) {
        if (texto == null) {
            return Component.empty();
        }
        String comHex = unicode(texto).replaceAll("&#([0-9A-Fa-f]{6})", "§#$1");
        String protegido = protegerUrls(comHex);
        String traduzido = ChatColor.translateAlternateColorCodes('&', protegido);
        return SERIALIZADOR.deserialize(manterNegrito(restaurarUrls(traduzido)));
    }

    public static String unicode(String texto) {
        if (texto == null || texto.indexOf('\\') < 0) {
            return texto;
        }
        Matcher matcher = ESCAPE_UNICODE.matcher(texto);
        StringBuilder saida = new StringBuilder(texto.length());
        while (matcher.find()) {
            String hex = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            try {
                String glifo = new String(Character.toChars(Integer.parseInt(hex, 16)));
                matcher.appendReplacement(saida, Matcher.quoteReplacement(glifo));
            } catch (IllegalArgumentException erro) {
                matcher.appendReplacement(saida, Matcher.quoteReplacement(matcher.group()));
            }
        }
        matcher.appendTail(saida);
        return saida.toString();
    }

    public static Component fonte(Component componente, String nome) {
        if (nome == null || nome.isEmpty()) {
            return componente;
        }
        try {
            return componente.font(Key.key(nome));
        } catch (RuntimeException erro) {
            return componente;
        }
    }

    public static String protegerUrls(String texto) {
        if (texto == null) {
            return null;
        }
        Matcher matcher = URL.matcher(texto);
        StringBuilder resultado = new StringBuilder(texto.length());
        int ultimo = 0;
        boolean encontrou = false;
        while (matcher.find()) {
            encontrou = true;
            resultado.append(texto, ultimo, matcher.start());
            resultado.append(matcher.group().replace('&', AMPERSAND_PROTEGIDO));
            ultimo = matcher.end();
        }
        if (!encontrou) {
            return texto;
        }
        resultado.append(texto.substring(ultimo));
        return resultado.toString();
    }

    public static String restaurarUrls(String texto) {
        return texto == null ? null : texto.replace(AMPERSAND_PROTEGIDO, '&');
    }

    public static Component links(Component componente) {
        if (componente == null) {
            return Component.empty();
        }
        try {
            return componente.replaceText(TextReplacementConfig.builder()
                    .match(URL_CLICAVEL)
                    .replacement((resultado, construtor) -> {
                        String link = resultado.group();
                        String destino = destinoLink(link);
                        if (destino == null) {
                            return construtor.content(link);
                        }
                        try {
                            return construtor
                                    .content(link)
                                    .clickEvent(ClickEvent.openUrl(destino))
                                    .hoverEvent(HoverEvent.showText(semItalico(cor("&7Clique para abrir o link"))));
                        } catch (RuntimeException | LinkageError erro) {
                            Logger.getLogger("pHomes").log(Level.WARNING,
                                    "Falha ao criar link clicavel para " + destino, erro);
                            return construtor.content(link);
                        }
                    })
                    .build());
        } catch (RuntimeException | LinkageError erro) {
            Logger.getLogger("pHomes").log(Level.WARNING,
                    "Falha ao processar links na mensagem", erro);
            return componente;
        }
    }

    private static String destinoLink(String link) {
        String destino = link.regionMatches(true, 0, "www.", 0, 4)
                ? "https://" + link
                : link;

        destino = destino.replaceAll("§#[0-9A-Fa-f]{6}", "")
                .replaceAll("§[0-9A-FK-ORa-fk-or]", "");
        try {
            new URI(destino);
            return destino;
        } catch (URISyntaxException erro) {
            Logger.getLogger("pHomes").log(Level.WARNING,
                    "Link invalido, enviando mensagem sem clique: " + destino, erro);
            return null;
        }
    }

    public static Component semItalico(Component componente) {
        return componente.decoration(TextDecoration.ITALIC, false);
    }

    private static String manterNegrito(String texto) {
        StringBuilder resultado = new StringBuilder(texto.length() + 16);
        boolean negrito = false;
        for (int i = 0; i < texto.length(); i++) {
            char atual = texto.charAt(i);
            if (atual != '§' || i + 1 >= texto.length()) {
                resultado.append(atual);
                continue;
            }
            char codigo = Character.toLowerCase(texto.charAt(i + 1));
            if (codigo == 'l') {
                negrito = true;
            } else if (codigo == 'r') {
                negrito = false;
            }
            resultado.append(atual).append(texto.charAt(i + 1));
            if (codigo == 'x') {
                int fim = Math.min(texto.length(), i + 14);
                resultado.append(texto, i + 2, fim);
                if (negrito) {
                    resultado.append('§').append('l');
                }
                i = fim - 1;
                continue;
            }
            if (negrito && ehCor(codigo)) {
                resultado.append('§').append('l');
            }
            i++;
        }
        return resultado.toString();
    }

    private static boolean ehCor(char codigo) {
        return (codigo >= '0' && codigo <= '9') || (codigo >= 'a' && codigo <= 'f');
    }

    public static String substituir(String texto, String... pares) {
        String resultado = texto == null ? "" : texto;
        if (pares != null) {
            for (int i = 0; i + 1 < pares.length; i += 2) {
                resultado = resultado.replace(pares[i], pares[i + 1] == null ? "" : pares[i + 1]);
            }
        }
        return resultado;
    }

    public static void som(Player jogador, Sound som, float volume, float altura) {
        if (jogador != null && jogador.isOnline()) {
            jogador.playSound(jogador.getLocation(), som, volume, altura);
        }
    }

    public static void titulo(Player jogador, String titulo, String subtitulo) {
        jogador.showTitle(Title.title(cor(titulo), cor(subtitulo), Title.Times.times(
                Duration.ofMillis(250L), Duration.ofMillis(2200L), Duration.ofMillis(500L))));
    }
}

