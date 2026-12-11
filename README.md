## ChunkBorderBedrockView
 
Plugin para servidores Minecraft que mostra as **bordas da chunk** com partículas, enviadas só para o jogador que ativou. Foi pensado para servidores com **Geyser + Floodgate**, para que jogadores do Bedrock (que não têm o atalho `F3 + G` do Java) também consigam ver os limites das chunks.
 
## Avisos importantes
 
- **Feito com auxílio de IA.** Este plugin foi escrito com a ajuda de uma IA (Claude, da Anthropic).
- **Uso pessoal, entre amigos.** Ele foi feito para um servidor pessoal, com poucos jogadores conhecidos. Por isso **não foram consideradas otimização nem segurança** em profundidade. Não use como está em um servidor grande ou público sem revisar o código.
- **Sem garantia.** Use por sua conta e risco.
- **Ainda não foi testado num servidor real.** O código foi conferido por compilação contra uma simulação da API e por um teste de lógica das bordas. A primeira execução no Paper de verdade é por sua conta.
 
## Livre para usar, fazer fork ou reescrever
 
Este repositório é livre. Quem quiser pode fazer fork, copiar, modificar, reescrever do zero ou usar como base para outro plugin, sem precisar pedir. Não há arquivo de licença; se você for republicar e quiser deixar isso formal, adicione uma licença de sua escolha (por exemplo MIT ou Unlicense).
 
## O que o plugin faz
 
1. O jogador digita `/c on`.
2. O plugin identifica em qual chunk ele está.
3. O plugin envia partículas **só para esse jogador**, nos blocos da beirada da chunk: os 4 cantos formam linhas contínuas e as demais bordas têm anéis horizontais a cada poucos blocos de altura, perto do jogador.
4. As partículas continuam sendo reenviadas até o jogador digitar `/c off` (ou sair do servidor).
5. No `/c off` o plugin para de enviar. As partículas vivem cerca de 1 segundo no cliente e somem sozinhas.
 
As partículas são as normais do Java. O **Geyser converte** para a partícula equivalente do Bedrock. Nenhum outro jogador vê as partículas de quem ativou.
 
### Comandos
 
| Comando | O que faz |
|---|---|
| `/c on` | Liga as bordas da chunk onde você está (digitar de novo move para a chunk atual) |
| `/c off` | Desliga |
| `/c toggle` | Alterna entre ligado e desligado |
| `/c reload` | Recarrega o `config.yml` (precisa da permissão `chunkborder.admin`) |
 
Aliases: `/chunkborder` e `/bordas` (úteis se outro plugin já usa o `/c`).
 
### Permissões
 
| Permissão | Padrão | Para que serve |
|---|---|---|
| `chunkborder.use` | todos | Usar `/c on`, `/c off` e `/c toggle` |
| `chunkborder.admin` | operadores | Usar `/c reload` |
 
## Versões suportadas
 
| Item | Suporte |
|---|---|
| Servidor | **Paper 26.3** |
| Java | **25** (exigência do Paper 26.x) |
| Geyser / Floodgate | Qualquer versão compatível com o Paper 26.3. O plugin não depende da API deles |
| Spigot / Bukkit puro | **Não suportado.** As mensagens usam a API Adventure, que vem com o Paper |
| Folia | Não testado e provavelmente incompatível (usa o agendador do Bukkit) |
| Versões do Paper anteriores à 26.3 | Não carregam: o `plugin.yml` declara `api-version: '26.3'` |
| Paper mais novo que 26.3 | Deve carregar, mas não foi testado |
 
Os jogadores do Bedrock são reconhecidos pelo UUID gerado pelo Floodgate, então o `only-bedrock` precisa do Floodgate instalado.
 
## Estrutura do projeto
 
```
ChunkBorder/
├── pom.xml
├── README.md
├── .gitignore
└── src/main/
    ├── java/com/chunkborder/
    │   ├── ChunkBorderPlugin.java
    │   ├── ChunkBorderCommand.java
    │   ├── BorderManager.java
    │   └── Messages.java
    └── resources/
        ├── plugin.yml
        └── config.yml
```
 
| Arquivo | Função |
|---|---|
| `pom.xml` | Configuração do Maven: dependência do `paper-api` 26.3 (só para compilar), Java 25 e nome do jar final (`ChunkBorder.jar`) |
| `.gitignore` | Ignora a pasta `target/` gerada pela compilação |
| `src/main/resources/plugin.yml` | Descreve o plugin para o servidor: nome, classe principal, versão da API, o comando `/c` com seus aliases e as permissões |
| `src/main/resources/config.yml` | Configurações e mensagens editáveis (copiado para `plugins/ChunkBorder/` na primeira execução) |
| `.../ChunkBorderPlugin.java` | Classe principal: carrega o config, registra o comando e o evento de saída e inicia/para a tarefa de partículas |
| `.../ChunkBorderCommand.java` | Trata `/c on`, `off`, `toggle` e `reload`, confere permissões, e completa os subcomandos com Tab |
| `.../BorderManager.java` | Núcleo do plugin: guarda quem está com as bordas ligadas, calcula os blocos de borda da chunk e envia as partículas só para cada jogador. Também detecta jogador Bedrock |
| `.../Messages.java` | Lê as mensagens do `config.yml`, troca os marcadores (`{x}`, `{z}`...) e aplica as cores com `&` |
 
## Configuração (`config.yml`)
 
| Opção | Padrão | O que faz |
|---|---|---|
| `particle` | `HAPPY_VILLAGER` | Partícula usada nas bordas (`END_ROD`, `FLAME`, `DUST`...). Se não aparecer no Bedrock, troque |
| `dust-color` / `dust-size` | `#00FF55` / `1.5` | Cor e tamanho, só quando `particle: DUST` |
| `interval-ticks` | `10` | De quantos em quantos ticks as partículas são reenviadas (20 ticks = 1 segundo) |
| `vertical-range` | `6` | Quantos blocos acima e abaixo do jogador a borda é desenhada |
| `vertical-step` | `3` | Distância vertical entre os anéis horizontais (os cantos são contínuos) |
| `max-distance` | `20` | Só desenha blocos de borda a até essa distância do jogador |
| `follow-player` | `false` | `false`: a borda fica na chunk onde o jogador digitou `/c on`. `true`: acompanha o jogador entre chunks |
| `only-bedrock` | `false` | `true`: só jogadores do Bedrock (Floodgate) podem usar o comando |
| `messages.*` | em português | Todas as mensagens enviadas aos jogadores |
 
## Como compilar e instalar
 
Precisa de **JDK 25** e **Maven**.
 
```
mvn clean package
```
 
O arquivo gerado é `target/ChunkBorder.jar`. Coloque-o na pasta `plugins/` do servidor e reinicie. Se o Maven não encontrar a dependência, ajuste a propriedade `paper.version` no `pom.xml` (o formato do Paper 26.x está na [documentação](https://docs.papermc.io/paper/dev/project-setup/)).
 
