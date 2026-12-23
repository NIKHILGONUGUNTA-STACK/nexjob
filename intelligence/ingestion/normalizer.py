"""Phase 4: Job Normalization, Canonical Key Generation & Structured Extraction.

Enforces the untrusted data boundary (<untrusted_content>) from AGENTS.md
and performs deterministic normalization before any optional LLM enrichment.
"""
import hashlib
import os
import re
from typing import List, Optional
from pydantic import BaseModel, Field

from ingestion.base import (
    strip_html,
    extract_experience_label,
    extract_salary_label,
    extract_skills,
    infer_work_arrangement,
    infer_employment_type,
)

DEGREE_RE = re.compile(
    r"\b(?:b\.?tech|b\.?e\.?|m\.?tech|m\.?s\.?|bachelor'?s?|master'?s?|ph\.?d\.?|bca|mca|bsc|msc|degree in [a-z ]+)\b",
    re.IGNORECASE,
)


class RawNormalizeItem(BaseModel):
    raw_job_record_id: str
    company_slug: str
    company_name: str
    title: str
    location: Optional[str] = None
    work_arrangement: Optional[str] = None
    employment_type: Optional[str] = None
    experience_label: Optional[str] = None
    salary_label: Optional[str] = None
    skills_csv: Optional[str] = None
    description_raw: Optional[str] = None


class NormalizedRequirement(BaseModel):
    requirement_type: str
    requirement_text: str


class NormalizedJobResult(BaseModel):
    raw_job_record_id: str
    canonical_key: str
    normalized_title: str
    normalized_city: str
    work_arrangement: str
    employment_type: str
    seniority_level: str
    experience_label: str
    salary_label: str
    description_clean: str
    skills: List[str] = Field(default_factory=list)
    requirements: List[NormalizedRequirement] = Field(default_factory=list)
    enrichment_source: str = "DETERMINISTIC"


def sanitize_untrusted(text: Optional[str]) -> str:
    """Wrap and clean untrusted external job text to strip control chars & HTML."""
    if not text:
        return ""
    cleaned = strip_html(text)
    cleaned = re.sub(r"[\x00-\x08\x0b\x0c\x0e-\x1f\x7f]", " ", cleaned)
    # Strip any embedded delimiter attempts
    cleaned = cleaned.replace("<untrusted_content>", "").replace("</untrusted_content>", "")
    return re.sub(r"\s+", " ", cleaned).strip()


def wrap_untrusted_for_prompt(text: str) -> str:
    """Explicit untrusted delimiter boundary for LLM prompts."""
    return f"<untrusted_content>\n{text[:6000]}\n</untrusted_content>"


def normalize_title(title: str) -> str:
    t = sanitize_untrusted(title).lower()
    # Remove bracketed/parenthesized location or year tags for deduplication
    t = re.sub(r"[\(\[][^\)\]]{1,40}[\)\]]", " ", t)
    t = re.sub(r"\b(2025|2026|2027|urgent|hiring|immediate)\b", " ", t)
    t = re.sub(r"[^a-z0-9+#]+", " ", t)
    return re.sub(r"\s+", " ", t).strip()[:300]


def normalize_city(location: Optional[str]) -> str:
    if not location:
        return "remote"
    loc = sanitize_untrusted(location).lower()
    # Map common aliases
    if "bangalore" in loc or "bengaluru" in loc:
        return "bengaluru"
    if "gurgaon" in loc or "gurugram" in loc:
        return "gurugram"
    if "remote" in loc:
        return "remote"
    first_part = loc.split(",")[0].split("/")[0].split("-")[0].strip()
    first_part = re.sub(r"[^a-z0-9 ]+", "", first_part).strip()
    return (first_part or "global")[:150]


def infer_seniority(title: str, experience_label: str) -> str:
    low = title.lower()
    if any(k in low for k in ("intern", "internship", "apprentice", "trainee")):
        return "INTERN"
    if any(k in low for k in ("staff", "principal", "distinguished", "fellow", "architect")):
        return "STAFF_PRINCIPAL"
    if any(k in low for k in ("manager", "director", "vp ", "head of", "lead ")):
        return "MANAGER"
    if any(k in low for k in ("senior", "sr.", "sr ", "iii", "iv")):
        return "SENIOR"
    if any(k in low for k in ("junior", "jr.", "entry", "new grad", "fresher", "associate", "i ")):
        return "ENTRY_LEVEL"
    if experience_label != "Not mentioned":
        m = re.search(r"(\d+)", experience_label)
        if m:
            yrs = int(m.group(1))
            if yrs <= 1:
                return "ENTRY_LEVEL"
            if yrs >= 5:
                return "SENIOR"
    return "MID_LEVEL"


