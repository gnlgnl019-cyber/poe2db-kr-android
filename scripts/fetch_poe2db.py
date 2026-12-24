#!/usr/bin/env python3
"""poe2db.tw 한국어 페이지를 긁어 앱에 넣을 카탈로그 JSON을 만든다.

    python3 scripts/fetch_poe2db.py

결과: app/src/main/assets/poe2db_kr.json
캐시: .cache/poe2db/ (재실행 시 재다운로드 생략)
"""

import hashlib
import json
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from datetime import date
from pathlib import Path

from lxml import html as lxml_html

ROOT = Path(__file__).resolve().parent.parent
CACHE = ROOT / ".cache" / "poe2db"
OUT = ROOT / "app" / "src" / "main" / "assets" / "poe2db_kr.json"
BASE = "https://poe2db.tw/kr/"
UA = (
    "Mozilla/5.0 (Linux; Android 14; SM-S918N) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
)

def fetch(url, tries=3):
    CACHE.mkdir(parents=True, exist_ok=True)
    path = CACHE / (hashlib.sha1(url.encode()).hexdigest() + ".html")
    if path.exists() and path.stat().st_size > 0:
        return path.read_text(encoding="utf-8", errors="replace")
    last = None
    for attempt in range(tries):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(req, timeout=25) as resp:
                body = resp.read().decode("utf-8", "replace")
            path.write_text(body, encoding="utf-8")
            return body
        except (urllib.error.URLError, TimeoutError, OSError) as exc:
            last = exc
            time.sleep(0.8 * (attempt + 1))
    raise RuntimeError(f"download failed: {url} ({last})")


def parse(body):
    parser = lxml_html.HTMLParser(encoding="utf-8")
    return lxml_html.document_fromstring(body.encode("utf-8"), parser=parser)


def clean(text):
    if not text:
        return ""
    text = text.replace("\xa0", " ")
    return re.sub(r"\s+", " ", text).strip()


def trim(text, limit):
    text = clean(text)
    return text if len(text) <= limit else text[: limit - 1].rstrip() + "…"


TAG_KO = {
    "Weapon 고유": "무기",
    "Armour 고유": "방어구",
    "Other 고유": "기타",
    "무기 고유": "무기",
    "방어도 고유": "방어구",
    "기타 고유": "기타",
    "Cultivated Uniques": "특수",
    "Keywords": "키워드",
    "화폐 아이템": "화폐",
}

# 아이템 종류별 기본 아이템 페이지 (슬러그, 칩 태그)
ITEM_CLASS_PAGES = {
    "weapon": [
        ("Bows", "활"), ("Crossbows", "쇠뇌"), ("Spears", "창"),
        ("Quarterstaves", "육척봉"), ("Staves", "지팡이"), ("Wands", "마법봉"),
        ("Sceptres", "셉터"), ("Daggers", "단검"), ("Claws", "클로"),
        ("Flails", "도리깨"), ("One_Hand_Swords", "한손 검"), ("Two_Hand_Swords", "양손 검"),
        ("One_Hand_Axes", "한손 도끼"), ("Two_Hand_Axes", "양손 도끼"),
        ("One_Hand_Maces", "한손 철퇴"), ("Two_Hand_Maces", "양손 철퇴"),
        ("Bucklers", "버클러"), ("Tower_Shields", "거대 방패"),
        ("Crest_Shields", "문양 방패"), ("Targes", "타지"),
        ("Foci", "집중구"), ("Quivers", "화살통"),
        ("Talismans", "부적"), ("Traps", "덫"),
    ],
    "armour": [
        ("Body_Armours", "갑옷"), ("Helmets", "투구"),
        ("Gloves", "장갑"), ("Boots", "장화"),
    ],
    "jewellery": [
        ("Rings", "반지"), ("Amulets", "목걸이"), ("Belts", "허리띠"),
    ],
    "rune": [
        ("Rune", "룬"),
    ],
}


