# Registro de decisiones — DS-FE-20261119-slp6

## Supuestos
 
| # | Supuesto | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|
| S-01 | <Pendiente por definir> | | |
 
## Decisiones

### D-01 Repositorio multimódulo en Azure DevOps con Gradle (Kotlin DSL)
 
- **Tema:** operación
- **Contexto:** El programa de formación desarrolla dos proyectos consecutivos dentro del mismo dominio de seguros: el proyecto guiado **Cotizador** (Semanas 1 a 3, dividido en `cotizador-dominio`, `cotizador-reactivo` y `cotizador-api`) y el reto final **Siniestros** (Semana 4), requiriendo aislamiento entre módulos, calidad verificada con JaCoCo y trazabilidad centralizada en Azure DevOps.
- **Alternativas consideradas:**
  1. *Dos repositorios independientes en Azure DevOps (uno para Cotizador y otro para Siniestros):*
     - **Pros:** Aislamiento total de historial Git, configuración y pipelines desde el inicio.
     - **Contras:** Fragmenta el registro de decisiones (`DECISIONES.md`), obliga a duplicar configuración base de Gradle/Java 21/JaCoCo.
  2. *Un único repositorio multimódulo con Gradle (Kotlin DSL):*
     - **Pros:** Centraliza la configuración común de toolchain (Java 21+), JUnit 5 y JaCoCo, mantiene un único `DECISIONES.md` evolutivo y permite aislar cada submódulo en su propia carpeta y tarea de verificación.
     - **Contras:** Exige configurar pipelines y quality gates por ruta o submódulo para que el reto final de la Semana 4 se evalúe de forma independiente.
- **Decisión:** Gestionar ambos proyectos en un único repositorio multimódulo en Azure DevOps (`formacion-java-funcional-reactivo`) usando Gradle con Kotlin DSL (`settings.gradle.kts` y `build.gradle.kts` raíz), separando `cotizador/` (`cotizador-dominio`, `cotizador-reactivo`, `cotizador-api`) y `siniestros/`.
- **Por qué:** Facilita la evolución progresiva semana a semana bajo un mismo estándar de construcción, mantiene el aislamiento de dependencias por submódulo (evitando contaminar `cotizador-dominio` con Spring/Reactor) y centraliza la documentación y el historial de commits.
- **Consecuencias y trade-offs:**
  - **Gano:** Reutilización de convenciones de build, aislamiento estricto de dependencias por submódulo y trazabilidad unificada en un solo repositorio.
  - **Sacrifico:** Mayor cuidado en la configuración del pipeline de Azure DevOps para ejecutar builds y reportes JaCoCo por submódulo.
  - **Deuda aceptada:** Definir triggers/paths independientes en el pipeline de CI al iniciar el reto de `siniestros/` en la Semana 4.
- **Dónde se ve:** `settings.gradle.kts`, `build.gradle.kts`, `cotizador/` (`cotizador-dominio`, `cotizador-reactivo`, `cotizador-api`) y `siniestros/`
 

## Lo que dejé fuera y por qué
 
- <Pendiente por completar al cierre>
 
## Si tuviera más tiempo
 
- <Pendiente por completar al cierre>