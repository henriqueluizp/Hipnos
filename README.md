# Hipnos

Aplicativo Android para anotar as noites de sono e comparar com uma meta pessoal. O nome vem do deus do sono da mitologia grega.

## Propósito

Escolhi criar um app para acompanhar a quantidade de sono porque, ultimamente, por causa do trabalho, meus horários de dormir têm oscilado bastante. Eu queria uma forma simples de registrar minhas noites, para tentar regularizar o sono e ter uma rotina mais saudável.

O Hipnos registra e compara. Ele não dá conselho médico, não recomenda horas de sono e não promete melhorar o sono de ninguém.

## Objetivo

Mostrar, em uma tela, quanto os últimos 7 dias ficaram abaixo ou acima da meta que a própria pessoa definiu.

## O que o app faz

- **Registra uma noite:** data em que acordou, hora em que dormiu e hora em que acordou. A duração aparece antes de salvar.
- **Compara com a meta:** soma as diferenças das noites registradas nos últimos 7 dias. Dia sem registro não conta como zero.
- **Mostra a semana:** uma linha por dia. Um toque abre a noite para ver ou editar, ou leva ao registro de um dia vazio.
- **Confere os dados:** recusa horários iguais, hora faltando e hora de acordar que ainda não chegou. Acima de 12 horas, só avisa. Se a data já tem registro, pergunta antes de substituir.

O fluxo das telas está no [desenho do Excalidraw](https://excalidraw.com/#json=frng-L4aHPCl_Od9xy2ro,Ktpj30Ep61jX7SqxXVAFIA).

## Tecnologias

| Ferramenta | Versão |
|---|---|
| Kotlin | 2.2.21 |
| Jetpack Compose com Material 3 | BOM 2025.12.00 |
| Navigation Compose | 2.9.6 |
| Room | 2.8.4 |
| JUnit | 4.13.2 |
| Gradle / Android Gradle Plugin | 8.14.3 / 8.13.0 |
| Android Studio | 2025.3 |
| Android | mínimo 8.0 (SDK 26), alvo SDK 36 |

## Como abrir e executar

1. Baixe ou clone o repositório.
2. No Android Studio, use **Open** e escolha a pasta do projeto, a que contém `settings.gradle.kts`.
3. Espere a sincronização do Gradle. Na primeira vez é preciso internet.
4. Se faltar o SDK 36, instale pelo **SDK Manager**.
5. Escolha um emulador ou celular com Android 8.0 ou mais novo e toque em **Run**.

O app começa vazio: defina a meta e registre a primeira noite.

Para rodar os testes dos cálculos e das validações, use o terminal do Android Studio, com JDK 17 ou 21:

```
./gradlew testDebugUnitTest
```

No Windows, o comando é `gradlew.bat testDebugUnitTest`.

## Organização do código

O código fica em `app/src/main/java/com/hipnos/app/`:

- `domain/`: cálculos e validações;
- `data/`: banco de dados e preferências;
- `ui/`: telas, painéis, diálogos, navegação e tema.

Os testes ficam em `app/src/test/`.

## Onde os dados ficam salvos

Tudo fica no próprio aparelho. As noites vão para um banco Room (SQLite), e a meta fica em SharedPreferences. A duração e o saldo são calculados na hora, sem serem gravados. O app funciona sem internet, sem login e sem pedir permissões.

## Limites conhecidos

- Guarda uma noite por data, então não registra cochilos.
- Não apaga registros, só edita ou substitui.
- Não ajusta fuso nem horário de verão.
- Foi feito para o celular em pé.
- Foi testado só em emulador (Android de API 37). Faltam testes em celular físico, em versões antigas do Android e com leitor de tela.

## Autoria

Henrique Luiz Pinto. Trabalho individual de Fundamentos do Desenvolvimento Mobile, UNINTER, 2026.
