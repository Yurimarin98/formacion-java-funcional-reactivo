# Registro de decisiones — DS-FE-20261119-slp6

## Supuestos

### Supuestos de reglas del motor

| #    | Supuesto                                                                                                          | Por qué lo asumí                                                                                              | Qué cambiaría si es falso                                                                                             |
|------|-------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------|
| S-01 | La prima base de una cotización se calcula como el **3.5% del valor comercial del vehículo**.                     | Se requiere una tarifa de referencia para aplicar los factores de riesgo y cobertura definidos en el sistema. | Habría que recalibrar todas las fórmulas de cotización utilizando la nueva tasa base definida por el negocio.         |
| S-02 | Los conductores **menores de 25 años** generan un recargo del **20%** sobre la prima base.                        | Se asume un mayor riesgo estadístico asociado a conductores jóvenes.                                          | El cálculo de la prima para este grupo de clientes cambiaría y afectaría el valor final cotizado.                     |
| S-03 | Los conductores entre **25 y 60 años** no tienen recargos ni descuentos adicionales.                              | Se considera el grupo de riesgo estándar para efectos de cotización.                                          | Sería necesario incorporar nuevos factores de ajuste para este rango de edad.                                         |
| S-04 | Los conductores **mayores de 60 años** generan un recargo del **10%** sobre la prima base.                        | Se asume un incremento moderado del riesgo asegurado debido a la edad.                                        | La prima para este segmento debería recalcularse con la nueva política de riesgo.                                     |
| S-05 | Los vehículos con antigüedad entre **0 y 2 años** reciben un descuento del **5%** sobre la prima calculada.       | Se consideran vehículos con menor probabilidad de fallas mecánicas y mejor estado general.                    | El sistema debería eliminar o modificar el descuento aplicado a vehículos nuevos.                                     |
| S-06 | Los vehículos con más de **10 años de antigüedad** reciben un recargo del **15%**.                                | Se asume un mayor riesgo por desgaste y costos potenciales de reparación.                                     | Se modificaría la regla de cálculo o podrían aplicarse restricciones distintas de aseguramiento.                      |
| S-08 | Los vehículos de uso **COMERCIAL** tienen un recargo del **25%** sobre la prima.                                  | Se considera una mayor exposición al riesgo debido a un uso más frecuente e intensivo.                        | El cálculo de la prima para vehículos comerciales debería ajustarse según la nueva política.                          |
| S-09 | La cobertura **TODO_RIESGO** utiliza el **100% de la prima calculada**.                                           | Se asume que es la cobertura más completa disponible en el sistema.                                           | Habría que redefinir el factor multiplicador asociado a esta cobertura.                                               |
| S-10 | La cobertura **PERDIDA_TOTAL** equivale al **60% de la prima calculada**.                                         | Se asume una cobertura intermedia con protección parcial frente a riesgos.                                    | Cambiaría el porcentaje aplicado y el valor final de la cotización.                                                   |
| S-11 | La cobertura **TERCEROS_BASICO** equivale al **35% de la prima calculada**.                                       | Se considera la cobertura más básica y de menor costo dentro del modelo.                                      | Se debería ajustar el factor de cobertura utilizado para calcular la prima.                                           |
| S-12 | A la prima neta resultante se le aplica un **IVA del 19%** para obtener el valor final de la póliza.              | Corresponde al impuesto asumido para el contexto colombiano del ejercicio.                                    | El total facturado al cliente cambiaría según la tasa impositiva vigente o aplicable.                                 |
| S-13 | Todos los porcentajes de recargos y descuentos son **acumulativos** y se aplican antes de calcular los impuestos. | Permite una regla consistente para combinar factores de riesgo, vehículo y cobertura.                         | Sería necesario redefinir el orden de cálculo y posiblemente obtener resultados diferentes para una misma cotización. |

### Otros supuestos

