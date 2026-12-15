"""Concrete ATS connectors for public Greenhouse, Lever, and Ashby job boards."""
import json
from typing import Dict, List, Optional
import httpx

from ingestion.base import (
    BaseConnector,
    DomainRateLimiter,
    HarvestedJob,
    compute_sha256,
    extract_experience_label,
    extract_salary_label,
    extract_skills,
    infer_employment_type,
    infer_work_arrangement,
    strip_html,
)

rate_limiter = DomainRateLimiter(min_interval_seconds=0.3)

DEFAULT_HEADERS = {
    "User-Agent": "NexJobBot/1.0 (+https://nexjob.local; job-intelligence-crawler)",
    "Accept": "application/json",
}


class GreenhouseConnector(BaseConnector):
    """Fetches public postings from Greenhouse Job Board API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or f"https://boards-api.greenhouse.io/v1/boards/{slug}/jobs?content=true"
        rate_limiter.wait_if_needed("boards-api.greenhouse.io")

        async with httpx.AsyncClient(timeout=20.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            payload = resp.json()

        results: List[HarvestedJob] = []
        for item in payload.get("jobs", []):
            ext_id = str(item.get("id", ""))
            title = (item.get("title") or "").strip()
            ext_url = (item.get("absolute_url") or "").strip()
            if not ext_id or not title or not ext_url:
                continue

            location_name = ((item.get("location") or {}).get("name") or "Not mentioned").strip()
            clean_desc = strip_html(item.get("content"))
            raw_json = json.dumps(item, ensure_ascii=False)

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=title,
                    location=location_name,
                    work_arrangement=infer_work_arrangement(location_name, title, clean_desc),
                    employment_type=infer_employment_type(title, clean_desc),
                    experience_label=extract_experience_label(clean_desc),
                    salary_label=extract_salary_label(clean_desc),
                    skills=extract_skills(f"{title}\n{clean_desc}"),
                    description_raw=clean_desc,
                    raw_payload_json=raw_json,
                    content_hash=compute_sha256(f"{title}|{location_name}|{clean_desc}"),
                )
            )
        return results


class LeverConnector(BaseConnector):
    """Fetches public postings from Lever Postings API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or f"https://api.lever.co/v0/postings/{slug}?mode=json"
        rate_limiter.wait_if_needed("api.lever.co")

        async with httpx.AsyncClient(timeout=20.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            payload = resp.json()

        if not isinstance(payload, list):
            return []

        results: List[HarvestedJob] = []
        for item in payload:
            ext_id = str(item.get("id", ""))
            title = (item.get("text") or "").strip()
            ext_url = (item.get("hostedUrl") or "").strip()
            if not ext_id or not title or not ext_url:
                continue

            categories = item.get("categories") or {}
            location_name = (categories.get("location") or "Not mentioned").strip()
            commitment = (categories.get("commitment") or "").lower()
            clean_desc = (item.get("descriptionPlain") or strip_html(item.get("description"))).strip()

            emp_type = infer_employment_type(title, f"{commitment} {clean_desc}")
            work_mode = (item.get("workplaceType") or "").upper()
            if work_mode not in {"REMOTE", "HYBRID", "ON_SITE"}:
                work_mode = infer_work_arrangement(location_name, title, clean_desc)

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=title,
                    location=location_name,
                    work_arrangement=work_mode,
                    employment_type=emp_type,
                    experience_label=extract_experience_label(clean_desc),
                    salary_label=extract_salary_label(clean_desc),
                    skills=extract_skills(f"{title}\n{clean_desc}"),
                    description_raw=clean_desc,
                    raw_payload_json=json.dumps(item, ensure_ascii=False),
                    content_hash=compute_sha256(f"{title}|{location_name}|{clean_desc}"),
                )
            )
        return results


