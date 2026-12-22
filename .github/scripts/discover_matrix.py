#!/usr/bin/env python3
"""
Dynamic CI/CD Auto-Discovery & Allure Summary Helper for HealthCare_Automation.

Zero module list maintenance:
- Automatically scans src/test/resources/Feature/*.feature (scales from 40 to 200+ modules).
- Resolves each feature file's owner via:
    1) @Owner_<Name> tag on the feature file (recommended for new modules)
    2) Git file creator/author matched against .github/team-emails.json gitAliases
    3) Fallback to "Team" (teamLeadEmail / fallbackEmail) so no module is ever skipped.
- Supports 3 CI/CD modes:
    * full   : Daily 9:00 AM IST schedule & Main-branch (feature/healthcare-automation) merge.
               Produces 1 parallel matrix job per teammate covering all their modules.
    * diff   : Sub-branch (HealthCare_QA) push. Detects ONLY changed feature/step/page files
               and builds matrix jobs for only the affected module(s) & pusher.
    * custom : Manual workflow_dispatch with explicit Cucumber tag filter.
"""

import argparse
import glob
import json
import os
import re
import subprocess
import sys
from collections import defaultdict

FEATURE_DIR = "src/test/resources/Feature"
STEP_DIR = "src/test/java/com/egypt/step"
PAGE_DIR = "src/test/java/com/egypt/page"
TEAM_CONFIG = ".github/team-emails.json"

CORE_SHARED_FILES = {
    "BaseClass.java",
    "ConfigReader.java",
    "Hooks.java",
    "LoginPage.java",
    "Common_StepDefination.java",
    "TC001_Login_StepDefination.java",
    "TestDataGenerator.java",
}


def run_git(args):
    try:
        res = subprocess.run(
            ["git"] + args,
            capture_output=True,
            text=True,
            encoding="utf-8",
            errors="replace",
            check=False,
        )
        return res.stdout.strip()
    except Exception:
        return ""


def parse_email_list(raw):
    if isinstance(raw, list):
        parts = [str(item).strip() for item in raw]
    else:
        parts = [p.strip() for p in re.split(r"[,;]+", str(raw or ""))]
    seen = []
    for em in parts:
        if is_valid_email(em) and em.lower() not in [x.lower() for x in seen]:
            seen.append(em)
    return seen


def load_team_config():
    with open(TEAM_CONFIG, encoding="utf-8") as fh:
        cfg = json.load(fh)
    lead_list = parse_email_list(cfg.get("teamLeadEmail"))
    team_lead = ",".join(lead_list)
    fallback_list = parse_email_list(cfg.get("fallbackEmail"))
    fallback = fallback_list[0] if fallback_list else (lead_list[0] if lead_list else "")
    members = cfg.get("members", {})
    return team_lead, fallback, members


def is_valid_email(email):
    return bool(email and re.match(r"^[^@\s,;]+@[^@\s,;]+\.[^@\s,;]+$", email.strip()))


def member_email(name, members, fallback):
    info = members.get(name, {})
    email = (info.get("email") or "").strip()
    return email if is_valid_email(email) else fallback


def all_team_emails(team_lead, fallback, members):
    seen = []
    candidates = (
        parse_email_list(team_lead)
        + parse_email_list(fallback)
        + [(info.get("email") or "").strip() for info in members.values()]
    )
    for em in candidates:
        if is_valid_email(em) and em.lower() not in [x.lower() for x in seen]:
            seen.append(em)
    return ",".join(seen)


def match_member_by_text(text, members):
    low = (text or "").lower()
    if not low:
        return None
    for name, info in members.items():
        if name.lower() in low:
            return name
        for alias in info.get("gitAliases", []):
            if alias.lower() in low:
                return name
    return None


def detect_feature_owner(feature_path, members):
    # 1. Explicit @Owner_<Name> tag in first 10 lines of feature file
    try:
        with open(feature_path, encoding="utf-8", errors="replace") as fh:
            head = "".join(fh.readline() for _ in range(10))
        m = re.search(r"@Owner_([A-Za-z0-9_-]+)", head, re.IGNORECASE)
        if m:
            raw = m.group(1)
            for name in members:
                if name.lower() == raw.lower():
                    return name
            return raw
    except Exception:
        pass

    # 2. Git file creator / author matched against member gitAliases
    author = run_git(["log", "--follow", "--diff-filter=A", "-1", "--format=%an <%ae>", "--", feature_path])
    if not author:
        author = run_git(["log", "-1", "--format=%an <%ae>", "--", feature_path])
    matched = match_member_by_text(author, members)
    if matched:
        return matched

    # 3. Fallback bucket so no feature file is ever dropped
    return "SharedCore"


