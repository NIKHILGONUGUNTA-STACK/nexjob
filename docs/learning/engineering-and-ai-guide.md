# NexJob — Engineering & AI Learning Guide
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** Developer Education & AI Pedagogy Framework

---

## 1. Educational Mission & Development Philosophy

NexJob is being engineered with a deliberate dual purpose:
1. To build a **production-ready, enterprise-grade software product**.
2. To serve as a **master-class learning platform** for the project owner in full-stack architecture, modular system design, agentic AI, tool use, and orchestration.

Every AI coding agent operating in this repository must adopt a **pedagogical, technical-lead mindset**. Unexplained code dumps, cryptic abstractions, and unjustified dependencies are strictly prohibited.

---

## 2. Mandatory Code Explanation Protocol

Whenever code is written, modified, or refactored, the agent must explain the implementation according to this **12-Point Framework**:

| Step | Dimension | Required Explanation |
| :---: | :--- | :--- |
| **1** | **What** | Clear summary of the functionality being added or changed. |
| **2** | **Why** | The business, architectural, or user requirement driving this change. |
| **3** | **Architectural Layer** | Which layer owns this logic (e.g., Domain Model, Service, Controller, Worker, Agent, UI Component) and why it belongs there. |
| **4** | **Files Affected** | List of all modified or created files with their exact paths. |
| **5** | **How It Works** | Step-by-step walkthrough of the internal logic, algorithms, or state transitions. |
| **6** | **Design Patterns Used** | Explicit identification of design patterns (e.g., Strategy Pattern for connectors, State Pattern for applications, DTO Pattern, Repository Pattern). |
| **7** | **Frontend-to-Backend Flow** | How the user action flows from the React component through the API client to the Spring Boot REST endpoint. |
| **8** | **Backend-to-Python Flow** | How Spring Boot coordinates with the Python FastAPI Intelligence service (REST, headers, payload schemas). |
| **9** | **Data Movement & Persistence** | How data moves into and out of PostgreSQL tables or S3 buckets, including transactions and locks. |
| **10** | **Agentic Tool Mechanics** | If an agent is involved: how the LLM decides to call tools, the exact JSON schema of the tool, and how the result is returned. |
| **11** | **Resilience & Retries** | How network failures, rate limits, timeouts, and validation errors are caught and recovered from. |
| **12** | **Testing & Verification** | Exact commands and instructions for how the developer can manually test, verify, and debug the implementation. |

---

## 3. Teaching Agentic AI from Fundamentals

To build a deep understanding of Agentic AI, the project owner must learn core concepts **from the ground up** before introducing high-level frameworks (such as LangChain, LangGraph, or CrewAI).

### 3.1 The 4 Levels of AI Engineering in NexJob

```mermaid
flowchart TD
    L1["Level 1: Deterministic Structured Prompting<br/>Single-turn LLM calls enforcing strict Pydantic JSON schemas via Gemini API"]
    L2["Level 2: Function Calling & Tool Execution<br/>Model inspects tool schemas, emits function arguments, code executes tool, and returns result to model"]
    L3["Level 3: Multi-Step Reason-Act (ReAct) Loops<br/>Agent maintains conversation state, makes sequential decisions across multiple tools, and tracks progress"]
    L4["Level 4: Multi-Agent Orchestration & Human Gates<br/>Supervisory agent delegates sub-tasks to specialized worker agents with human approval checkpoints"]

    L1 --> L2 --> L3 --> L4
```

### 3.2 Pedagogical Rules for AI Coding:
1. **Start with Raw SDKs First**: Build the first tools and agents using the official Google GenAI / Gemini Python SDK directly with plain Python functions and Pydantic models. Only introduce orchestration frameworks when the manual boilerplate becomes repetitive and the underlying mechanics are completely understood.
2. **De-mystify the "Magic"**: Always explain that an "agent" is simply a while-loop executing API calls to an LLM, inspecting `finish_reason == "tool_calls"`, executing the requested Python function locally, and sending the output back to the LLM until `finish_reason == "stop"`.
3. **Emphasize Guardrails Over Autonomy**: Teach that production AI systems succeed not by giving models unchecked autonomy, but by bounding their actions with deterministic validators, schema gates, and human approval checkpoints.
