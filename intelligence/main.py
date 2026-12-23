"""NexJob Intelligence & Ingestion Service
Autonomous background ingestion connectors, resume parsing, and agentic LLM orchestration.
"""
import os
import time
from typing import Dict, Any, List, Optional
from fastapi import FastAPI, Request, HTTPException, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from pydantic import BaseModel
from dotenv import load_dotenv

from ingestion.base import HarvestedJob
from ingestion.connectors import CONNECTOR_REGISTRY
from ingestion.normalizer import (
    RawNormalizeItem,
    NormalizedJobResult,
    normalize_job_record,
)
from ai.gemini_client import (
    DEFAULT_MODEL,
    GeminiJobEnrichment,
    enrich_job_with_gemini,
    is_gemini_configured,
)
from ai.offcampus_agent import (
    OffCampusCheckRequest,
    OffCampusCheckResult,
    run_offcampus_monitor_agent,
)

load_dotenv()

INTERNAL_API_SECRET = os.getenv("INTERNAL_API_SECRET", "nexjob-internal-service-shared-secret-key-2026")
ENVIRONMENT = os.getenv("ENVIRONMENT", "development")

app = FastAPI(
    title="NexJob Intelligence & Ingestion Service",
    description="Cognition and autonomous background ingestion tier for NexJob (System A)",
    version="0.2.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.middleware("http")
async def verify_internal_secret(request: Request, call_next):
    if request.url.path.startswith("/internal"):
        client_secret = request.headers.get("X-Internal-Secret")
        if not client_secret or client_secret != INTERNAL_API_SECRET:
            return JSONResponse(
                status_code=status.HTTP_403_FORBIDDEN,
                content={"error": "FORBIDDEN", "message": "Missing or invalid X-Internal-Secret header."},
            )
    return await call_next(request)


class SyncSourceRequest(BaseModel):
    job_source_id: str
    source_type: str
    ats_company_slug: Optional[str] = None
    api_endpoint: Optional[str] = None
    board_url: Optional[str] = None


class SyncSourceResponse(BaseModel):
    job_source_id: str
    status: str
    jobs_fetched: int
    jobs: List[HarvestedJob]


@app.get("/health", tags=["Health"])
async def public_health() -> Dict[str, Any]:
    """Public container health check probe."""
    return {
        "status": "UP",
        "service": "nexjob-intelligence",
        "version": "0.2.0",
        "timestamp": time.time(),
        "environment": ENVIRONMENT,
    }


@app.get("/internal/health", tags=["Internal"])
async def internal_health() -> Dict[str, Any]:
    """Internal privileged health check invoked by Spring Boot core."""
    return {
        "status": "UP",
        "service": "nexjob-intelligence",
        "system": "NexJob Intelligence (System A Ingestion Engine)",
        "version": "0.2.0",
        "timestamp": time.time(),
        "authenticated": True,
        "capabilities": [
            "ats_greenhouse",
            "ats_lever",
            "ats_ashby",
            "document_extraction",
            "gemini_runtime",
        ],
    }


@app.post("/internal/ingestion/sync", response_model=SyncSourceResponse, tags=["Internal"])
async def sync_source(payload: SyncSourceRequest) -> SyncSourceResponse:
    """Harvest active jobs from an authorized ATS or feed connector."""
    connector = CONNECTOR_REGISTRY.get(payload.source_type)
    if connector is None:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"Unsupported source_type: {payload.source_type}",
        )

    if not payload.ats_company_slug and not payload.api_endpoint:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Either ats_company_slug or api_endpoint must be provided",
        )

    try:
        jobs = await connector.fetch_jobs(
            slug=payload.ats_company_slug or "",
            api_endpoint=payload.api_endpoint,
            board_url=payload.board_url,
        )
        return SyncSourceResponse(
            job_source_id=payload.job_source_id,
            status="SUCCESS",
            jobs_fetched=len(jobs),
            jobs=jobs,
        )
    except Exception as exc:
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail=f"Connector failed for {payload.source_type}: {str(exc)}",
        )


class NormalizeBatchRequest(BaseModel):
    items: List[RawNormalizeItem]


class NormalizeFailure(BaseModel):
    raw_job_record_id: str
    error_message: str


class NormalizeBatchResponse(BaseModel):
    normalized: List[NormalizedJobResult]
    failures: List[NormalizeFailure]


@app.post("/internal/ingestion/normalize", response_model=NormalizeBatchResponse, tags=["Internal"])
async def normalize_batch(payload: NormalizeBatchRequest) -> NormalizeBatchResponse:
    """Normalize and extract structured metadata from raw harvested job records."""
    normalized: List[NormalizedJobResult] = []
    failures: List[NormalizeFailure] = []
    ai_budget = 5
    for item in payload.items:
        try:
            res = normalize_job_record(item, allow_ai=(ai_budget > 0))
            if res.enrichment_source == "GEMINI_FLASH_LITE":
                ai_budget -= 1
            normalized.append(res)
        except Exception as exc:
            failures.append(NormalizeFailure(
                raw_job_record_id=item.raw_job_record_id,
                error_message=str(exc),
            ))
    return NormalizeBatchResponse(normalized=normalized, failures=failures)


class EnrichJobRequest(BaseModel):
    title: str
    company_name: str
    description_clean: str


@app.get("/internal/ai/status", tags=["AI"])
async def ai_status() -> Dict[str, Any]:
    """Check whether Gemini SDK & API key are active for agent orchestration."""
    return {
        "gemini_configured": is_gemini_configured(),
        "model": DEFAULT_MODEL,
        "agents": ["offcampus_monitor_agent", "job_structured_extractor"],
    }


@app.post("/internal/ai/enrich-job", response_model=Optional[GeminiJobEnrichment], tags=["AI"])
async def enrich_job_endpoint(payload: EnrichJobRequest) -> Optional[GeminiJobEnrichment]:
    """Run structured Gemini extraction on an untrusted job description."""
    return enrich_job_with_gemini(payload.title, payload.company_name, payload.description_clean)


@app.post("/internal/ai/check-offcampus", response_model=OffCampusCheckResult, tags=["AI"])
async def check_offcampus_endpoint(payload: OffCampusCheckRequest) -> OffCampusCheckResult:
    """Run the first-principles Gemini tool-calling agent to verify off-campus program status."""
    return run_offcampus_monitor_agent(payload)


class VerifyLinkItem(BaseModel):
    job_id: str
    apply_url: str


class VerifyLinksBatchRequest(BaseModel):
    items: List[VerifyLinkItem]


class VerifyLinkResult(BaseModel):
    job_id: str
    is_live: bool
    reason: str


@app.post("/internal/ai/verify-links-batch", tags=["AI"])
async def verify_links_batch_endpoint(payload: VerifyLinksBatchRequest) -> Dict[str, Any]:
    """Verify a batch of active job apply URLs and flag expired/404 postings."""
    import asyncio
    import httpx
    from ai.link_verifier import verify_apply_url_detailed

    sem = asyncio.Semaphore(12)

    async def check_one(client: httpx.AsyncClient, item: VerifyLinkItem) -> VerifyLinkResult:
        async with sem:
            is_live, reason = await verify_apply_url_detailed(client, item.apply_url)
            return VerifyLinkResult(job_id=item.job_id, is_live=is_live, reason=reason)

    async with httpx.AsyncClient(timeout=10.0, follow_redirects=True) as client:
        results = await asyncio.gather(*(check_one(client, it) for it in payload.items[:100]))

    return {"results": [r.model_dump() for r in results]}


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