def all_feature_files():
    files = sorted(glob.glob(f"{FEATURE_DIR}/*.feature"))
    return [f.replace("\\", "/") for f in files]


def map_java_file_to_features(changed_path, features):
    """Maps a changed Step or Page Java file back to matching .feature file(s)."""
    base = os.path.basename(changed_path)
    matched = set()

    # Step file: TC008_Physician_StepDefination.java -> TC008_Physician.feature
    m = re.match(r"^(TC\d{3}_[A-Za-z0-9]+)_StepDefin[ia]tion\.java$", base)
    if m:
        prefix = m.group(1).lower()
        for f in features:
            if os.path.basename(f).lower().startswith(prefix):
                matched.add(f)
        if matched:
            return matched

    # Page file: OfficeStaffPage.java -> match module token against feature filename & step imports
    page_stem = re.sub(r"(Page|Helper|Utils|Steps)\.java$", "", base, flags=re.IGNORECASE)
    if page_stem and len(page_stem) >= 4:
        # Check which step files reference this page class
        page_class = base.replace(".java", "")
        for step_file in glob.glob(f"{STEP_DIR}/*.java"):
            try:
                with open(step_file, encoding="utf-8", errors="replace") as sf:
                    if page_class in sf.read():
                        matched.update(map_java_file_to_features(step_file, features))
            except Exception:
                pass
        # Also direct fuzzy token match on feature filename
        low_stem = page_stem.lower()
        for f in features:
            fname = os.path.basename(f).lower()
            if low_stem in fname:
                matched.add(f)
    return matched


def sanitize_artifact_id(name):
    return re.sub(r"[^a-zA-Z0-9_-]+", "-", name).strip("-").lower() or "suite"


def build_full_matrix(team_lead, fallback, members):
    groups = defaultdict(list)
    for feat in all_feature_files():
        owner = detect_feature_owner(feat, members)
        groups[owner].append(feat)

    include = []
    for owner in sorted(groups.keys()):
        feats = sorted(groups[owner])
        email = team_lead if owner == "SharedCore" else member_email(owner, members, fallback)
        include.append({
            "owner": owner,
            "id": sanitize_artifact_id(owner),
            "email": email,
            "features": ",".join(feats),
            "feature_count": len(feats),
            "tags": "not @Guarded",
        })
    include.sort(key=lambda job: (-job["feature_count"], job["owner"].lower()))
    return include


def build_owner_matrix(owner_query, team_lead, fallback, members):
    full = build_full_matrix(team_lead, fallback, members)
    q = (owner_query or "").strip().lower()
    if not q or q == "all":
        return full
    matched = [job for job in full if job["owner"].lower() == q]
    return matched


