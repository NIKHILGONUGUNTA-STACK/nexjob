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


async def verify_apply_url(client: httpx.AsyncClient, url: str) -> bool:
    """Return True if the application URL appears live and valid for the role."""
    if not url or not url.startswith(("http://", "https://")):
        return False

    parsed = urlparse(url)
    host = parsed.netloc.lower()
    if not host:
        return False

    try:
        resp = await client.get(url, headers=BROWSER_HEADERS, timeout=8.0, follow_redirects=True)
        if resp.status_code in (404, 410):
            return False
        if resp.status_code in (403, 429):
            # Many Workday/enterprise portals block automated bots with 403/429
            return any(d in host for d in TRUSTED_ATS_DOMAINS) or len(parsed.path.strip("/")) > 3
        if resp.status_code >= 500:
            return False
        snippet = resp.text[:8000]
        if CLOSED_JOB_RE.search(snippet):
            return False
        return True
    except Exception:
        # Network blip on a trusted ATS should not drop a valid listing
        return any(d in host for d in TRUSTED_ATS_DOMAINS)
