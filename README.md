# Miles of Smiles

Live demo of [Quarkus LangChain4j workshop Section 2](https://quarkus.io/quarkus-workshop-langchain4j/section-2/step-01/) on **Red Hat build of Quarkus 3.33 LTS**.

A rental-fleet app (**Miles of Smiles**) processes car returns with declarative agents (`quarkus-langchain4j-agentic`): one tool-calling agent, then sequential / parallel / conditional workflows, a supervisor, and human-in-the-loop for high-value write-offs.

This repo covers **steps 01–05** (through HITL). Each `step-0X` is its own Quarkus app — run **one step at a time** on port `8080`.

## Prerequisites

- JDK 21
- Docker or Podman (Dev Services starts PostgreSQL)
- A model endpoint (Red Hat MaaS by default)

Create a repo-root `.env` (gitignored):

```bash
MAAS_API_KEY=your-key
MAAS_MODEL=qwen3-14b
```

Create the key in OpenShift AI → **Gen AI studio → API keys**.

## Run

```bash
./mvnw -pl step-01 quarkus:dev
```

Then open:

| URL | Purpose |
| --- | --- |
| http://localhost:8080 | Fleet UI |
| http://localhost:8080/q/dev-ui | Quarkus Dev UI |
| http://localhost:8080/q/swagger-ui | OpenAPI |
| http://localhost:8080/q/health | Health |

Stop with `q` or Ctrl+C before starting another step.

### LLM backends

| Profile | Command | Notes |
| --- | --- | --- |
| **MaaS** (default) | `./mvnw -pl step-01 quarkus:dev` | OpenAI-compatible; `MAAS_API_KEY` in `.env` |
| Ollama (Dev Services) | `./mvnw -pl step-01 quarkus:dev -Dquarkus.profile=ollama` | Pulls `llama3.2` (~2 GB) on first run |
| Ollama (already on `:11434`) | `OLLAMA_DEVSERVICES=false ./mvnw -pl step-01 quarkus:dev -Dquarkus.profile=ollama` | Optional `OLLAMA_MODEL` |
| OpenAI | `OPENAI_API_KEY=sk-… ./mvnw -pl step-01 quarkus:dev -Dquarkus.profile=openai` | Default model `gpt-4o-mini` |

MaaS Qwen3 thinking is disabled (`demo.llm.disable-thinking=true`) and HTTP/JTA timeouts are 300s so the gateway does not drop long completions.

## Steps

| Step | Pattern | What to show |
| --- | --- | --- |
| **01** | `@Agent` + `@ToolBox` / `@Tool` | Cleaning agent calls `CleaningTool` when the car is dirty |
| **02** | `@SequenceAgent` | Cleaning, then a condition summary (`AgenticScope`) |
| **03** | `@ParallelAgent` + `@ConditionalAgent` | Parallel feedback, then maintenance vs cleaning |
| **04** | `@SupervisorAgent` | Pricing, disposition, maintenance, or cleaning |
| **05** | `@HumanInTheLoop` | High-value cars pause until a human Keep / Dispose |

Routing priority (04–05): **disposition → maintenance → cleaning → available**.

### Try it

Use a `RENTED` car in the grid (Civic is **#7**). Restart `quarkus:dev` to reseed the database.

**Step 01**

```text
Car has dog hair all over the back seat   →  AT_CLEANING  (🚗 CleaningTool)
Car looks good                            →  AVAILABLE
```

**Step 03**

```text
The oil light is on          →  AT_MAINTENANCE
Mud all over the seats       →  AT_CLEANING
Looks fine                   →  AVAILABLE
```

**Step 04**

```text
The car was in a serious collision. Front end is completely destroyed and airbags deployed.
  →  PENDING_DISPOSITION (SCRAP after PricingAgent)

Engine making noise, needs inspection
  →  AT_MAINTENANCE
```

**Step 05 — human-in-the-loop**

```bash
./mvnw -pl step-05 quarkus:dev
```

Return a Mercedes / BMW / Audi / Civic with a totaled/collision prompt. If estimated value is **> $15,000**, the orange **Approval Needed** button appears. Keep & Repair or Dispose resumes the HTTP request (up to 5 minutes).

A 12-year-old Ford Focus (**#5**) with the same prompt usually skips HITL (low value) and goes straight to `PENDING_DISPOSITION`.

## Platform notes (RHBQ 3.33)

| | |
| --- | --- |
| Quarkus | `3.33.3.redhat-00001` |
| `quarkus-langchain4j-agentic` | `1.7.6.redhat-00001` |
| LangChain4j agentic | `1.11.8` |

The upstream workshop uses Quarkus 3.37 / LangChain4j **1.12**. This demo keeps the same design on 1.11:

| Upstream 1.12 | This demo |
| --- | --- |
| `@ParallelMapperAgent` | Three specialist agents under `@ParallelAgent` |
| HITL API 1.12 | Non-AI agent: `@HumanInTheLoop` + static `@Agent` (1.11 does not index HITL alone) |

Logs: `▶` start, `🧠` agents, `🚗` / `🔧` / `📋` tools, `✅` outcome. `POST /car-management/return/{id}` returns `{ car, workflow }`.

## License

Adapted from [quarkus-workshop-langchain4j](https://github.com/quarkusio/quarkus-workshop-langchain4j) (Apache 2.0).