class AshbyConnector(BaseConnector):
    """Fetches public postings from Ashby Job Board API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or f"https://api.ashbyhq.com/posting-api/job-board/{slug}"
        rate_limiter.wait_if_needed("api.ashbyhq.com")

        async with httpx.AsyncClient(timeout=20.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            payload = resp.json()

        results: List[HarvestedJob] = []
        for item in payload.get("jobs", []):
            ext_id = str(item.get("id", ""))
            title = (item.get("title") or "").strip()
            ext_url = (item.get("jobUrl") or item.get("applyUrl") or "").strip()
            if not ext_id or not title or not ext_url:
                continue

            location_name = (item.get("location") or "Not mentioned").strip()
            clean_desc = (item.get("descriptionPlain") or strip_html(item.get("descriptionHtml"))).strip()
            is_remote = bool(item.get("isRemote"))
            work_mode = "REMOTE" if is_remote else infer_work_arrangement(location_name, title, clean_desc)

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=title,
                    location=location_name,
                    work_arrangement=work_mode,
                    employment_type=infer_employment_type(title, clean_desc),
                    experience_label=extract_experience_label(clean_desc),
                    salary_label=extract_salary_label(clean_desc),
                    skills=extract_skills(f"{title}\n{clean_desc}"),
                    description_raw=clean_desc,
                    raw_payload_json=json.dumps(item, ensure_ascii=False),
                    content_hash=compute_sha256(f"{title}|{location_name}|{clean_desc}"),
                )
            )
        return results


class SmartRecruitersConnector(BaseConnector):
    """Fetches public postings from SmartRecruiters Posting API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or f"https://api.smartrecruiters.com/v1/companies/{slug}/postings?limit=100"
        rate_limiter.wait_if_needed("api.smartrecruiters.com")

        async with httpx.AsyncClient(timeout=20.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            payload = resp.json()

        results: List[HarvestedJob] = []
        for item in payload.get("content", []):
            ext_id = str(item.get("id", ""))
            title = (item.get("name") or "").strip()
            ext_url = f"https://jobs.smartrecruiters.com/{slug}/{ext_id}"
            if not ext_id or not title:
                continue

            loc_obj = item.get("location") or {}
            city = loc_obj.get("city") or ""
            country = loc_obj.get("country") or ""
            location_name = ", ".join(p for p in [city, country] if p) or "Not mentioned"
            if loc_obj.get("remote"):
                location_name = f"Remote ({location_name})" if location_name != "Not mentioned" else "Remote"

            dept = (item.get("department") or {}).get("label") or ""
            exp_lvl = (item.get("experienceLevel") or {}).get("label") or "Not mentioned"
            summary = f"{title} - {dept}".strip(" -")

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=title,
                    location=location_name,
                    work_arrangement="REMOTE" if loc_obj.get("remote") else infer_work_arrangement(location_name, title, summary),
                    employment_type=infer_employment_type(title, summary),
                    experience_label=exp_lvl if exp_lvl else "Not mentioned",
                    salary_label="Not mentioned",
                    skills=extract_skills(f"{title}\n{dept}"),
                    description_raw=summary,
                    raw_payload_json=json.dumps(item, ensure_ascii=False),
                    content_hash=compute_sha256(f"{title}|{location_name}|{summary}"),
                )
            )
        return results


class WorkableConnector(BaseConnector):
    """Fetches public postings from Workable v3 accounts API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or f"https://apply.workable.com/api/v3/accounts/{slug}/jobs"
        rate_limiter.wait_if_needed("apply.workable.com")

        async with httpx.AsyncClient(timeout=20.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.post(url, json={"query": "", "location": [], "department": [], "worktype": [], "remote": []})
            resp.raise_for_status()
            payload = resp.json()

        results: List[HarvestedJob] = []
        for item in payload.get("results", []):
            ext_id = str(item.get("shortcode") or item.get("id") or "")
            title = (item.get("title") or "").strip()
            ext_url = f"https://apply.workable.com/{slug}/j/{ext_id}/"
            if not ext_id or not title:
                continue

            loc = item.get("location") or {}
            city = loc.get("city") or ""
            country = loc.get("country") or ""
            location_name = ", ".join(p for p in [city, country] if p) or ("Remote" if item.get("remote") else "Not mentioned")
            dept = " ".join(item.get("department") or [])
            summary = f"{title} ({dept})".strip()

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=title,
                    location=location_name,
                    work_arrangement="REMOTE" if item.get("remote") else infer_work_arrangement(location_name, title, summary),
                    employment_type=infer_employment_type(title, summary),
                    experience_label="Not mentioned",
                    salary_label="Not mentioned",
                    skills=extract_skills(f"{title}\n{dept}"),
                    description_raw=summary,
                    raw_payload_json=json.dumps(item, ensure_ascii=False),
                    content_hash=compute_sha256(f"{title}|{location_name}|{summary}"),
                )
            )
        return results


class RemotiveConnector(BaseConnector):
    """Fetches open remote tech jobs from Remotive public API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or "https://remotive.com/api/remote-jobs?limit=80"
        rate_limiter.wait_if_needed("remotive.com")

        async with httpx.AsyncClient(timeout=25.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            payload = resp.json()

        results: List[HarvestedJob] = []
        for item in payload.get("jobs", []):
            ext_id = str(item.get("id", ""))
            title = (item.get("title") or "").strip()
            company = (item.get("company_name") or "").strip()
            ext_url = (item.get("url") or "").strip()
            if not ext_id or not title or not ext_url:
                continue

            full_title = f"{title} — {company}" if company else title
            location_name = (item.get("candidate_required_location") or "Remote").strip()
            clean_desc = strip_html(item.get("description"))
            salary = (item.get("salary") or "").strip() or extract_salary_label(clean_desc)

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=full_title,
                    location=location_name,
                    work_arrangement="REMOTE",
                    employment_type=infer_employment_type(title, clean_desc),
                    experience_label=extract_experience_label(clean_desc),
                    salary_label=salary or "Not mentioned",
                    skills=extract_skills(f"{title}\n{clean_desc}"),
                    description_raw=clean_desc,
                    raw_payload_json=json.dumps(item, ensure_ascii=False),
                    content_hash=compute_sha256(f"{full_title}|{location_name}|{clean_desc}"),
                )
            )
        return results