# 무기 태그(기본 아이템 종류) — 고유 아이템의 분류를 정할 때 쓴다.
WEAPON_TAGS = {label for _, label in ITEM_CLASS_PAGES["weapon"]}


def slug_name(url):
    slug = url.rsplit("/", 1)[-1]
    slug = urllib.parse.unquote(slug).replace("_", " ").strip()
    return slug if re.fullmatch(r"[A-Za-z0-9'’,.\- ]+", slug) else ""


def absolute(href):
    if not href:
        return ""
    if href.startswith("http"):
        return href
    if href.startswith("/"):
        return "https://poe2db.tw" + href
    return BASE + href.lstrip("./")


def norm_icon(src):
    if not src:
        return ""
    src = src.strip()
    if src.startswith("//"):
        return "https:" + src
    if src.startswith("http") or src.startswith("/"):
        return src
    return "https://poe2db.tw/" + src.lstrip("./")


def section_title(node):
    heads = node.xpath('.//h5[contains(@class,"card-header")]')
    if not heads:
        return ""
    title = clean(heads[0].text_content())
    return re.sub(r"\s*/\s*\d+\s*$", "", title)


def card_summary(card):
    parts = []
    for div in card.xpath(
        './/div[contains(@class,"secDescrText") or contains(@class,"explicitMod") '
        'or contains(@class,"implicitMod") or contains(@class,"fontinRegular") '
        'or contains(@class,"property")]'
    ):
        part = clean(div.text_content())
        if part and part not in parts:
            parts.append(part)
        if len(parts) >= 4:
            break
    return parts


def extract_card(card):
    icons = card.xpath('.//div[contains(@class,"flex-shrink-0")]//img/@src')
    icon = norm_icon(icons[0]) if icons else ""

    unique_name = card.xpath('.//span[@class="uniqueName"]')
    type_line = card.xpath('.//span[@class="uniqueTypeLine"]')

    name, url = "", ""
    anchors = card.xpath('.//div[contains(@class,"flex-grow-1")]//a[@href]')
    for anchor in anchors:
        label = clean(anchor.text_content())
        if label:
            name, url = label, absolute(anchor.get("href"))
            break
    if unique_name:
        name = clean(unique_name[0].text_content())

    parts = card_summary(card)
    if type_line:
        meta = clean(type_line[0].text_content())
        body = [p for p in parts if p != meta]
    else:
        meta = ""
        body = parts
    if body and meta and body[0].startswith(meta):
        body[0] = body[0][len(meta):].strip(" ,·")
        body = [b for b in body if b]
    summary = trim(" · ".join(body[:2]), 240)

    return {
        "name": name,
        "nameEn": "",
        "cat": "",
        "catLabel": "",
        "tags": [],
        "summary": summary,
        "meta": meta,
        "stats": [clean(p) for p in parts[1:4]] if len(parts) > 1 else [],
        "icon": icon,
        "url": url,
    }


def parse_gem_page(cat, label, slug):
    doc = parse(fetch(BASE + slug))
    items = []
    for row in doc.xpath("//tr[@data-filters]"):
        anchors = row.xpath(".//td[2]//a[@href]")
        if not anchors:
            continue
        anchor = anchors[0]
        name = re.sub(r"\s*\(\d+\)\s*$", "", clean(anchor.text_content()))
        if not name:
            continue
        imgs = row.xpath(".//img/@src")
        tag_block = row.xpath('.//div[contains(@class,"gem_tags")]')
        if tag_block:
            tags = [clean(t) for t in tag_block[0].text_content().split(",")]
        else:
            tags = [clean(t) for t in row.xpath('.//a[contains(@class,"GemTags")]/text()')]
        tags = [t for t in tags if t]
        item = {
            "name": name,
            "nameEn": "",
            "cat": cat,
            "catLabel": label,
            "tags": [t for t in tags if t][:5],
            "summary": "",
            "meta": "",
            "stats": [],
            "icon": norm_icon(imgs[0]) if imgs else "",
            "url": absolute(anchor.get("href")),
            "hover": anchor.get("data-hover") or "",
        }
        items.append(item)
    return items


