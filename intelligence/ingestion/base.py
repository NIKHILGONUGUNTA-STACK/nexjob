"""Base connector abstractions, rate limiting, and deterministic extraction helpers."""
import hashlib
import html
import re
import time
from abc import ABC, abstractmethod
from typing import Dict, List, Optional
from pydantic import BaseModel, Field


KNOWN_SKILLS = [
    "Java", "Spring Boot", "Spring", "Python", "FastAPI", "Django", "Flask", "React", "Next.js", "TypeScript",
    "JavaScript", "Node.js", "PostgreSQL", "MySQL", "MongoDB", "Redis", "Kafka", "RabbitMQ",
    "Docker", "Kubernetes", "AWS", "GCP", "Azure", "Terraform", "Ansible", "Jenkins", "Go", "Rust",
    "C++", "C#", ".NET", "Scala", "Kotlin", "Swift", "Ruby", "GraphQL", "REST", "gRPC", "SQL",
    "PyTorch", "TensorFlow", "LLM", "RAG", "LangChain", "Spark", "Snowflake", "Airflow", "CI/CD", "Git", "Linux",
    "Verilog", "SystemVerilog", "VHDL", "RTL", "ASIC", "FPGA", "Embedded C", "RTOS", "ARM", "RISC-V",
    "MATLAB", "Simulink", "PCB", "Microservices", "Elasticsearch", "Prometheus", "Grafana",
]


class HarvestedJob(BaseModel):
    external_job_id: str
    external_url: str
    title: str
    location: str = "Not mentioned"
    work_arrangement: str = "ON_SITE"
    employment_type: str = "FULL_TIME"
    experience_label: str = "Not mentioned"
    salary_label: str = "Not mentioned"
    skills: List[str] = Field(default_factory=list)
    description_raw: str = ""
    raw_payload_json: str = "{}"
    content_hash: str


class DomainRateLimiter:
    """Simple per-domain polite rate limiter."""

    def __init__(self, min_interval_seconds: float = 0.5) -> None:
        self._min_interval = min_interval_seconds
        self._last_request: Dict[str, float] = {}

    def wait_if_needed(self, domain: str) -> None:
        now = time.monotonic()
        last = self._last_request.get(domain, 0.0)
        elapsed = now - last
        if elapsed < self._min_interval:
            time.sleep(self._min_interval - elapsed)
        self._last_request[domain] = time.monotonic()


def compute_sha256(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def strip_html(raw_html: Optional[str]) -> str:
    if not raw_html:
        return ""
    unescaped = html.unescape(raw_html)
    # Preserve line breaks for block tags before stripping remaining tags
    with_breaks = re.sub(r"</(p|div|li|h[1-6]|br)\s*>", "\n", unescaped, flags=re.IGNORECASE)
    with_bullets = re.sub(r"<li[^>]*>", "• ", with_breaks, flags=re.IGNORECASE)
    clean = re.sub(r"<[^>]+>", " ", with_bullets)
    clean = re.sub(r"[ \t]+", " ", clean)
    clean = re.sub(r"\n{3,}", "\n\n", clean)
    return clean.strip()


def extract_experience_label(text: str) -> str:
    if not text:
        return "Not mentioned"
    patterns = [
        r"(\d+\s*[-–to]+\s*\d+\+?\s*(?:years?|yrs?)(?:\s+of\s+experience)?)",
        r"(\d+\+\s*(?:years?|yrs?)(?:\s+of\s+experience)?)",
        r"((?:minimum|at least)\s+\d+\s+(?:years?|yrs?))",
    ]
    for pattern in patterns:
        match = re.search(pattern, text, flags=re.IGNORECASE)
        if match:
            return re.sub(r"\s+", " ", match.group(1)).strip()
    return "Not mentioned"


def extract_salary_label(text: str) -> str:
    if not text:
        return "Not mentioned"
    patterns = [
        r"(\$\s*\d{2,3}[,.]?\d{0,3}[kK]?\s*[-–to]+\s*\$?\s*\d{2,3}[,.]?\d{0,3}[kK]?(?:\s*/\s*(?:yr|year|mo|month|hr))?)",
        r"(₹\s*\d+(?:\.\d+)?\s*(?:L|LPA|k|K)?\s*[-–to]+\s*₹?\s*\d+(?:\.\d+)?\s*(?:L|LPA|k|K)?)",
    ]
    for pattern in patterns:
        match = re.search(pattern, text, flags=re.IGNORECASE)
        if match:
            return re.sub(r"\s+", " ", match.group(1)).strip()
    return "Not mentioned"


def extract_skills(text: str) -> List[str]:
    if not text:
        return []
    found: List[str] = []
    for skill in KNOWN_SKILLS:
        escaped = re.escape(skill)
        if re.search(rf"(?<![A-Za-z0-9]){escaped}(?![A-Za-z0-9])", text, flags=re.IGNORECASE):
            found.append(skill)
        if len(found) >= 8:
            break
    return found


def infer_work_arrangement(location: str, title: str, text: str) -> str:
    combined = f"{location} {title}".lower()
    if "remote" in combined:
        return "REMOTE"
    if "hybrid" in combined:
        return "HYBRID"
    if "remote" in text[:400].lower():
        return "REMOTE"
    return "ON_SITE"


_INTERN_TITLE_RE = re.compile(
    r"\b(?:intern|internship|co-op|coop|apprentice|apprenticeship|student trainee|summer analyst)\b",
    re.IGNORECASE,
)
_SENIOR_TITLE_RE = re.compile(
    r"\b(?:senior|sr\.?|staff|principal|lead|manager|director|vp|vice president|head of|chief|architect|iii|iv|v)\b",
    re.IGNORECASE,
)
_INTERN_DESC_RE = re.compile(
    r"\b(?:this internship|internship program|as an intern|summer intern|winter intern|seeking an intern)\b",
    re.IGNORECASE,
)
_MULTI_YEAR_EXP_RE = re.compile(r"\b([2-9]|\d{2,})\s*\+?\s*(?:years?|yrs?)\b", re.IGNORECASE)


def infer_employment_type(title: str, text: str, experience_label: str = "") -> str:
    title_str = title or ""
    # Senior/managerial titles or 2+ years experience are never internships
    if _SENIOR_TITLE_RE.search(title_str):
        if re.search(r"\b(?:contract|contractor|freelance)\b", title_str, re.IGNORECASE):
            return "CONTRACT"
        return "FULL_TIME"

    exp_check = f"{experience_label} {text[:600]}".strip()
    has_multi_year_exp = bool(_MULTI_YEAR_EXP_RE.search(experience_label))

    if _INTERN_TITLE_RE.search(title_str) and not has_multi_year_exp:
        return "INTERNSHIP"
    if not has_multi_year_exp and _INTERN_DESC_RE.search(text[:500] or ""):
        return "INTERNSHIP"
    if re.search(r"\b(?:contract|contractor|freelance)\b", f"{title_str} {text[:250]}", re.IGNORECASE):
        return "CONTRACT"
    if re.search(r"\b(?:part-time|part time)\b", f"{title_str} {text[:250]}", re.IGNORECASE):
        return "PART_TIME"
    return "FULL_TIME"


class BaseConnector(ABC):
    """Abstract connector contract for all external ATS and job feed integrations."""

    @abstractmethod
    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        raise NotImplementedError