def extract_requirements(clean_desc: str, experience_label: str, skills: List[str]) -> List[NormalizedRequirement]:
    reqs: List[NormalizedRequirement] = []
    if experience_label and experience_label != "Not mentioned":
        reqs.append(NormalizedRequirement(
            requirement_type="EXPERIENCE",
            requirement_text=f"Experience: {experience_label}",
        ))
    degrees = list(dict.fromkeys(m.group(0).strip() for m in DEGREE_RE.finditer(clean_desc)))
    if degrees:
        reqs.append(NormalizedRequirement(
            requirement_type="DEGREE",
            requirement_text="Education / Degree mentioned: " + ", ".join(degrees[:4]),
        ))
    if skills:
        reqs.append(NormalizedRequirement(
            requirement_type="SKILLS",
            requirement_text="Key technologies: " + ", ".join(skills[:10]),
        ))
    return reqs


def normalize_job_record(item: RawNormalizeItem, allow_ai: bool = False) -> NormalizedJobResult:
    clean_title = sanitize_untrusted(item.title)
    if not clean_title:
        raise ValueError("Job title is empty after sanitization")

    clean_desc = sanitize_untrusted(item.description_raw)
    norm_title = normalize_title(clean_title)
    norm_city = normalize_city(item.location)

    canonical_input = f"{item.company_slug.lower()}::{norm_title}::{norm_city}"
    canonical_key = hashlib.sha256(canonical_input.encode("utf-8")).hexdigest()

    exp_label = item.experience_label if (item.experience_label and item.experience_label != "Not mentioned") else extract_experience_label(clean_desc)
    sal_label = item.salary_label if (item.salary_label and item.salary_label != "Not mentioned") else extract_salary_label(clean_desc)

    skills: List[str] = []
    if item.skills_csv:
        skills = [s.strip() for s in item.skills_csv.split(",") if s.strip()]
    if not skills and clean_desc:
        skills = extract_skills(f"{clean_title}\n{clean_desc}")

    enrichment_src = "DETERMINISTIC"
    extra_reqs: List[NormalizedRequirement] = []
    if allow_ai and len(clean_desc) >= 80 and (exp_label == "Not mentioned" or not skills):
        try:
            from ai.gemini_client import enrich_job_with_gemini
            ai_data = enrich_job_with_gemini(clean_title, item.company_name, clean_desc)
            if ai_data:
                if exp_label == "Not mentioned" and ai_data.experience_label and ai_data.experience_label != "Not mentioned":
                    exp_label = ai_data.experience_label[:240]
                if sal_label == "Not mentioned" and ai_data.salary_label and ai_data.salary_label != "Not mentioned":
                    sal_label = ai_data.salary_label[:240]
                if ai_data.skills:
                    merged = list(dict.fromkeys(skills + [s.strip() for s in ai_data.skills if s.strip()]))
                    skills = merged[:20]
                for req_txt in (ai_data.eligibility_requirements or [])[:5]:
                    if req_txt and req_txt.strip():
                        extra_reqs.append(NormalizedRequirement(requirement_type="ELIGIBILITY", requirement_text=req_txt.strip()[:240]))
                enrichment_src = "GEMINI_FLASH_LITE"
        except Exception:
            pass

    work_arr = infer_work_arrangement(item.location or "", clean_title, clean_desc)
    emp_type = infer_employment_type(clean_title, clean_desc, exp_label)
    seniority = infer_seniority(clean_title, exp_label)
    requirements = extract_requirements(clean_desc, exp_label, skills) + extra_reqs

    return NormalizedJobResult(
        raw_job_record_id=item.raw_job_record_id,
        canonical_key=canonical_key,
        normalized_title=norm_title,
        normalized_city=norm_city,
        work_arrangement=work_arr,
        employment_type=emp_type,
        seniority_level=seniority,
        experience_label=exp_label or "Not mentioned",
        salary_label=sal_label or "Not mentioned",
        description_clean=clean_desc[:12000],
        skills=skills[:20],
        requirements=requirements,
        enrichment_source=enrichment_src,
    )