def hover_url(hover):
    """젬 목록의 data-hover는 절대 주소·'?s=…' 상대 주소·'/kr/…' 주소가 섞여 있다."""
    hover = (hover or "").strip()
    if not hover:
        return ""
    if hover.startswith("?"):
        return BASE + hover
    if hover.startswith("/"):
        return "https://poe2db.tw" + hover
    if hover.startswith("http"):
        return hover
    return BASE + hover


def fill_gem_fields(item, doc):
    descr = doc.xpath('.//div[contains(@class,"secDescrText")]')
    mods = [clean(m.text_content()) for m in doc.xpath('.//div[contains(@class,"explicitMod")]')]
    props = [clean(p.text_content()) for p in doc.xpath('.//div[@class="property"]')]
    en = doc.xpath('.//div[@class="content"]/div[not(@*)]')
    en_name = clean(en[-1].text_content()) if en else ""

    item["nameEn"] = en_name if re.fullmatch(r"[A-Za-z0-9'’,\- ]+", en_name or "") else ""
    item["summary"] = trim(descr[0].text_content() if descr else " · ".join(mods[:2]), 240)
    item["stats"] = [m for m in mods[:3]]
    detail = [p for p in props if p and not p.startswith("등급")]
    if detail and "," in detail[0]:
        detail = detail[1:]
    item["meta"] = " · ".join(detail[:2])
    if not item["tags"]:
        item["tags"] = [clean(t) for t in doc.xpath('.//a[contains(@class,"GemTags")]/text()')][:5]
    return bool(descr or mods or en_name)


def enrich_gem(item):
    hover = hover_url(item.pop("hover", ""))
    filled = False
    if hover:
        try:
            filled = fill_gem_fields(item, parse(fetch(hover)))
        except RuntimeError:
            filled = False
    # ?s= 툴팁 주소가 빈 화면을 돌려주면 젬 페이지를 직접 읽는다 (2026-12부터 목록 링크 구조 변경).
    page = item.get("url") or ""
    if not filled and page:
        try:
            fill_gem_fields(item, parse(fetch(page)))
        except RuntimeError:
            pass
    return item


def parse_card_page(cat, label, slug):
    doc = parse(fetch(BASE + slug))
    items = []
    panes = doc.xpath('//div[contains(@class,"tab-pane")]')
    sections = panes if panes else [doc]
    seen = set()
    for pane in sections:
        pane_title = section_title(pane)
        for card in pane.xpath('.//div[@class="d-flex border-top rounded"]'):
            item = extract_card(card)
            if not item["name"] or not item["url"]:
                continue
            if item["url"] in seen:
                continue
            seen.add(item["url"])
            item["cat"] = cat
            item["catLabel"] = label
            if pane_title:
                item["tags"] = [pane_title]
            items.append(item)
    if not panes:
        for card in doc.xpath('//div[@class="d-flex border-top rounded"]'):
            item = extract_card(card)
            if not item["name"] or not item["url"] or item["url"] in seen:
                continue
            seen.add(item["url"])
            item["cat"] = cat
            item["catLabel"] = label
            items.append(item)
    return items


def parse_item_class_pages(cat, label, pages):
    """무기·방어구·장신구·룬 등 기본 아이템 페이지를 읽는다.

    각 페이지의 탭 중 이름이 '…아이템' 또는 '룬'인 것만 가져오고,
    '…고유'(유니크)·'…Ref'(영문 참조) 탭은 건너뛴다.
    """
    items = []
    seen = set()
    for slug, tag in pages:
        doc = parse(fetch(BASE + slug))
        count = 0
        panes = doc.xpath('//div[contains(@class,"tab-pane")]')
        if not panes:
            print(f"  {label}/{slug}: 탭 없음")
            continue
        for pane in panes:
            title = section_title(pane)
            if not title or title.endswith("고유") or "Ref" in title:
                continue
            if title.endswith("아이템"):
                tag_name = title[: -len("아이템")].strip()
            elif title == "룬":
                tag_name = "룬"
            else:
                continue
            for card in pane.xpath('.//div[@class="d-flex border-top rounded"]'):
                item = extract_card(card)
                if not item["name"] or not item["url"] or item["url"] in seen:
                    continue
                seen.add(item["url"])
                item["cat"] = cat
                item["catLabel"] = label
                item["tags"] = [tag_name or tag]
                items.append(item)
                count += 1
        print(f"  {label}/{slug}: {count}")
    return items


