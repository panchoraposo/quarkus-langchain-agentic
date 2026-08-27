# Miles of Smiles — Agentes de IA con Red Hat build of Quarkus 3.33

Demo en vivo de la [sección 2 del workshop Quarkus LangChain4j](https://quarkus.io/quarkus-workshop-langchain4j/section-2/step-01/): un sistema de gestión de flota para la empresa de alquiler **Miles of Smiles**, construido con agentes declarativos (`quarkus-langchain4j-agentic`) sobre **Red Hat build of Quarkus 3.33 LTS**.

## Requisitos

- JDK 21
- Docker o Podman (Dev Services arranca **PostgreSQL** en modo dev)
- `MAAS_API_KEY` en el `.env` de la raíz (MaaS es el LLM por defecto)

## Cómo arrancar

Cada `step-0X` es una aplicación Quarkus independiente. Arranca **un solo paso** a la vez.

### Red Hat MaaS (por defecto)

API compatible con OpenAI. Crea la key en OpenShift AI → **Gen AI studio → API keys**.

```bash
./mvnw -pl step-01 quarkus:dev
```

### Ollama local (opcional)

Dev Services levanta un contenedor `ollama/ollama` y descarga `llama3.2` (~2 GB).

```bash
./mvnw -pl step-01 quarkus:dev -Dquarkus.profile=ollama
```

Si ya tienes Ollama en `:11434`:

```bash
export OLLAMA_DEVSERVICES=false
export OLLAMA_MODEL=llama3.2
./mvnw -pl step-01 quarkus:dev -Dquarkus.profile=ollama
```

### OpenAI (opcional)

```bash
export OPENAI_API_KEY=sk-...
./mvnw -pl step-01 quarkus:dev -Dquarkus.profile=openai
```

Luego abre:

| URL | Qué muestra |
| --- | --- |
| http://localhost:8080 | UI de la flota (el header indica Ollama / MaaS / OpenAI) |
| http://localhost:8080/q/dev-ui | **Dev UI** (el centro de la demo) |
| http://localhost:8080/q/swagger-ui | OpenAPI |
| http://localhost:8080/q/health | Health checks |

## Qué hay en cada paso

Esta demostración cubre los pasos **01–05** de la sección 2 (hasta Human-in-the-Loop).

| Paso | Patrón | Qué demostrar |
| --- | --- | --- |
| **01** | `@Agent` + `@ToolBox` / `@Tool` | Un agente autónomo decide si limpia el coche y llama a `CleaningTool` |
| **02** | `@SequenceAgent` | Workflow secuencial: limpieza → condición del coche (`AgenticScope`) |
| **03** | `@ParallelAgent` + `@ConditionalAgent` | Análisis en paralelo + enrutado condicional |
| **04** | `@SupervisorAgent` | Supervisor de IA: pricing, disposición, mantenimiento, limpieza |
| **05** | `@HumanInTheLoop` | Coches de alto valor: el workflow se pausa hasta que un humano aprueba |

### Step 05 — Human-in-the-Loop

```bash
./mvnw -pl step-05 quarkus:dev
```

Devuelve un Mercedes/BMW/Audi `RENTED` con `The car was totaled in a highway collision`. El supervisor pide precio (> $15k) → propuesta → el botón naranja **Approval Needed**. Elige Keep o Dispose; el HTTP de Return termina cuando el humano decide (hasta 5 min).

Un Ford Focus viejo con el mismo feedback suele ir por la vía de bajo valor (sin HITL).

### Adaptación a RHBQ 3.33

Red Hat build of Quarkus **3.33.3.redhat-00001** alinea:

- `quarkus-langchain4j-agentic` **1.7.6.redhat-00001**
- LangChain4j agentic **1.11.8**

El workshop upstream (Quarkus 3.37 / LangChain4j 1.12) usa APIs que **no** están en 1.11. Esta demo las sustituye sin cambiar el diseño:

| Upstream 1.12 | Esta demo (1.11 / RHBQ 3.33) |
| --- | --- |
| `@ParallelMapperAgent` (step-04) | Tres agentes especialistas bajo `@ParallelAgent` |
| HITL 1.12 (step-05) | Agente no-IA: `@HumanInTheLoop` + `@Agent` estático (1.11 no indexa HITL solo) |
| `HtmlReportGenerator` / `MonitoredAgent` | No portado (no está en 1.11 de la misma forma) |