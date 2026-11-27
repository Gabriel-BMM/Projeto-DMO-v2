# Trail Diary (App_dmo)

Aplicativo Android para registrar trilhas: nome, local, descrição, distância, altitude máxima e uma foto.
Desenvolvido em **Kotlin**, com **ViewBinding**, **RecyclerView**, **Room** e **ConstraintLayout**.

## Funcionalidades

- **Lista de trilhas** (`MainActivity`): RecyclerView com layout personalizado (foto, nome, local e distância).
- **Detalhes** (`TrailDetailActivity`): aberta ao tocar em um item, por **Intent explícita**.
- **Intents implícitas** (na tela de detalhes):
  - *Abrir no mapa*: `ACTION_VIEW` com dados `geo:0,0?q=<local>`.
  - *Compartilhar*: `ACTION_SEND` com `text/plain` e `EXTRA_TEXT`.
- **Cadastro / edição** (`CadastroActivity`): o mesmo formulário insere uma trilha nova ou edita uma existente. A exclusão fica na tela de detalhes, com confirmação.
- **Persistência com Room**: os dados continuam salvos depois de fechar o app. A foto é guardada apenas como **URI em String**.
- **Idiomas**: inglês (padrão, `res/values/strings.xml`) e português do Brasil (`res/values-pt-rBR/strings.xml`), escolhidos automaticamente pelo sistema.
- **Tema claro e escuro**: seguem o sistema. Cores em `res/values/colors.xml` e `res/values-night/colors.xml`; temas em `themes.xml`.

## Estrutura de pacotes (`com.example.app_dmo`)

| Pacote | Conteúdo |
|---|---|
| `model` | `Trail` (entidade do Room) |
| `data` | `TrailDao` (consultas) e `AppDatabase` (banco) |
| `adapter` | `TrailAdapter` (RecyclerView) |
| `ui` | `MainActivity`, `CadastroActivity`, `TrailDetailActivity`, `IntentKeys` |
| `util` | `ImageHelper` (mostra a foto ou a imagem padrão) |

## Como executar

1. Abra a pasta do projeto no Android Studio e aguarde o *Gradle Sync*.
2. Execute em um emulador ou aparelho com Android 7.0 (API 24) ou superior.
3. Para testar os idiomas e os temas: Configurações do Android → Idioma / Tema escuro.

## Integrantes
- Gabriel Baroni Martins Moralles
- Guilherme Mendes Zamoni