def parse_ascendancy():
    body = fetch(BASE + "Ascendancy_class")
    doc = parse(body)
    items = []
    seen = set()

    class_pane = doc.xpath('//div[@id="전직Classes"]')
    if class_pane:
        for card in class_pane[0].xpath('.//div[@class="d-flex border-top rounded"]'):
            base = card.xpath('.//div[contains(@class,"flex-shrink-0")]//figure')
            if base:
                fig = base[0]
                name = clean("".join(fig.xpath(".//figcaption//text()")))
                link = fig.xpath(".//a[@href]")
                icon = fig.xpath(".//img/@src")
                if name and link:
                    url = absolute(link[0].get("href"))
                    if url not in seen:
                        seen.add(url)
                        items.append({
                            "name": name, "nameEn": "", "cat": "ascendancy", "catLabel": "전직·직업",
                            "tags": ["직업"], "summary": "", "meta": "",
                            "stats": [], "icon": norm_icon(icon[0]) if icon else "", "url": url,
                        })
            for fig in card.xpath('.//div[contains(@class,"flex-grow-1")]//figure'):
                name = clean("".join(fig.xpath(".//figcaption//text()")))
                link = fig.xpath(".//a[@href]")
                icon = fig.xpath(".//img/@src")
                if not (name and link):
                    continue
                url = absolute(link[0].get("href"))
                if url in seen:
                    continue
                seen.add(url)
                items.append({
                    "name": name, "nameEn": "", "cat": "ascendancy", "catLabel": "전직·직업",
                    "tags": ["전직"], "summary": "", "meta": "",
                    "stats": [], "icon": norm_icon(icon[0]) if icon else "", "url": url,
                })

    passive_pane = doc.xpath('//div[@id="전직패시브"]')
    if passive_pane:
        for card in passive_pane[0].xpath('.//div[@class="d-flex border-top rounded"]'):
            item = extract_card(card)
            if not item["name"] or not item["url"] or item["url"] in seen:
                continue
            seen.add(item["url"])
            item["cat"] = "ascendancy"
            item["catLabel"] = "전직·직업"
            item["tags"] = ["전직 패시브"] + item["tags"]
            items.append(item)
    return items


def parse_lineage_supports():
    """1.0에서 새로 생긴 혈통 보조 젬(Lineage Supports) 페이지를 읽는다."""
    doc = parse(fetch(BASE + "Lineage_Supports"))
    items = []
    seen = set()
    for pane in doc.xpath('//div[contains(@class,"tab-pane")]'):
        title = section_title(pane)
        if not title or "Ref" in title:
            continue
        for card in pane.xpath('.//div[@class="d-flex border-top rounded"]'):
            item = extract_card(card)
            if not item["name"] or not item["url"] or item["url"] in seen:
                continue
            seen.add(item["url"])
            item["cat"] = "support_gem"
            item["catLabel"] = "보조 젬"
            item["tags"] = ["혈통"]
            items.append(item)
    return items


def parse_stackable_currency():
    """중첩 가능 화폐 페이지(에센스·파편·촉매 등)를 화폐로 넣는다."""
    items = []
    for item in parse_card_page("currency", "화폐", "Stackable_Currency"):
        if item["tags"]:
            item["tags"] = [item["tags"][0].replace(" 아이템", "").strip()]
        items.append(item)
    return items


def fetch_fast(url, timeout=8):
    """보충용 짧은 요청 — 죽은 주소를 오래 붙잡지 않는다."""
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read().decode("utf-8", "replace")


