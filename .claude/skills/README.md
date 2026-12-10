# Skills del proyecto

Skills de terceros copiadas al repo para que estén disponibles en cada sesión de Claude Code.

| Skill(s) | Origen | Commit | Licencia |
|---|---|---|---|
| `android-development` | [dpconde/claude-android-skill](https://github.com/dpconde/claude-android-skill) | `edfca5e` | Apache-2.0 |
| `kotlin-specialist` | [jeffallan/claude-skills](https://github.com/jeffallan/claude-skills) ([página](https://jeffallan.github.io/claude-skills/skills/language/kotlin-specialist/)) | `14dd644` | MIT |
| `android-benchmark-comparison`, `compose-*`, `gradle-run`, `kotlin-api-design`, `kotlin-concurrency-and-flow`, `kotlin-control-flow`, `using-chrisbanes-skills` | [chrisbanes/skills](https://github.com/chrisbanes/skills) (subset Kotlin/Compose/Gradle) | `4283d59` | Apache-2.0 |

De chrisbanes/skills no se incluyeron las skills de flujo de trabajo (orchestrate, Jira, releases, changelog, etc.) ni su hook. Algunos links de `using-chrisbanes-skills` apuntan a esas skills excluidas.

## Uso

`android-development` (dpconde) es la referencia principal de estructura del proyecto. Cuando haya ambigüedad sobre qué skill aplicar, o choques entre ellas (por ejemplo, test doubles vs. MockK), se consulta antes de decidir.
