# Registro de decisiones — DS-FE-20261119-slp6

## Supuestos

## Supuestos de reglas del motor

| #    | Supuesto                                                                                                               | Por qué lo asumí                                                                                              | Qué cambiaría si es falso                                                                                             |
|------|------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------|
| S-01 | La prima base de una cotización se calcula como el **3.5% del valor comercial del vehículo**.                          | Se requiere una tarifa de referencia para aplicar los factores de riesgo y cobertura definidos en el sistema. | Habría que recalibrar todas las fórmulas de cotización utilizando la nueva tasa base definida por el negocio.         |
| S-02 | Los conductores **menores de 25 años** generan un recargo del **20%** sobre la prima base.                             | Se asume un mayor riesgo estadístico asociado a conductores jóvenes.                                          | El cálculo de la prima para este grupo de clientes cambiaría y afectaría el valor final cotizado.                     |
| S-03 | Los conductores entre **25 y 60 años** no tienen recargos ni descuentos adicionales.                                   | Se considera el grupo de riesgo estándar para efectos de cotización.                                          | Sería necesario incorporar nuevos factores de ajuste para este rango de edad.                                         |
| S-04 | Los conductores **mayores de 60 años** generan un recargo del **10%** sobre la prima base.                             | Se asume un incremento moderado del riesgo asegurado debido a la edad.                                        | La prima para este segmento debería recalcularse con la nueva política de riesgo.                                     |
| S-05 | Los vehículos con antigüedad entre **0 y 2 años** reciben un descuento del **5%** sobre la prima calculada.            | Se consideran vehículos con menor probabilidad de fallas mecánicas y mejor estado general.                    | El sistema debería eliminar o modificar el descuento aplicado a vehículos nuevos.                                     |
| S-06 | Los vehículos con más de **10 años de antigüedad** reciben un recargo del **15%**.                                     | Se asume un mayor riesgo por desgaste y costos potenciales de reparación.                                     | Se modificaría la regla de cálculo o podrían aplicarse restricciones distintas de aseguramiento.                      |
| S-08 | Los vehículos de uso **COMERCIAL** tienen un recargo del **25%** sobre la prima.                                       | Se considera una mayor exposición al riesgo debido a un uso más frecuente e intensivo.                        | El cálculo de la prima para vehículos comerciales debería ajustarse según la nueva política.                          |
| S-09 | La cobertura **TODO_RIESGO** utiliza el **100% de la prima calculada**.                                                | Se asume que es la cobertura más completa disponible en el sistema.                                           | Habría que redefinir el factor multiplicador asociado a esta cobertura.                                               |
| S-10 | La cobertura **PERDIDA_TOTAL** equivale al **60% de la prima calculada**.                                              | Se asume una cobertura intermedia con protección parcial frente a riesgos.                                    | Cambiaría el porcentaje aplicado y el valor final de la cotización.                                                   |
| S-11 | La cobertura **TERCEROS_BASICO** equivale al **35% de la prima calculada**.                                            | Se considera la cobertura más básica y de menor costo dentro del modelo.                                      | Se debería ajustar el factor de cobertura utilizado para calcular la prima.                                           |
| S-12 | A la prima neta resultante se le aplica un **IVA del 19%** para obtener el valor final de la póliza.                   | Corresponde al impuesto asumido para el contexto colombiano del ejercicio.                                    | El total facturado al cliente cambiaría según la tasa impositiva vigente o aplicable.                                 |
| S-13 | Todos los porcentajes de recargos y descuentos son **acumulativos** y se aplican antes de calcular los impuestos.      | Permite una regla consistente para combinar factores de riesgo, vehículo y cobertura.                         | Sería necesario redefinir el orden de cálculo y posiblemente obtener resultados diferentes para una misma cotización. |

## Decisiones

### D-01 Repositorio multimódulo en Azure DevOps con Gradle (Kotlin DSL)

- **Tema:** operación
- **Contexto:** El programa de formación desarrolla dos proyectos consecutivos dentro del mismo dominio de seguros: el
  proyecto guiado **Cotizador** (Semanas 1 a 3, dividido en `cotizador-dominio`, `cotizador-reactivo` y `cotizador-api`)
  y el reto final **Siniestros** (Semana 4), requiriendo aislamiento entre módulos, calidad verificada con JaCoCo y
  trazabilidad centralizada en Azure DevOps.
- **Alternativas consideradas:**
    1. *Dos repositorios independientes en Azure DevOps (uno para Cotizador y otro para Siniestros):*
        - **Pros:** Aislamiento total de historial Git, configuración y pipelines desde el inicio.
        - **Contras:** Fragmenta el registro de decisiones (`DECISIONES.md`), obliga a duplicar configuración base de
          Gradle/Java 21/JaCoCo.
    2. *Un único repositorio multimódulo con Gradle (Kotlin DSL):*
        - **Pros:** Centraliza la configuración común de toolchain (Java 21+), JUnit 5 y JaCoCo, mantiene un único
          `DECISIONES.md` evolutivo y permite aislar cada submódulo en su propia carpeta y tarea de verificación.
        - **Contras:** Exige configurar pipelines y quality gates por ruta o submódulo para que el reto final de la
          Semana 4 se evalúe de forma independiente.