def parse_item_page(url, fallback):
    """아이템·스킬 페이지 하나에서 지금 이름과 설명을 읽는다 (예전 자료 보충용).

    1.0에서 목록 페이지에 걸리지 않게 된 항목(전직이 주는 스킬, 리그 화폐, 고유 아이템)을
    버리지 않고, 페이지에 적힌 현재 한글 이름으로 다시 넣기 위해 쓴다.
    """
    doc = parse(fetch_fast(url))
    names = [clean(n.text_content()) for n in doc.xpath('//div[contains(@class,"itemName")]')]
    names = [n for n in names if n]
    if not names:
        return None
    mods = [clean(m.text_content()) for m in doc.xpath('//div[contains(@class,"implicitMod") or contains(@class,"explicitMod")]')]
    mods = [m for m in mods if m]
    descr = doc.xpath('//div[contains(@class,"secDescrText")]')
    imgs = doc.xpath('//div[contains(@class,"itemboximage")]//img/@src')
    item = dict(fallback)
    item["name"] = names[0]
    if len(names) > 1:
        item["meta"] = names[1]
    summary = trim(clean(descr[0].text_content()) if descr else " · ".join(mods[:2]), 240)
    # 전직 패시브는 "전직: … · 캐릭터: …" 줄이 있어야 어느 전직 것인지 앱이 찾는다.
    if item.get("cat") == "ascendancy" and "전직:" in (fallback.get("summary") or ""):
        summary = fallback["summary"]
    item["summary"] = summary
    item["stats"] = mods[:3]
    if imgs and imgs[0]:
        item["icon"] = norm_icon(imgs[0])
    item["nameEn"] = slug_name(item["url"])
    return item


def carry_over(items):
    """예전 카탈로그에는 있었는데 새 목록 페이지에 빠진 항목을 페이지가 살아 있으면 다시 넣는다.

    같은 이름이 이미 새 목록에 있으면(주소만 바뀐 경우) 넣지 않는다.
    보조 젬은 1.0에서 등급(I·II·III)이 한 젬으로 합쳐져 예전 이름이 사라진 것이라 넣지 않는다.
    """
    if not OUT.is_file():
        return items
    try:
        prev = json.loads(OUT.read_text(encoding="utf-8"))
    except (ValueError, OSError):
        return items
    keep = {"unique", "skill_gem", "currency", "weapon", "armour", "jewellery", "rune", "ascendancy"}
    urls = {i["url"] for i in items}
    names = {i["name"] for i in items}
    added = []
    for old in prev.get("items") or []:
        if old.get("cat") not in keep or old.get("url") in urls:
            continue
        if old.get("name") in names:
            continue
        try:
            item = parse_item_page(old["url"], old)
        except Exception:  # noqa: BLE001 — 없는 주소·시간 초과는 보충하지 않고 넘긴다
            continue
        if not item or item["name"] in names:
            continue
        names.add(item["name"])
        urls.add(item["url"])
        added.append(item)
    if added:
        print(f"예전 목록에서 {len(added)}건 보충")
    return items + added


def fill_korean_names(items):
    """사이트가 아직 한글로 옮기지 않은 이름은 예전 카탈로그의 한글 이름으로 채운다.

    1.0 목록에는 고유 아이템 몇 개가 영문 이름으로 올라와 있다(Aerisvane's Wings 등).
    같은 주소에 예전 한글 이름이 남아 있으면 그것을 쓴다.
    """
    if not OUT.is_file():
        return items
    try:
        prev = json.loads(OUT.read_text(encoding="utf-8"))
    except (ValueError, OSError):
        return items
    old = {i.get("url"): i.get("name") or "" for i in prev.get("items") or []}

    def hangul(text):
        return any("\uac00" <= ch <= "\ud7a3" for ch in text)

    filled = 0
    for item in items:
        if hangul(item["name"]):
            continue
        alt = old.get(item["url"]) or ""
        if hangul(alt):
            item["name"] = alt
            filled += 1
    if filled:
        print(f"영문으로 남은 이름 {filled}건을 예전 한글 이름으로 채움")
    return items