| #    | Supuesto                                                                                                                                                                                                                                                 | Por qué lo asumí                                                                                                                                       | Qué cambiaría si es falso                                                                                                                                                                 |
|------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| S-01 | Las fechas de referencia (`referenceDate`) se inyectan explícitamente desde quien invoca el dominio en lugar de leer el reloj del sistema (`LocalDate.now()`).                                                                                           | Garantiza transparencia referencial y permite ejecutar pruebas unitarias y benchmarks deterministas en cualquier fecha.                                | Si el dominio llamara a `LocalDate.now()` internamente, los tests de edad del conductor y antigüedad del vehículo fallarían con el paso del tiempo.                                       |
| S-02 | Todas las reglas de suscripción (fecha de nacimiento no futura, edad mínima $\ge 18$, modelo $\ge 1990$, antigüedad $\le 15$ para todo riesgo, tope de valor comercial $\$500\text{M}$ y cobertura comercial) deben evaluarse en lote sin cortocircuito. | En suscripción de seguros, rechazar informando todos los motivos en una sola respuesta mejora la experiencia del cliente y evita múltiples reintentos. | Si el negocio exigiera detenerse en el primer fallo para ahorrar cómputo, se reemplazaría el `stream().map(...).flatMap(Optional::stream)` por encadenamiento `flatMap` de cortocircuito. |
| S-03 | Los montos monetarios requieren precisión decimal exacta de 2 decimales con redondeo `HALF_UP` y moneda única (COP).                                                                                                                                     | En cálculos financieros y actuariales, usar `double` introduce errores de punto flotante inaceptables en primas e impuestos.                           | Si se soportaran múltiples divisas, habría que evolucionar los campos `BigDecimal` hacia un Value Object `Money(amount, currency)` que impida sumar monedas distintas.                    |
| S-04 | El procesamiento por lotes (`QuotationBatchAnalytics`) opera en memoria sobre colecciones ya cargadas y de tamaño acotado.                                                                                                                               | El módulo `cotizador-dominio` es un núcleo puro sin dependencias de I/O, bases de datos ni paginación reactiva aún.                                    | Para volúmenes masivos provenientes de BD o archivos, se deberá migrar el flujo a `Flux<Quotation>` con backpressure en lugar de `List<Quotation>`.                                       |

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
    - **Deuda aceptada:** Definir triggers/paths independientes en el pipeline de CI al iniciar el reto de `siniestros/`en la Semana 4.
- **Dónde se ve:** `settings.gradle.kts`, `build.gradle.kts`, `cotizador/` (`cotizador-dominio`, `cotizador-reactivo`,`cotizador-api`) y `siniestros/`

---

### D-02 Idioma en inglés y convenciones de nomenclatura (`camelCase` y `PascalCase`)

- **Tema:** estándares / estilo de código
- **Contexto:** El módulo de dominio y los módulos subsiguientes del proyecto se desarrollarán en equipo o evolucionarán en el tiempo, por lo que se requiere uniformidad en el idioma del código y en las convenciones de nombres para métodos, variables y tipos.
- **Alternativas consideradas:**
    1. *Nombres en español mezclados con términos técnicos en inglés:*
         - **Pros:** Cercanía inmediata con el vocabulario cotidiano del negocio en español.
         - **Contras:** Genera inconsistencias entre identificadores, facilita errores de tipeo en nombres compuestos y dificulta la uniformidad frente a librerías y estándares del ecosistema Java.
    2. *Código en inglés con `camelCase` para métodos/variables y `PascalCase` para clases/tipos:*
         - **Pros:** Mantiene un criterio único y predecible en todo el código (primera letra de la primera palabra en minúscula y siguientes en mayúscula en `camelCase`; primera letra de cada palabra en mayúscula en `PascalCase`), alineado con las convenciones de Java.
         - **Contras:** Requiere traducir consistentemente los términos del dominio al inglés al nombrar símbolos y archivos.
- **Decisión:** Escribir el código en inglés, aplicando `camelCase` en métodos, variables y parámetros, y `PascalCase` en nombres de clases, `records`, enums y excepciones.
- **Por qué:** Establece una convención clara y homogénea desde el inicio del dominio para evitar ambigüedades de formato o mezcla de idiomas en el código fuente.
- **Consecuencias y trade-offs:**
    - **Gano:** Consistencia léxica y sintáctica en todo el código, mayor legibilidad y alineación con las convenciones idiomáticas de Java.
    - **Sacrifico:** Esfuerzo inicial al mantener la equivalencia terminológica en inglés al nombrar componentes del dominio.
    - **Deuda aceptada:** Revisar en cada commit que no queden nombres híbridos o inconsistentes con la convención.
- **Dónde se ve:** Clases, `records`, excepciones, métodos y variables dentro de los módulos del proyecto.

---

### D-03 Modelado de entidades con `record` inmutables y guardas `DomainRequire`

- **Tema:** diseño / modelado de dominio
- **Contexto:** El dominio de cotización requiere representar clientes, vehículos, coberturas y cotizaciones asegurando que no existan estados corruptos en memoria ni mutaciones accidentales durante el cálculo de recargos o procesamiento paralelo.
- **Alternativas consideradas:**
    1. *Clases Java tradicionales (POJOs) con getters, setters y validación externa:*
        - **Pros:** Familiaridad en proyectos legacy y compatibilidad directa con frameworks que exigen constructores vacíos.
        - **Contras:** Permiten mutabilidad, estados parcialmente inicializados y obligan a escribir código repetitivo (`equals`, `hashCode`, `toString`).
    2. *Java 21 `record` inmutables con constructores compactos y `DomainRequire`:*
        - **Pros:** Inmutabilidad garantizada por el lenguaje, igualdad estructural automática y validación de invariantes en el momento de instanciación.
        - **Contras:** Cualquier cambio de estado (como aplicar recargos o IVA) requiere crear una nueva instancia mediante métodos `with*` o fábricas puras.
