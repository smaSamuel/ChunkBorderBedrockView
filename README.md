# ChunkBorder

Mostra as bordas da chunk com partículas enviadas só para quem ativou. Feito para Paper 26.3 com Geyser/Floodgate: o Geyser traduz as partículas do Java para o Bedrock.

## Comandos

| Comando | O que faz |
|---|---|
| `/c on` | Liga as bordas da chunk onde você está (digitar de novo move para a chunk atual) |
| `/c off` | Desliga |
| `/c toggle` | Alterna |
| `/c reload` | Recarrega o config.yml (permissão `chunkborder.admin`) |

Aliases: `/chunkborder`, `/bordas`. Permissão: `chunkborder.use` (liberada para todos por padrão).

## Compilar

Precisa de JDK 25 e Maven:

```
mvn clean package
```

O arquivo sai em `target/ChunkBorder.jar`. Coloque na pasta `plugins/` do servidor.

## Observações

- As partículas somem sozinhas em cerca de 1 segundo. "Remover" = parar de enviar.
- Se a partícula não aparecer para o Bedrock, troque `particle` no config.yml (HAPPY_VILLAGER, END_ROD, FLAME...).
- `follow-player: true` faz a borda acompanhar o jogador entre chunks.
- `only-bedrock: true` restringe o comando a jogadores do Bedrock.
