# Destino Zero

Jogo Android endless de nave: desvie dos asteroides, colete orbs e sobreviva o máximo possível.
Feito em Java com layouts XML, desenhado com `Canvas` numa View customizada.

Autor: Sebastian — Trabalho Final de Desenvolvimento de Aplicações Mobile.

## Como jogar

- Toque na metade esquerda ou direita da tela para mover a nave entre as 3 faixas.
- Desvie dos asteroides: são 3 vidas, e cada batida deixa a nave invulnerável por 1,5 s.
- Colete orbs para ganhar +50 pontos.
- O nível sobe a cada 15 s, até o 10: asteroides mais rápidos, mais frequentes e às vezes em dupla.
- Pontuação: 10 × nível por segundo sobrevivido + 50 por orb.
- A partida termina ao perder as 3 vidas, com a pontuação e a duração num diálogo.
- O botão Voltar pausa o jogo; "Desistir" volta ao menu sem registrar a partida.

## Funcionalidades

- Tela inicial com apelido e recorde salvo em SharedPreferences.
- HUD em tempo real (pontos, tempo, nível, vidas) e feedback visual de batida, orb e nível.
- AlertDialogs de fim de partida ("Jogar novamente" / "Menu") e de pausa ("Continuar" / "Desistir").
- POST da partida e GET do histórico no WebService, em JSON.
- Histórico com RecyclerView: 10 recentes, top 10, destaque do top 3 e estados de vazio e erro.
- Funciona sem internet: o recorde fica no aparelho e falhas de rede viram mensagem.
- Extras: fundo espacial animado, sons e música com liga/desliga, ícone próprio.

## Integração com o WebService

| Item | Valor |
| --- | --- |
| Endpoint (WebService do professor) | `https://ferdinandizdoom.com/trabalho_final/api/jogadas.php` |
| Grupo | `destino-zero` (enviado em todo POST e GET) |

**POST:** enviado no fim de cada partida, logo depois de salvar o recorde no aparelho; nunca na
desistência. Exemplo real: corpo enviado no teste de contrato de 07/12/2026, no grupo de teste
`destino-zero-teste`. O app envia os mesmos campos, com o grupo `destino-zero`.

```json
{
  "jogador": "teste-contrato",
  "grupo": "destino-zero-teste",
  "pontuacao": 1340,
  "duracao": 87,
  "data": "2026-12-06",
  "novoRecorde": true
}
```

Resposta real (`201 Created`):

```json
{"sucesso":true,"mensagem":"Partida cadastrada.","id":72}
```

**GET:** feito ao abrir o histórico.

```
GET jogadas.php?grupo=destino-zero&limite=200
```

Resposta real (`200 OK`) de `GET jogadas.php?grupo=destino-zero&limite=2`, consultado em 07/12/2026
depois de partidas jogadas no app (as 2 mais recentes do grupo):

```json
{
  "sucesso": true,
  "jogadas": [
    {"id": 77, "jogador": "Piloto2", "grupo": "destino-zero", "data": "2026-12-08", "pontuacao": 1610, "duracao": 49},
    {"id": 76, "jogador": "Piloto", "grupo": "destino-zero", "data": "2026-12-08", "pontuacao": 470, "duracao": 16}
  ]
}
```

Como o app monta as listas a partir desse único GET:

- **Recentes:** ordenadas por `id` decrescente, 10 primeiras.
- **Top 10:** `pontuacao` decrescente (empate: menor `duracao`, depois menor `id`), 10 primeiras.

Observações:

- **Logcat:** as chamadas e o JSON aparecem com a tag `HTTP` (`adb logcat -s HTTP`).
- **Sem internet:** o recorde já está salvo; o POST mostra um aviso e o histórico mostra erro com "Tentar novamente".
- **Limitações do servidor:** `novoRecorde` é enviado, mas não é salvo; `data` não tem hora, por isso a recência usa o `id`.

## Estrutura do projeto

```
com.sebastian.destinozero
├── ui/     telas: menu, partida e histórico (Activities, adapter e ordenação das listas)
├── game/   jogo: GameView, mundo, entidades, configuração, fundo e sons
├── data/   SharedPreferences, Retrofit, modelos e MatchRepository
└── util/   datas e formatação de duração
```

## Como executar

1. Abrir a pasta do projeto no Android Studio e esperar a sincronização do Gradle.
2. Rodar o app (**Run 'app'**) num emulador ou aparelho com Android 9 ou superior.
   O jogo funciona offline; o envio e o histórico precisam de internet.

APK de debug: `gradlew.bat assembleDebug` gera `app/build/outputs/apk/debug/app-debug.apk`.

Testes unitários: `gradlew.bat test`.

Tecnologias: Java, layouts XML, Canvas, SharedPreferences, RecyclerView, Retrofit + Gson.
Os scripts do Gradle usam o Kotlin DSL (`.kts`), o padrão do Android Studio; todo o código do app
é Java (nenhum arquivo `.kt`).

## Créditos

- Autor: Sebastian.
- WebService do professor: https://ferdinandizdoom.com/trabalho_final
- Imagens (fundo, nave, asteroide, orb, troféu e ícone do app) geradas com Google Gemini.
- Ícones de som (`ic_som_ligado`, `ic_som_desligado`): Material Icons (Google), Apache License 2.0.

Sons do Pixabay:

| Arquivo (`app/src/main/res/raw/`) | Uso no jogo | Som no Pixabay |
| --- | --- | --- |
| `musica_jogo.ogg` | Música de fundo em loop durante a partida | [Musical Ambient Pads Loop 01](https://pixabay.com/sound-effects/musical-ambient-pads-loop-01-427398/) |
| `sfx_orb.mp3` | Coleta de orb | [Retro Video Game Coin Collect](https://pixabay.com/sound-effects/technology-retro-video-game-coin-collect-508731/) |
| `sfx_batida.mp3` | Colisão com asteroide | [Heavy Boulder Thud](https://pixabay.com/sound-effects/film-special-effects-heavy-boulder-thud-515257/) |
| `sfx_nivel.mp3` | Subida de nível | [Level Up 03](https://pixabay.com/sound-effects/film-special-effects-level-up-03-199576/) |
| `sfx_game_over.mp3` | Fim da partida | [Game Over Arcade](https://pixabay.com/sound-effects/film-special-effects-game-over-arcade-6435/) |
