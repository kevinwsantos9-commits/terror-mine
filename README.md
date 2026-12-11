# 🩸 Pavor — Mod e Shader de Terror para Minecraft

Mod para **Fabric 1.20.1** + shader pack para **Iris/OptiFine** que deixam o Minecraft sombrio e assustador.

## O mod
- Sons falsos (passos, portas, batimentos) em locais escuros
- Escuridão súbita à noite ou em cavernas
- **O Observador:** só se move quando você não está olhando. Encare-o ~2s e ele some. Se chegar perto, ataca.
- Teste: `/summon pavor:stalker`

**Requisitos:** Fabric Loader ≥ 0.14.21, [Fabric API](https://modrinth.com/mod/fabric-api), Java 17.

## O shader
Cores mortas, névoa densa, vinheta, granulação e tremor de luz.
Requer [Iris](https://irisshaders.dev/) + Sodium (ou OptiFine). Coloque `PavorShader.zip` em `shaderpacks/`.

## Download
Aba **Actions** → último build → artefatos `pavor-mod` (.jar) e `PavorShader` (.zip).

## Compilar localmente
```
./gradlew build
```
O `.jar` fica em `build/libs/`. Para testar no jogo: `./gradlew runClient`.

## Licença
MIT