class ArbeitnowConnector(BaseConnector):
    """Fetches open engineering/tech jobs from Arbeitnow public API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or "https://www.arbeitnow.com/api/job-board-api"
        rate_limiter.wait_if_needed("www.arbeitnow.com")

        async with httpx.AsyncClient(timeout=25.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            payload = resp.json()

        results: List[HarvestedJob] = []
        for item in payload.get("data", [])[:80]:
            ext_id = str(item.get("slug", ""))
            title = (item.get("title") or "").strip()
            company = (item.get("company_name") or "").strip()
            ext_url = (item.get("url") or "").strip()
            if not ext_id or not title or not ext_url:
                continue

            full_title = f"{title} — {company}" if company else title
            location_name = (item.get("location") or ("Remote" if item.get("remote") else "Not mentioned")).strip()
            clean_desc = strip_html(item.get("description"))

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=full_title,
                    location=location_name,
                    work_arrangement="REMOTE" if item.get("remote") else infer_work_arrangement(location_name, title, clean_desc),
                    employment_type=infer_employment_type(title, clean_desc),
                    experience_label=extract_experience_label(clean_desc),
                    salary_label=extract_salary_label(clean_desc),
                    skills=extract_skills(f"{title}\n{clean_desc}"),
                    description_raw=clean_desc,
                    raw_payload_json=json.dumps(item, ensure_ascii=False),
                    content_hash=compute_sha256(f"{full_title}|{location_name}|{clean_desc}"),
                )
            )
        return results


class HimalayasConnector(BaseConnector):
    """Fetches open remote tech jobs from Himalayas public API."""

    async def fetch_jobs(
        self,
        slug: str,
        api_endpoint: Optional[str] = None,
        board_url: Optional[str] = None,
    ) -> List[HarvestedJob]:
        url = api_endpoint or "https://himalayas.app/jobs/api?limit=50"
        rate_limiter.wait_if_needed("himalayas.app")

        async with httpx.AsyncClient(timeout=25.0, headers=DEFAULT_HEADERS, follow_redirects=True) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            payload = resp.json()

        results: List[HarvestedJob] = []
        for item in payload.get("jobs", []):
            ext_id = str(item.get("guid") or item.get("applicationLink") or "")[:240]
            title = (item.get("title") or "").strip()
            company = (item.get("companyName") or "").strip()
            ext_url = (item.get("applicationLink") or "").strip()
            if not ext_id or not title or not ext_url:
                continue

            full_title = f"{title} — {company}" if company else title
            locs = item.get("locationRestrictions") or []
            location_name = ", ".join(locs[:3]) if locs else "Remote"
            clean_desc = strip_html(item.get("description") or item.get("excerpt"))

            results.append(
                HarvestedJob(
                    external_job_id=ext_id,
                    external_url=ext_url,
                    title=full_title,
                    location=location_name,
                    work_arrangement="REMOTE",
                    employment_type=infer_employment_type(title, clean_desc),
                    experience_label=extract_experience_label(clean_desc),
                    salary_label=extract_salary_label(clean_desc),
                    skills=extract_skills(f"{title}\n{clean_desc}"),
                    description_raw=clean_desc,
                    raw_payload_json=json.dumps(item, ensure_ascii=False),
                    content_hash=compute_sha256(f"{full_title}|{location_name}|{clean_desc}"),
                )
            )
        return results


CONNECTOR_REGISTRY: Dict[str, BaseConnector] = {
    "ATS_GREENHOUSE": GreenhouseConnector(),
    "ATS_LEVER": LeverConnector(),
    "ATS_ASHBY": AshbyConnector(),
    "ATS_SMARTRECRUITERS": SmartRecruitersConnector(),
    "ATS_WORKABLE": WorkableConnector(),
    "BOARD_REMOTIVE": RemotiveConnector(),
    "BOARD_ARBEITNOW": ArbeitnowConnector(),
    "BOARD_HIMALAYAS": HimalayasConnector(),
}