def build_diff_matrix(before_sha, head_sha, commit_msg, team_lead, fallback, members):
    # Resolve pusher email from latest commit author
    pusher_info = run_git(["log", "-1", "--format=%an <%ae>"])
    pusher_name = match_member_by_text(pusher_info, members) or "Teammate"
    pusher_email = member_email(pusher_name, members, fallback)
    if pusher_name == "Teammate":
        raw_email = run_git(["log", "-1", "--format=%ae"])
        if is_valid_email(raw_email) and not raw_email.lower().endswith("@geysersinc.com"):
            pusher_email = raw_email

    # Commit-message override: [run:all], [run:team], [run:owner:Karthik], or [run:@OfficeLocation]
    msg_match = re.search(r"\[run:([^\]]+)\]", commit_msg or "", re.IGNORECASE)
    if msg_match:
        directive = msg_match.group(1).strip()
        low = directive.lower()
        if low in ("all", "team"):
            return build_full_matrix(team_lead, fallback, members)
        if low.startswith("owner:"):
            target_owner = directive.split(":", 1)[1].strip()
            return build_owner_matrix(target_owner, team_lead, fallback, members)
        return [{
            "owner": pusher_name,
            "id": sanitize_artifact_id(pusher_name),
            "email": pusher_email,
            "features": FEATURE_DIR,
            "feature_count": len(all_feature_files()),
            "tags": f"({directive}) and not @Guarded",
        }]

    # Determine changed files in this push
    if before_sha and not re.match(r"^0+$", before_sha):
        diff_out = run_git(["diff", "--name-only", f"{before_sha}..{head_sha}"])
    else:
        diff_out = run_git(["diff", "--name-only", "HEAD~1..HEAD"])
    changed = [line.strip().replace("\\", "/") for line in diff_out.splitlines() if line.strip()]

    features = all_feature_files()
    impacted_features = set()
    core_changed = False

    for path in changed:
        base = os.path.basename(path)
        if base in CORE_SHARED_FILES or path.endswith("pom.xml") or path.endswith("config.properties"):
            core_changed = True
        elif path.startswith(FEATURE_DIR + "/") and path.endswith(".feature") and os.path.exists(path):
            impacted_features.add(path)
        elif (path.startswith(STEP_DIR + "/") or path.startswith(PAGE_DIR + "/")) and path.endswith(".java"):
            impacted_features.update(map_java_file_to_features(path, features))

    if impacted_features:
        # Group impacted features by owner (or single job for the pusher)
        sorted_feats = sorted(impacted_features)
        return [{
            "owner": pusher_name,
            "id": sanitize_artifact_id(pusher_name),
            "email": pusher_email,
            "features": ",".join(sorted_feats),
            "feature_count": len(sorted_feats),
            "tags": "not @Guarded",
        }]

    if core_changed:
        return [{
            "owner": f"{pusher_name}-Smoke",
            "id": sanitize_artifact_id(f"{pusher_name}-smoke"),
            "email": pusher_email,
            "features": FEATURE_DIR,
            "feature_count": len(features),
            "tags": "@Smoke and not @Guarded",
        }]

    # Only non-test files (e.g., docs/workflow) changed -> skip execution
    return []


def compute_allure_summary(results_dir, members=None, group_by_owner=False):
    """Deduplicates retries by historyId (latest stop wins) and summarizes counts + per-feature breakdown.
    When group_by_owner=True, groups numbered modules under each teammate's name."""
    latest_by_id = {}
    for path in glob.glob(os.path.join(results_dir, "**", "*-result.json"), recursive=True):
        try:
            with open(path, encoding="utf-8") as fh:
                data = json.load(fh)
        except Exception:
            continue
        key = data.get("historyId") or data.get("uuid") or path
        stop = data.get("stop") or 0
        prev = latest_by_id.get(key)
        if prev is None or stop >= (prev.get("stop") or 0):
            latest_by_id[key] = data

    counts = {"passed": 0, "failed": 0, "broken": 0, "skipped": 0}
    by_feature = defaultdict(lambda: {"passed": 0, "failed": 0, "broken": 0, "skipped": 0})
    by_owner = defaultdict(lambda: defaultdict(lambda: {"passed": 0, "failed": 0, "broken": 0, "skipped": 0}))
    owner_cache = {}

    def resolve_owner(full_name):
        raw = (full_name or "").replace("\\", "/").strip()
        m = re.match(r"^(?:file:/*)?(.+?\.feature)(?::\d+)?$", raw)
        if not m:
            return "SharedCore"
        fpath = m.group(1).lstrip("./")
        if fpath not in owner_cache:
            if not os.path.exists(fpath):
                # Fallback match by basename inside FEATURE_DIR
                cand = os.path.join(FEATURE_DIR, os.path.basename(fpath)).replace("\\", "/")
                if os.path.exists(cand):
                    fpath = cand
            owner_cache[fpath] = detect_feature_owner(fpath, members or {})
        return owner_cache[fpath]

    for data in latest_by_id.values():
        status = (data.get("status") or "broken").lower()
        if status not in counts:
            status = "broken"
        counts[status] += 1
        feat_name = "Unknown"
        for lbl in data.get("labels", []):
            if lbl.get("name") == "feature" and lbl.get("value"):
                feat_name = lbl["value"]
                break
        by_feature[feat_name][status] += 1
        if group_by_owner:
            owner = resolve_owner(data.get("fullName"))
            by_owner[owner][feat_name][status] += 1

    total = sum(counts.values())
    lines = []
    if group_by_owner and by_owner:
        for owner in sorted(by_owner.keys(), key=lambda o: (o == "SharedCore", o.lower())):
            feats_map = by_owner[owner]
            o_passed = sum(c["passed"] for c in feats_map.values())
            o_failed = sum(c["failed"] for c in feats_map.values())
            o_broken = sum(c["broken"] for c in feats_map.values())
            o_total = sum(sum(c.values()) for c in feats_map.values())
            lines.append(
                f"{owner} ({len(feats_map)} Modules | {o_total} total: {o_passed} Passed, {o_failed} Failed, {o_broken} Broken):"
            )
            for idx, feat in enumerate(sorted(feats_map.keys(), key=str.lower), start=1):
                c = feats_map[feat]
                ft = sum(c.values())
                lines.append(
                    f"  {idx}. {feat}: {ft} total ({c['passed']} Passed, {c['failed']} Failed, {c['broken']} Broken)"
                )
            lines.append("")
        return total, counts, "\n".join(lines).rstrip()

    for idx, feat in enumerate(sorted(by_feature.keys(), key=str.lower), start=1):
        c = by_feature[feat]
        ft = sum(c.values())
        lines.append(
            f"  {idx}. {feat}: {ft} total ({c['passed']} Passed, {c['failed']} Failed, {c['broken']} Broken)"
        )
    return total, counts, "\n".join(lines)


