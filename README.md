# pHomes — Sistema de Casas (Homes)

**Plugin pago.** O código aqui está disponível apenas para visualização. Não é fornecido `.jar`, nem arquivos de build (pom.xml, scripts, dependências). Não é permitido compilar, usar, redistribuir ou modificar este plugin sem adquirir a licença.

**Compre:** adicionando no discord

---

Versão 1.0.0 · Paper 1.21+ (testado em Paper 26.2 / Minecraft 1.21.11) · Java 21 · LuckPerms e EssentialsX opcionais.

Sistema de casas com painel gráfico, nomes escolhidos pelo chat, limites por rank, bônus individuais para a loja, teleporte com contagem e integração com EssentialsX. Todos os textos visíveis em português.

## Funcionalidades

- Painel de 54 slots com 3 páginas de 10 casas. As 3 páginas aparecem sempre para todos os jogadores; as casas ainda não desbloqueadas ficam vermelhas como “CASA BLOQUEADA”.
- Cores: ciano `#10FFF5` (criar), amarelo `#FFE510` (ações), verde `&a` (home pronta), vermelho `#FF1010` (deletar/bloqueado), cinza `&7` (descrições). Sem itálico.
- Criar home: clique na cama/corante vazia e digite o nome no chat. Também por `/sethome [nome]`. Digite `cancelar` para abortar.
- Deletar: clique no corante verde e confirme no painel. Também funciona com Shift+clique na cama.
- Renomear: clique direito na cama.
- Teleporte: contagem de 3s, 2s e 1s na action bar (acima da barra de XP), com som. O jogador precisa ficar parado: mover cancela com aviso vermelho `TELEPORTE CANCELADO!` e som de erro. Girar a câmera e comer são permitidos. No final: título, som e mensagem no chat com o nome da home.
- Cooldown de 3 segundos entre teleportes (configurável).
- Link clicável: mensagens de limite abrem a loja automaticamente (`http://`, `https://` e `www.`). O aviso “Are you sure you want to open this link?” é do cliente Minecraft, não do plugin.
- Glifos/unicode de resource pack: aceita caracteres literais ou escapes `\uE001` / `\U0001F600` no `config.yml`, preservados no nome e lore dos itens. Se o pacote usar um font próprio, defina `painel.fonte` (ex.: `meupack:icones`); vazio usa o font padrão.
- Aba-completo (TAB): para admin/OP sugere todos os subcomandos (`recarregar`, `importar`, `abrir`, `admin`, `adicionar`, `remover`, `resetar`, `ajuda`), nicks e números de 1 a 30. Para jogador normal sugere só as páginas.
- EssentialsX: importa casas ao entrar/iniciar e sincroniza criação, renomeação e deleção. Comandos nativos podem ser interceptados.

## Comandos

Comando único de gerenciamento: **`/homes`**. Os comandos antigos `/phomes` e `/homelimite` continuam funcionando como alias.

### Jogadores

| Comando | Alias | Uso |
|---|---|---|
| `/home` | `/casa` | Abre o painel |
| `/home <nome>` | — | Teleporta direto para a home |
| `/homes` | `/casalist` | Abre o painel; `/homes 2` abre a página 2 |
| `/sethome [nome]` | `/setcasa` | Cria home no local atual |
| `/delhome [nome]` | `/delcasa`, `/deletehome` | Deleta home; sem nome abre modo exclusão |

### Administração — `phomes.admin` (OP por padrão)

Todos como subcomandos de `/homes`:

| Comando | Uso |
|---|---|
| `/homes recarregar` | Recarrega o config |
| `/homes importar` | Importa casas do EssentialsX |
| `/homes abrir` | Abre o painel do próprio admin |
| `/homes admin <nick>` | Abre o painel de casas do jogador: criar e deletar homes dele |
| `/homes adicionar [jogador] <qtd>` | Adiciona casas extras (aceita jogador offline) |
| `/homes remover [jogador] <qtd>` | Remove casas extras |
| `/homes resetar <nick>` | Apaga todas as casas do jogador |
| `/homes resetar todos` | Apaga as casas de todos os jogadores que têm home |
| `/homelimite <jogador> <qtd>` | Alias da loja, funciona pelo console |
| `/home dar <nick> <qtd>` | Dá mais casas ao jogador, inclusive offline |

## Permissões

- `phomes.use` — padrão `true`; libera os comandos de jogador.
- `phomes.admin` — padrão `op`; administração, painel admin, bônus e `homelimite`.
- `group.<rank>` — define o limite do rank (exemplo: `group.VIP`).
- `phomes.limite.<n>` — limite direto de 1 a 30.

## Limites e bônus (loja)

Padrão: **3** casas. Ranks: **VIP 5 · MVP 8 · ELITE 12 · MVPPLUS 15**. Teto visual: **30 casas / 3 páginas** (`limites.maximo`).

O limite efetivo é sempre o **maior** valor entre rank e permissão de quantidade — uma permissão baixa nunca reduz o rank do jogador.

O bônus da loja é **acumulativo**: com 15 casas, `/homelimite {player} 1` resulta em 16 casas. O bônus é salvo por UUID em `plugins/pHomes/bonus.yml`, sobrevive a restart e funciona com o jogador offline (entra em vigor quando ele conectar).

Comando usado pela loja, executado pelo console:

```text
homelimite {client_identifier} 5
```

## Arquivos

- `config.yml` — textos, cores, materiais, limites e mensagens (sem comentários).
- `homes.yml` — casas salvas.
- `bonus.yml` — bônus por UUID (criado automaticamente).
- `plugin.yml` — comandos e permissões.

Placeholders: `%numero%`, `%nome%`, `%jogador%`, `%quantidade%`, `%limite%`, `%pagina%`, `%total%`, `%segundos%`.

## Licença

Este é um plugin **pago**. A publicação do código é apenas para visualização e avaliação. Não há jar nem build neste repositório. A compilação, o uso em servidor e a redistribuição exigem a compra da licença em dm
