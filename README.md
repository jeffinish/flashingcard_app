# FlashingCard

App Android nativo de flashcards (MVP) para memorização de conceitos — estilo Anki/Quizlet simplificado.

**Stack:** Kotlin · Jetpack Compose · Material 3 · Room · Markwon + JLatexMath  
**Persistência:** 100% local (sem backend, sync ou autenticação)

## Funcionalidades (MVP)

- CRUD de decks e cards
- Importação de conteúdo via arquivo Markdown (`.md`) — método principal de entrada
- Modo de estudo com timer configurável por deck, revelar resposta, acerto/erro e resumo da sessão
- Renderização de Markdown + LaTeX (`$inline$` e `$$bloco$$`)
- Tema Material 3 light, primary `#FF3366`, cantos arredondados e transições suaves

## Requisitos

- JDK 17+ (recomendado: JBR do Android Studio)
- Android SDK (`ANDROID_HOME` / `ANDROID_SDK_ROOT`)
- Emulador ou dispositivo via ADB (`minSdk 26`)

Exemplo neste ambiente:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "E:\Android"
```

Crie `local.properties` na raiz (já no `.gitignore`):

```properties
sdk.dir=E\:\\Android
```

## Build, teste e instalação

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

Pacote: `com.flashingcard.app`

## Como usar

1. No **primeiro launch** (banco vazio), o app importa o sample em `assets/geometria.md`.
2. Ou toque no FAB para **importar um `.md`** (Storage Access Framework).
3. Sample de referência: [`sample_decks/geometria.md`](sample_decks/geometria.md).
4. No detalhe do deck: edite título/timer, adicione/edite cards, reimporte ou estude.
5. No estudo: aguarde o timer → **Ver resposta** → **Acertei** / **Errei** → veja o resumo.

Convenção dos arquivos Markdown: [`docs/MARKDOWN_FORMAT.md`](docs/MARKDOWN_FORMAT.md).

## Estrutura do projeto

```
app/src/main/java/com/flashingcard/app/
  data/          # Room (entities, DAOs, database) + repository
  markdown/      # Parser de .md e renderer Markwon/LaTeX
  ui/
    theme/       # Cores, tipografia, shapes Material 3
    decks/       # Lista e detalhe de decks
    cards/       # Criar/editar card
    study/       # Estudo + resumo de sessão
    navigation/  # NavHost Compose
    components/  # TopAppBar compartilhada
docs/            # Formato Markdown
sample_decks/    # Exemplos de decks .md
```

## Schema (Room)

- **decks:** `title`, `revealDelaySeconds`, timestamps
- **cards:** `frontMd`, `backMd`, `position`, timestamps  
  Campos SRS (`easeFactor`, `intervalDays`, `repetitions`, `nextReviewAt`) existem no schema para v2 e **não são usados** no MVP.

## Próximos passos (v2)

- Repetição espaçada (SM-2) usando os campos já no schema
- Sync / contas / multi-dispositivo
- Exportação e compartilhamento de decks
- Dark theme e estatísticas históricas
