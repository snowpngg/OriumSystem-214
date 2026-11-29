# ❄ OriumSystem 2.0

Painel administrativo **100% por menus** para **Paper 1.21.11** (Java 21), com identidade azul-claro.
Digite **`/orium`** e controle tudo com cliques.

## ✨ Sistemas
| Menu | O que controla |
|---|---|
| **NPCs** | 15 permissões por NPC: congelar, PvP, voz, invulnerável, invisível, clicável, **quebrar/colocar blocos**, usar blocos, dropar/pegar itens, chat, comandos, fome, alvo de mobs |
| **Jogadores** | ir até, trazer, curar, congelar, tornar NPC, expulsar, limpar inventário |
| **KillKick** | liga/desliga, anúncio de eliminações, atraso do kick, últimas eliminações |
| **Regras do Mundo** | quebrar/colocar blocos, PvP, dropar/pegar itens, fome, queda, spawn de mobs, explosões, fogo, clima e **congelar todos** |
| **Chat** | travar, modo lento (3/5/10/30/60s), limpar |
| **Anúncios** | mensagens automáticas (editar em `config.yml`), intervalo e envio imediato |
| **Manutenção** | só entra quem tem `orium.maintenance.bypass` |
| **Entrada/Saída** | mensagens personalizadas (NPCs ficam silenciosos) |

> O **CombatLog foi removido** nesta versão.

## 🔐 Permissões
`orium.admin` (painel) · `orium.bypass` (ignora regras do mundo) · `orium.chat.bypass` · `orium.maintenance.bypass` · `orium.killkick.bypass`

## 📦 Instalação
1. Suba o projeto no GitHub → **Actions** → baixe `OriumSystem.jar` (ou `mvn clean package`).
2. Coloque em `plugins/` e reinicie. Dependências opcionais: PlaceholderAPI, Simple Voice Chat.

## ⌨️ Comandos (atalhos / console)
`/orium` abre o menu · `/orium npc add|remove|list <jogador>` · `/orium npc set <jogador> <permissão> on|off` · `/orium killkick on|off|status|log` · `/orium maintenance on|off` · `/orium chat lock|unlock|clear` · `/orium reload`

## 🧩 Placeholders
`%orium_npc_status%` `%orium_npc_count%` `%orium_killkick_status%` `%orium_killkick_eliminated%` `%orium_player_frozen%` `%orium_player_pvp%` `%orium_player_voicechat%`
`%orium_maintenance%` `%orium_chat_locked%` `%orium_chat_slow%` `%orium_frozen_count%` `%orium_rule_<regra>%` (break, place, pvp, drop, pickup, hunger, fall, mobs, explosions, fire, weather) `%orium_npcflag_<permissão>%`

## 📁 Arquivos
`config.yml` · `messages.yml` · `npc.yml` · `killkick.yml` · `data.yml` (automático — o que você muda pelo menu fica aqui)