- **Decisión:** Modelar `Customer`, `Vehicle`, `Quotation`, `QuotationSummary` como `record` inmutables con guardas `DomainRequire` en sus constructores compactos.
- **Por qué:** Impide construir objetos inválidos desde su creación, elimina efectos secundarios y hace que los objetos sean intrínsecamente *thread-safe* para streams paralelos.
- **Consecuencias y trade-offs:**
    - **Gano:** Seguridad frente a concurrencia, código conciso y garantía de invariantes estructurales en todo el dominio.
    - **Sacrifico:** Mayor asignación de objetos de corta vida en memoria al transformar cotizaciones paso a paso.
    - **Deuda aceptada:** Ninguna crítica; el Garbage Collector moderno (G1/ZGC) en Java 21 gestiona eficientemente registros efímeros.
- **Dónde se ve:** Paquetes `dominio.model.customer`, `dominio.model.vehicle`, `dominio.model.quotation` y `dominio.util.DomainRequire`.

---

### D-04 Separación estricta entre invariantes estructurales (excepciones) y reglas de negocio (`ValidationResult`)

- **Tema:** arquitectura / manejo de errores
- **Contexto:** Se requiere distinguir entre datos estructuralmente corruptos (un `null`, una placa vacía, un valor comercial) y solicitudes válidas que incumplen políticas comerciales de suscripción (menor de edad, vehículo anterior a 1990, fecha de nacimiento futura), cumpliendo el principio de cero excepciones como control de flujo y errores no silenciados.
- **Alternativas consideradas:**
    1. *Lanzar excepciones personalizadas (`BusinessException`) para cualquier fallo:*
        - **Pros:** Flujo imperativo simple con un único mecanismo de interrupción.
        - **Contras:** Usa excepciones para flujo normal de negocio, oculta los errores en la firma de los métodos y corta la evaluación en el primer fallo sin acumular todos los motivos de rechazo.
    2. *Doble nivel: `DomainRequire` en constructores compactos + tipo algebraico `ValidationResult<T>` (`Ok` / `Error`) en `QuotationRequestValidator`:*
        - **Pros:** Mantiene las invariantes técnicas protegidas con *Fail-Fast* mientras expresa explícitamente en la firma los posibles rechazos de negocio, acumulando todos los fallos sin lanzar excepciones.
        - **Contras:** Requiere encadenar operaciones mediante `map`, `flatMap` y consumir resultados con `switch` exhaustivo.
- **Decisión:** Reservar las excepciones (`DomainRequire`) únicamente para contratos rotos e invariantes de construcción, y modelar todas las reglas de elegibilidad comercial en `QuotationRequestValidator` devolviendo `ValidationResult<Quotation>` (una `sealed interface` con `Ok` y `Error` en archivos separados dentro del paquete `validation`).
- **Por qué:** Evita el antipatrón de excepciones como control de flujo, obliga al compilador a verificar ambos caminos (`Ok` y `Error`) y permite devolver el detalle completo de rechazos en una sola pasada.
- **Consecuencias y trade-offs:**
    - **Gano:** Contratos explícitos en tiempo de compilación, acumulación completa de errores de negocio y compatibilidad natural con futuros flujos reactivos.
    - **Sacrifico:** Mayor ceremoniosidad al transformar valores envueltos en `ValidationResult` en lugar de operar directamente sobre `Quotation`.
    - **Deuda aceptada:** Colisión de nombre de `Error` con `java.lang.Error` cuando se importa desde otros paquetes (requiere import explícito).
- **Dónde se ve:** Paquete `dominio.validation` (`ValidationResult`, `Ok`, `Error`, `ValidationFailure`,
  `QuotationRequestValidator`, `ValidatedQuotationFormatter`).

---

### D-05 Orden Fail-Fast funcional: Validar elegibilidad antes de ejecutar el motor de tarifas