- **Decisión:** Gestionar ambos proyectos en un único repositorio multimódulo en Azure DevOps
  (`formacion-java-funcional-reactivo`) usando Gradle con Kotlin DSL (`settings.gradle.kts` y `build.gradle.kts` raíz),
  separando `cotizador/` (`cotizador-dominio`, `cotizador-reactivo`, `cotizador-api`) y `siniestros/`.
- **Por qué:** Facilita la evolución progresiva semana a semana bajo un mismo estándar de construcción, mantiene el
  aislamiento de dependencias por submódulo (evitando contaminar `cotizador-dominio` con Spring/Reactor) y centraliza la
  documentación y el historial de commits.
- **Consecuencias y trade-offs:**
    - **Gano:** Reutilización de convenciones de build, aislamiento estricto de dependencias por submódulo y
      trazabilidad unificada en un solo repositorio.
    - **Sacrifico:** Mayor cuidado en la configuración del pipeline de Azure DevOps para ejecutar builds y reportes
      JaCoCo por submódulo.
    - **Deuda aceptada:** Definir triggers/paths independientes en el pipeline de CI al iniciar el reto de `siniestros/`
      en la Semana 4.
- **Dónde se ve:** `settings.gradle.kts`, `build.gradle.kts`, `cotizador/` (`cotizador-dominio`, `cotizador-reactivo`,
  `cotizador-api`) y `siniestros/`

---

### D-02 Idioma en inglés y convenciones de nomenclatura (`camelCase` y `PascalCase`)

- **Tema:** estándares / estilo de código
- **Contexto:** El módulo de dominio y los módulos subsiguientes del proyecto se desarrollarán en equipo o evolucionarán
  en el tiempo, por lo que se requiere uniformidad en el idioma del código y en las convenciones de nombres para
  métodos, variables y tipos.
- **Alternativas consideradas:**
    1. *Nombres en español mezclados con términos técnicos en inglés:*
        - **Pros:** Cercanía inmediata con el vocabulario cotidiano del negocio en español.
        - **Contras:** Genera inconsistencias entre identificadores, facilita errores de tipeo en nombres compuestos y
          dificulta la uniformidad frente a librerías y estándares del ecosistema Java.
    2. *Código en inglés con `camelCase` para métodos/variables y `PascalCase` para clases/tipos:*
        - **Pros:** Mantiene un criterio único y predecible en todo el código (primera letra de la primera palabra en
          minúscula y siguientes en mayúscula en `camelCase`; primera letra de cada palabra en mayúscula en
          `PascalCase`), alineado con las convenciones de Java.
        - **Contras:** Requiere traducir consistentemente los términos del dominio al inglés al nombrar símbolos y
          archivos.
- **Decisión:** Escribir el código en inglés, aplicando `camelCase` en métodos, variables y parámetros, y `PascalCase`
  en nombres de clases, `records`, enums y excepciones.
- **Por qué:** Establece una convención clara y homogénea desde el inicio del dominio para evitar ambigüedades de
  formato o mezcla de idiomas en el código fuente.
- **Consecuencias y trade-offs:**
    - **Gano:** Consistencia léxica y sintáctica en todo el código, mayor legibilidad y alineación con las convenciones
      idiomáticas de Java.
    - **Sacrifico:** Esfuerzo inicial al mantener la equivalencia terminológica en inglés al nombrar componentes del
      dominio.
    - **Deuda aceptada:** Revisar en cada commit que no queden nombres híbridos o inconsistentes con la convención.
- **Dónde se ve:** Clases, `records`, excepciones, métodos y variables dentro de los módulos del proyecto.

---

### D-03 Jerarquía de excepciones de dominio y guardas puras

- **Tema:** patrón
- **Contexto:** Al construir y validar modelos de dominio sin depender de frameworks, es necesario distinguir entre
  datos obligatorios faltantes e incumplimientos de reglas de negocio, centralizando las comprobaciones previas de forma
  pura.
- **Alternativas consideradas:**
    1. *Lanzar excepciones genéricas del JDK (`IllegalArgumentException` / `NullPointerException`) dispersas en cada
       clase:*
        - **Pros:** No requiere crear clases adicionales en el paquete de excepciones ni utilidades de guardia.
        - **Contras:** Mezcla validaciones de obligatoriedad con reglas de negocio y dificulta distinguir semánticamente
          el tipo de fallo en capas externas.
    2. *Excepciones tipadas de dominio (`DomainException`, `RequiredFieldException`, `BusinessRuleViolationException`)
       combinadas con guardas puras (`DomainRequire` — patrón Guard Clause / Fail-Fast):*
        - **Pros:** Aplica el patrón *Guard Clause / Fail-Fast* para rechazar estados inválidos de inmediato y clasifica
          los errores de dominio en una jerarquía propia sin acoplarse a frameworks.
        - **Contras:** Implica crear y mantener clases de excepción dedicadas y una clase utilitaria de validación en el
          dominio.
