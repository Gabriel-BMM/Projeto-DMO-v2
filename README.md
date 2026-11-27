# Activity Diary (App_dmo)

Aplicativo Android para registrar atividades físicas (caminhada, corrida e ciclismo): modalidade, nome, local, distância, tempo, nível de esforço e foto opcional. Descrição e altitude máxima continuam disponíveis como campos opcionais.
Desenvolvido em **Kotlin**, com **ViewBinding**, **RecyclerView**, **Room** e **ConstraintLayout**.

## Funcionalidades

- **Lista de atividades** (`MainActivity`): foto, nome, local, distância e indicador da modalidade. O botão *Adicionar atividade* pede a modalidade e *Meu peso* informa ou atualiza o peso.
- **Cálculos**: velocidade média e estimativa de calorias, mostradas nos detalhes. O peso nunca aparece nessa tela nem no texto compartilhado.
- **Detalhes** (`TrailDetailActivity`): aberta ao tocar em um item, por **Intent explícita**.
- **Intents implícitas** (na tela de detalhes):
  - *Abrir no mapa*: `ACTION_VIEW` com dados `geo:0,0?q=<local>`.
  - *Compartilhar*: `ACTION_SEND` com `text/plain` e `EXTRA_TEXT`.
- **Cadastro / edição** (`CadastroActivity`): o mesmo formulário insere uma atividade nova ou edita uma existente. Se o peso ainda não foi informado, ele é pedido antes de salvar. A exclusão fica na tela de detalhes, com confirmação.
- **Persistência com Room**: os dados continuam salvos depois de fechar o app. A foto é guardada apenas como **URI em String**.
- **Idiomas**: inglês (padrão, `res/values/strings.xml`) e português do Brasil (`res/values-pt-rBR/strings.xml`), escolhidos automaticamente pelo sistema.
- **Tema claro e escuro**: seguem o sistema. Cores em `res/values/colors.xml` e `res/values-night/colors.xml`; temas em `themes.xml`.

## Estrutura de pacotes (`com.example.app_dmo`)

| Pacote | Conteúdo |
|---|---|
| `model` | `Trail` (atividade) e `UserSettings` (peso), entidades do Room; `ActivityType` e `EffortLevel` |
| `data` | `TrailDao`, `UserSettingsDao`, `AppDatabase` (banco) e `Migrations` |
| `adapter` | `TrailAdapter` (RecyclerView) |
| `ui` | `MainActivity`, `CadastroActivity`, `TrailDetailActivity`, `WeightDialog`, `ActivityLabels`, `ActivityTypeBadge`, `IntentKeys` |
| `util` | `MetTable`, `ActivityCalculator`, `DurationFormatter` e `ImageHelper` |

Os nomes `Trail`, `TrailDao`, `TrailAdapter`, `TrailDetailActivity`, a tabela `trails` e o banco `trails.db` foram mantidos.

## Banco de dados (versão 2)

| Tabela | Colunas |
|---|---|
| `trails` | `id`, `name`, `location`, `description`, `distanceKm`, `maxAltitudeMeters`, `imageUri` e as novas `activityType` (texto, padrão `WALKING`), `durationMinutes` (inteiro, aceita nulo) e `effortLevel` (texto, aceita nulo) |
| `user_settings` | `id` (sempre 1) e `weightKg` |

A migração `MIGRATION_1_2` só acrescenta colunas e uma tabela. As trilhas antigas viram **caminhadas**, com tempo e esforço "não informados" até serem editadas.

## Cálculos

- **Velocidade média (km/h)** = distância (km) ÷ (minutos ÷ 60). Ex.: 5 km em 30 min = 10 km/h.
- **Calorias (estimativa)** = MET × peso (kg) × duração (h).
- A fórmula `(MET × 3,5 × peso ÷ 200) × minutos` não é usada: ela resulta em um valor 5% maior que a anterior.
- As calorias não são salvas. São calculadas ao abrir a atividade, com o **peso atual**.

### Valores de MET (`util/MetTable.kt`)

Fonte: [2024 Adult Compendium of Physical Activities](https://pacompendium.com) (adultos de 19 a 59 anos). Código entre parênteses.
A associação entre os três níveis do app e as faixas do Compendium é uma escolha deste projeto, e o esforço é relativo a cada modalidade.

| Modalidade | Leve | Moderado | Alto |
|---|---|---|---|
| Caminhada | 2,8 (17152) | 3,8 (17190) | 4,8 (17200) |
| Corrida | 6,5 (12028) | 8,5 (12030) | 11,0 (12070) |
| Ciclismo | 4,0 (01010) | 8,0 (01030) | 10,0 (01040) |

## Como executar

1. Abra a pasta do projeto no Android Studio e aguarde o *Gradle Sync*.
2. Execute em um emulador ou aparelho com Android 7.0 (API 24) ou superior.
3. Para testar os idiomas e os temas: Configurações do Android → Idioma / Tema escuro.

## Integrantes
- Gabriel Baroni Martins Moralles
- Guilherme Mendes Zamoni