- **Tema:** diseño / pipeline funcional
- **Contexto:** El cálculo de primas implica aplicar recargos por edad, antigüedad, uso comercial, factor de cobertura e IVA mediante `SurchargeRuleEngine`. Ejecutar cálculos actuariales sobre cotizaciones no asegurables desperdicia CPU y puede mezclar errores de datos con cálculos financieros.
- **Alternativas consideradas:**
    1. *Calcular primero la prima total y validar reglas de suscripción al final:*
        - **Pros:** Permite mostrar al cliente cuánto habría costado su póliza antes de rechazarla.
        - **Contras:** Ejecuta cómputo innecesario sobre solicitudes inválidas y expone el motor de reglas a casos borde fuera de política (ej. fechas futuras o valores fuera de rango).
    2. *Validar elegibilidad primero con `QuotationRequestValidator` y encadenar `SurchargeRuleEngine` vía `.map(...)`:*
        - **Pros:** Cortocircuita el cálculo de tarifas automáticamente cuando `ValidationResult` es `Error`, garantizando que el motor solo reciba cotizaciones elegibles.
        - **Contras:** Las cotizaciones rechazadas conservan su prima base inicial sin recargos calculados en el `QuotationSummary`.
- **Decisión:** Ejecutar `QuotationRequestValidator.validate(...)` antes de `SurchargeRuleEngine.composeEngine(...)`, conectando ambos pasos mediante `ValidationResult.map(...)` y encapsulando la salida en el record `QuotationSummary(quotation, description)`.
- **Por qué:** Aplica el principio *Fail-Fast* funcional, evita cómputo innecesario en lotes con rechazos y mantiene desacopladas las reglas de suscripción de las reglas de tarificación.
- **Consecuencias y trade-offs:**
    - **Gano:** Eficiencia en el pipeline de cotización, separación limpia de responsabilidades y trazabilidad clara entre cotización inicial y tarifada.
    - **Sacrifico:** No se calculan recargos sobre cotizaciones rechazadas.
    - **Deuda aceptada:** Ninguna.
- **Dónde se ve:** `ValidatedQuotationFormatter.quoteAndDescribe` y `QuotationBatchAnalytics.processBatch*`.

---

### D-06 Collector personalizado `summingMoney` y uso selectivo de `parallelStream()` respaldado por JMH

- **Tema:** rendimiento / procesamiento de colecciones
- **Contexto:** El módulo de reportes (`QuotationBatchAnalytics`) debe consolidar primas monetarias en `BigDecimal` por cobertura (`groupingBy`), particionar aprobadas/rechazadas (`partitioningBy`) y calcular rangos mínimo/máximo en una sola pasada (`Collectors.teeing`), evaluando además cuándo conviene paralelizar.
- **Alternativas consideradas:**
    1. *Usar `Collectors.summingDouble(...)` y aplicar `.parallelStream()` por defecto en todos los reportes:*
        - **Pros:** Código más corto usando colectores estándar de la JDK.
        - **Contras:** `summingDouble` pierde precisión decimal en dinero, y `parallelStream()` introduce sobrecarga de particionamiento en el `ForkJoinPool` que degrada el rendimiento en lotes pequeños.
    2. *Crear `QuotationCollectors.summingMoney(...)` con `Collector.of(...)` y comparar `stream()` vs
       `parallelStream()` mediante JMH:*
        - **Pros:** Mantiene precisión `BigDecimal` con escala `HALF_UP`, soporta combinación segura en hilos paralelos mediante un *combiner* asociativo y permite tomar decisiones de paralelismo basadas en métricas reales.
        - **Contras:** Requiere implementar el *supplier*, *accumulator*, *combiner* y *finisher* del collector y mantener un módulo de benchmarks JMH.
- **Decisión:** Implementar el collector personalizado `QuotationCollectors.summingMoney` para agregaciones monetarias, usar `Collectors.teeing` para métricas simultáneas de mínimo/máximo en una pasada y mantener `stream()` secuencial como comportamiento estándar, reservando `parallelStream()` únicamente para lotes masivos validados con JMH.
- **Por qué:** Garantiza exactitud financiera, evita recorrer el stream múltiples veces y previene degradaciones de rendimiento por sobrecarga de sincronización en lotes pequeños.
- **Consecuencias y trade-offs:**
    - **Gano:** Precisión monetaria exacta, seguridad en ejecución paralela y decisiones de rendimiento basadas en evidencia empírica (JMH).
    - **Sacrifico:** Mayor complejidad inicial en la definición del `Collector` y configuración del plugin JMH en Gradle.
    - **Deuda aceptada:** El benchmark JMH mide operaciones puras en memoria; deberá reevaluarse cuando se integre I/O real.
- **Dónde se ve:** Paquete `dominio.report` (`QuotationCollectors`, `QuotationBatchAnalytics`, `PremiumRange`) y `src/jmh/java/.../QuotationStreamBenchmark`.

---

## Lo que dejé fuera y por qué

- <Pendiente por completar al cierre>

## Si tuviera más tiempo

- <Pendiente por completar al cierre>