def filter_broken_rerun_file(results_dir, rerun_file):
    """Filters Cucumber's rerun file in-place to keep ONLY Allure 'broken' scenarios
    (timeouts / WebDriver / transient errors) and skip confirmed QA assertion failures."""
    if not os.path.exists(rerun_file):
        print("Smart Retry Filter: rerun file not found; nothing to filter.")
        return 0, 0

    latest_by_id = {}
    for path in glob.glob(os.path.join(results_dir, "**", "*-result.json"), recursive=True):
        try:
            with open(path, encoding="utf-8") as fh:
                data = json.load(fh)
        except Exception:
            continue
        key = data.get("historyId") or data.get("uuid") or path
        stop = data.get("stop") or 0
        prev = latest_by_id.get(key)
        if prev is None or stop >= (prev.get("stop") or 0):
            latest_by_id[key] = data

    broken_by_path = defaultdict(set)
    broken_by_base = defaultdict(set)
    broken_total = 0
    for data in latest_by_id.values():
        if (data.get("status") or "").lower() != "broken":
            continue
        broken_total += 1
        full_name = (data.get("fullName") or "").replace("\\", "/").strip()
        m = re.match(r"^(?:file:/*)?(.+?\.feature):(\d+)$", full_name)
        if m:
            fpath = m.group(1).lstrip("./")
            line_no = m.group(2)
            broken_by_path[fpath].add(line_no)
            broken_by_base[os.path.basename(fpath)].add(line_no)

    with open(rerun_file, encoding="utf-8", errors="replace") as fh:
        raw_lines = [ln.strip() for ln in fh if ln.strip()]

    filtered_lines = []
    original_count = 0
    kept_count = 0
    for entry in raw_lines:
        m = re.match(r"^((?:file:/*)?(.+?\.feature))((?::\d+)+)$", entry.replace("\\", "/"))
        if not m:
            # Keep unrecognized entries conservatively if any broken exist
            if broken_total > 0:
                filtered_lines.append(entry)
                kept_count += 1
            original_count += 1
            continue
        prefix_and_path = m.group(1)
        clean_path = m.group(2).lstrip("./")
        base_name = os.path.basename(clean_path)
        line_nums = [ln for ln in m.group(3).split(":") if ln]
        original_count += len(line_nums)
        broken_lines = broken_by_path.get(clean_path) or broken_by_base.get(base_name) or set()
        kept = [ln for ln in line_nums if ln in broken_lines]
        if kept:
            filtered_lines.append(f"{prefix_and_path}:" + ":".join(kept))
            kept_count += len(kept)

    # Safety guard: if Allure reported broken tests but none matched rerun line numbers, keep original
    if broken_total > 0 and kept_count == 0 and raw_lines:
        print(
            f"Smart Retry Filter: Allure reported {broken_total} broken test(s) with no exact line match; "
            f"keeping original {original_count} rerun scenario(s)."
        )
        return original_count, original_count

    with open(rerun_file, "w", encoding="utf-8") as fh:
        if filtered_lines:
            fh.write("\n".join(filtered_lines) + "\n")

    skipped = max(0, original_count - kept_count)
    print(
        f"Smart Retry Filter: {original_count} failed/broken -> {kept_count} broken scenario(s) selected for retry "
        f"(skipped {skipped} confirmed assertion failure(s))."
    )
    return original_count, kept_count


