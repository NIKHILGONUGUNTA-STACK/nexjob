"""Application-link verifier for NexJob ingestion connectors.

Verifies that harvested external apply URLs resolve cleanly and do not point to
404/410 or explicitly expired/closed job postings.
"""
import re
from urllib.parse import urlparse
import httpx

TRUSTED_ATS_DOMAINS = (
    "myworkdayjobs.com",
    "greenhouse.io",
    "lever.co",
    "ashbyhq.com",
    "smartrecruiters.com",
    "icims.com",
    "taleo.net",
    "oraclecloud.com",
    "successfactors",
    "careers.",
    "jobs.",
)

CLOSED_JOB_RE = re.compile(
    r"(?:job\s+(?:is\s+)?no\s+longer\s+(?:available|open)|"
    r"position\s+(?:has\s+been\s+|is\s+)?(?:filled|closed)|"
    r"no\s+longer\s+accepting\s+applications|"
    r"this\s+job\s+has\s+expired|"
    r"posting\s+has\s+expired|"
    r"sorry,\s+we\s+couldn't\s+find\s+that\s+page)",
    re.IGNORECASE,
)

BROWSER_HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36",
    "Accept": "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8",
}


async def verify_apply_url_detailed(client: httpx.AsyncClient, url: str) -> tuple[bool, str]:
    """Return (is_live, reason) for an application URL."""
    if not url or not url.startswith(("http://", "https://")):
        return False, "invalid_scheme"

    parsed = urlparse(url)
    host = parsed.netloc.lower()
    if not host:
        return False, "missing_host"

    try:
        resp = await client.get(url, headers=BROWSER_HEADERS, timeout=8.0, follow_redirects=True)
        if resp.status_code in (404, 410):
            return False, f"http_{resp.status_code}"
        if resp.status_code in (403, 429):
            is_trusted = any(d in host for d in TRUSTED_ATS_DOMAINS) or len(parsed.path.strip("/")) > 3
            return is_trusted, f"http_{resp.status_code}_{'trusted' if is_trusted else 'blocked'}"
        if resp.status_code >= 500:
            return False, f"http_{resp.status_code}"
        snippet = resp.text[:8000]
        if CLOSED_JOB_RE.search(snippet):
            return False, "closed_or_expired_text"
        return True, f"http_{resp.status_code}_ok"
    except Exception as exc:
        is_trusted = any(d in host for d in TRUSTED_ATS_DOMAINS)
        return is_trusted, f"network_err_{type(exc).__name__}"


async def verify_apply_url(client: httpx.AsyncClient, url: str) -> bool:
    """Return True if the application URL appears live and valid for the role."""
    is_live, _ = await verify_apply_url_detailed(client, url)
    return is_live