- **Decisión:** Adoptar una jerarquía de excepciones del dominio encabezada por `DomainException` con
  `RequiredFieldException` y `BusinessRuleViolationException`, junto con `DomainRequire` bajo el patrón *Guard Clause /
  Fail-Fast* para validar precondiciones de forma pura.
- **Por qué:** Permite expresar con claridad semántica las distintas causas de rechazo en el dominio y cortar la
  ejecución de inmediato ante datos o condiciones inválidas, manteniendo el núcleo libre de dependencias externas.
- **Consecuencias y trade-offs:**
    - **Gano:** Semántica explícita de errores de dominio, validación temprana y uniforme (*Fail-Fast*) y
      desacoplamiento total de frameworks.
    - **Sacrifico:** Mayor cantidad de clases pequeñas en `exception` y `util`, además de pruebas específicas para cada
      rama de validación.
    - **Deuda aceptada:** Mantener acotado el alcance de `DomainRequire` a validaciones puras del dominio sin filtrar
      lógica técnica.
- **Dónde se ve:** Paquetes `exception` y `util`

---

### D-04 Organización modular del dominio por feature y *Value Objects* (Package by Feature / Tactical DDD)

- **Tema:** arquitectura / diseño
- **Contexto:** A medida que el módulo de dominio crece con nuevos conceptos de negocio, reglas e invariantes, se
  requiere una estructura de paquetes escalable que evite mezclar componentes no relacionados y mantenga claro el rol de
  cada artefacto dentro del dominio.
- **Alternativas consideradas:**
    1. *Agrupación plana o exclusivamente por tipo técnico (todas las clases juntas en `model/` o separadas solo en
       `entities/` y `valueobjects/` globales):*
        - **Pros:** Estructura simple cuando el dominio tiene muy pocas clases.
        - **Contras:** Mezcla conceptos de distintos feature´s en un mismo paquete, dificulta ubicar qué objetos
          pertenecen a un mismo contexto de negocio y reduce la cohesión al escalar el modelo.
    2. *Package by Feature / Subdomain combinado con Tactical DDD (`model/<feature>/` y
       `model/<feature>/valueobject/`):*
        - **Pros:** Agrupa cada concepto de negocio en su propio paquete cohesivo, separa explícitamente las
          entidades/agregados de sus *Value Objects* y facilita agregar nuevos feature´s sin reorganizar los existentes.
        - **Contras:** Introduce mayor profundidad en la jerarquía de paquetes y exige disciplina para ubicar cada nuevo
          artefacto en el feature correcto.
- **Decisión:** Aplicar el patrón **Package by Feature / Subdomain** junto con los bloques tácticos de **Domain-Driven
  Design (DDD)** dentro de `model`, organizando cada concepto de negocio en su propio subpaquete (`model.<feature>`) y
  alojando sus objetos de valor inmutables en un subpaquete dedicado (`model.<feature>.valueobject`).
- **Por qué:** Maximiza la cohesión por contexto de negocio, evita la obsesión por tipos primitivos (*Primitive
  Obsession*) al dar un espacio explícito a los *Value Objects* y permite extender el dominio de forma ordenada y
  predecible.
- **Cómo se implementa:**
    - **Paquete raíz del modelo (`model`):** Contiene exclusivamente subpaquetes por concepto o agregado de negocio (por
      ejemplo, `client`, `vehicle`, `quote`), evitando clases sueltas en la raíz de `model`.
    - **Entidades y agregados (`model.<feature>`):** Se implementan como clases o `record`s inmutables que encapsulan
      identidad, estado válido y comportamientos puros del negocio, validando sus invariantes desde su construcción.
    - **Objetos de valor (`model.<feature>.valueobject`):** Se implementan como `record`s inmutables sin identidad
      propia, encargados de encapsular, normalizar y validar un concepto atómico del dominio (como correos, documentos,
      placas o montos) antes de ser consumidos por las entidades.
    - **Regla de dependencias internas:** Los *Value Objects* no dependen de entidades ni de infraestructura; las
      entidades componen *Value Objects* y utilizan las guardas y excepciones puras del dominio.
- **Consecuencias y trade-offs:**
    - **Gano:** Alta cohesión por concepto de negocio, separación explícita entre entidades y *Value Objects*, y
      escalabilidad limpia al incorporar nuevos feature´s.
    - **Sacrifico:** Mayor profundidad de paquetes e imports más largos entre distintos feature´s.
    - **Deuda aceptada:** Mantener la convención de crear siempre el subpaquete `valueobject` cuando un feature
      incorpore tipos propios validados, y evaluar un paquete compartido (`shared` / `common`) solo si un *Value Object*
      pasa a ser transversal a múltiples feature´s.
- **Dónde se ve:** Jerarquía de paquetes `cotizador.dominio.model.<feature>` y
  `cotizador.dominio.model.<feature>.valueobject` dentro del módulo `cotizador-dominio`.

## Lo que dejé fuera y por qué

- <Pendiente por completar al cierre>

## Si tuviera más tiempo

- <Pendiente por completar al cierre>