def write_github_output(pairs):
    gh_out = os.environ.get("GITHUB_OUTPUT")
    if gh_out:
        with open(gh_out, "a", encoding="utf-8") as out:
            for k, v in pairs.items():
                s = str(v)
                if "\n" in s:
                    delim = "EOF_SUMMARY_DELIM"
                    out.write(f"{k}<<{delim}\n{s}\n{delim}\n")
                else:
                    out.write(f"{k}={s}\n")
    else:
        for k, v in pairs.items():
            print(f"{k}={v}")


def main():
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_disc = sub.add_parser("discover")
    p_disc.add_argument("--mode", choices=["full", "diff", "custom", "teammate"], required=True)
    p_disc.add_argument("--before", default="")
    p_disc.add_argument("--head", default="HEAD")
    p_disc.add_argument("--commit-msg", default="")
    p_disc.add_argument("--custom-tags", default="")
    p_disc.add_argument("--owner", default="")

    p_sum = sub.add_parser("summary")
    p_sum.add_argument("--results-dir", required=True)
    p_sum.add_argument("--report-file", default="allure-report/index.html")
    p_sum.add_argument("--group-by-owner", action="store_true")

    p_flt = sub.add_parser("filter-broken")
    p_flt.add_argument("--results-dir", required=True)
    p_flt.add_argument("--rerun-file", required=True)

    args = parser.parse_args()
    team_lead, fallback, members = load_team_config()

    if args.cmd == "discover":
        if args.mode == "full":
            include = build_full_matrix(team_lead, fallback, members)
        elif args.mode == "teammate":
            include = build_owner_matrix(args.owner, team_lead, fallback, members)
        elif args.mode == "custom":
            tags = args.custom_tags.strip() or "not @Guarded"
            if "not @Guarded" not in tags:
                tags = f"({tags}) and not @Guarded"
            include = [{
                "owner": "CustomRun",
                "id": "custom-run",
                "email": fallback,
                "features": FEATURE_DIR,
                "feature_count": len(all_feature_files()),
                "tags": tags,
            }]
        else:
            include = build_diff_matrix(
                args.before, args.head, args.commit_msg, team_lead, fallback, members
            )

        matrix_json = json.dumps({"include": include}, separators=(",", ":"))
        all_emails = all_team_emails(team_lead, fallback, members)
        write_github_output({
            "has_jobs": "true" if include else "false",
            "job_count": len(include),
            "matrix": matrix_json,
            "team_lead_email": team_lead or fallback,
            "all_team_emails": all_emails,
        })
        print(f"Discovered {len(include)} job(s) for mode={args.mode}:")
        for job in include:
            print(f"  - {job['owner']} ({job['feature_count']} feature(s)) -> {job['email']} | tags={job['tags']}")

    elif args.cmd == "summary":
        total, counts, breakdown = compute_allure_summary(
            args.results_dir, members=members, group_by_owner=args.group_by_owner
        )
        size_mb = (
            round(os.path.getsize(args.report_file) / (1024 * 1024), 2)
            if os.path.exists(args.report_file)
            else 0
        )
        attach_file = args.report_file if (os.path.exists(args.report_file) and size_mb < 22) else ""
        write_github_output({
            "total": total,
            "passed": counts["passed"],
            "failed": counts["failed"],
            "broken": counts["broken"],
            "skipped": counts["skipped"],
            "size_mb": size_mb,
            "attach_file": attach_file,
            "breakdown": breakdown or "  (No scenarios executed)",
        })
        print(
            f"Summary: Total={total} | Passed={counts['passed']} | Failed={counts['failed']} "
            f"| Broken={counts['broken']} | Report={size_mb} MB"
        )

    elif args.cmd == "filter-broken":
        filter_broken_rerun_file(args.results_dir, args.rerun_file)


if __name__ == "__main__":
    main()