def main():
    started = time.time()
    items = []

    for cat, label, slug in [("skill_gem", "스킬 젬", "Skill_Gems"),
                             ("support_gem", "보조 젬", "Support_Gems")]:
        page_items = parse_gem_page(cat, label, slug)
        items.extend(page_items)
        print(f"{label}: {len(page_items)}")

    for cat, label, slug in [("unique", "유니크 아이템", "Unique_item"),
                             ("currency", "화폐", "Currency"),
                             ("keyword", "키워드", "Keywords")]:
        page_items = parse_card_page(cat, label, slug)
        items.extend(page_items)
        print(f"{label}: {len(page_items)}")

    page_items = parse_stackable_currency()
    items.extend(page_items)
    print(f"화폐(중첩 가능): {len(page_items)}")

    page_items = parse_lineage_supports()
    items.extend(page_items)
    print(f"혈통 보조 젬: {len(page_items)}")

    for cat, label in [("weapon", "무기"), ("armour", "방어구"),
                       ("jewellery", "장신구"), ("rune", "룬")]:
        page_items = parse_item_class_pages(cat, label, ITEM_CLASS_PAGES[cat])
        items.extend(page_items)
        print(f"{label}: {len(page_items)}")

    gems = [i for i in items if i["cat"] in ("skill_gem", "support_gem") and i.get("hover")]
    print(f"보강할 젬: {len(gems)}")
    with ThreadPoolExecutor(max_workers=12) as pool:
        list(pool.map(enrich_gem, gems))

    asc = parse_ascendancy()
    items = [i for i in items if i["cat"] != "ascendancy"] + asc
    print(f"전직·직업: {len(asc)}")

    items = carry_over(items)
    items = fill_korean_names(items)

    legacy = [i for i in items if i["cat"] == "unique"]
    for item in legacy:
        if not item["tags"]:
            item["tags"] = ["유니크"]

    seen = set()
    unique_items = []
    # 부적(탈리스만)은 목걸이처럼 차는 오프핸드라 앱에서는 무기로 세지 않는다.
    talisman_bases = {i["name"] for i in items if i.get("cat") == "weapon" and "부적" in (i.get("tags") or [])}
    for item in items:
        if "DNT" in item["name"] or "[UNUSED]" in item["name"]:
            continue
        item["tags"] = [TAG_KO.get(t, t) for t in item["tags"]]
        tags = item["tags"]
        if item["cat"] == "unique" and item.get("meta") in talisman_bases and "무기" in tags:
            tags = [t for t in tags if t != "무기"] + ["기타"]
        if "1.0" in tags:
            tags = [t for t in tags if t != "1.0"] + ["1.0"]
        if item["cat"] == "unique" and not any(t in ("무기", "방어구", "기타", "특수") for t in tags):
            if any(t in WEAPON_TAGS for t in tags):
                tags = ["무기"] + tags
            elif any(t in ("갑옷", "투구", "장갑", "장화") for t in tags):
                tags = ["방어구"] + tags
            else:
                tags = ["기타"] + tags
        item["tags"] = tags
        if not item["nameEn"]:
            item["nameEn"] = slug_name(item["url"])
        key = (item["cat"], item["url"])
        if key in seen:
            continue
        seen.add(key)
        item.pop("hover", None)
        unique_items.append(item)

    counts = {}
    for item in unique_items:
        counts[item["catLabel"]] = counts.get(item["catLabel"], 0) + 1

    payload = {
        "source": "https://poe2db.tw/kr/",
        "fetchedAt": date.today().isoformat(),
        "total": len(unique_items),
        "counts": counts,
        "items": unique_items,
    }
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    size = OUT.stat().st_size
    print(f"{OUT} · {len(unique_items)}건 · {size / 1024 / 1024:.2f}MB · {time.time() - started:.0f}s")
    print(counts)


if __name__ == "__main__":
    sys.exit(main())
