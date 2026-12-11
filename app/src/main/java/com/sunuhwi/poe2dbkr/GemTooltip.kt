package com.sunuhwi.poe2dbkr

/**
 * 카탈로그 항목의 인게임식 설명창 자료.
 *
 * 선우휘님 요청(2026-12-09): 스킬 설명을 보려고 누르면 poe2db 웹페이지로 넘어가던 것을 없애고,
 * 게임 안에서 젬 위에 마우스를 올렸을 때처럼 어두운 창에 이름·태그·설명·수치를 보여 준다.
 * 설명에 나오는 키워드(공격·물리 피해·기절 축적 …)에는 점선 밑줄을 긋고, 누르면 그 키워드의
 * 설명이 검은 카드로 뜬다.
 *
 * 2026-12-11: 같은 창을 스킬 젬뿐 아니라 아이템·유니크·화폐·룬·직업·전직·키워드까지
 * 카탈로그의 모든 항목에 쓴다. 직업·전직은 자기 설명이 비어 있어서, 같은 카탈로그의
 * 전직 패시브를 모아 이름과 효과를 대신 채운다.
 *
 * 이 파일은 안드로이드 화면 코드 없이 자료만 다룬다 (단위 시험에서 그대로 돌린다).
 * 화면은 [GemTooltipView]가 그린다.
 */
object GemTooltip {

    /** 카탈로그에서 젬으로 보는 분류 */
    private val GEM_CATEGORIES = setOf("skill_gem", "support_gem")

    fun isGem(item: CatalogItem): Boolean = item.cat in GEM_CATEGORIES

    /** 설명창 이름 줄의 색과 바닥글을 고르는 데 쓰는 항목 종류 */
    enum class Kind { SKILL, SUPPORT, WEAPON, ARMOUR, JEWELLERY, RUNE, CURRENCY, UNIQUE, CLASS, ASCENDANCY, PASSIVE, KEYWORD, OTHER }

    fun kindOf(item: CatalogItem): Kind = when (item.cat) {
        "skill_gem" -> Kind.SKILL
        "support_gem" -> Kind.SUPPORT
        "weapon" -> Kind.WEAPON
        "armour" -> Kind.ARMOUR
        "jewellery" -> Kind.JEWELLERY
        "rune" -> Kind.RUNE
        "currency" -> Kind.CURRENCY
        "unique" -> Kind.UNIQUE
        "keyword" -> Kind.KEYWORD
        "ascendancy" -> when {
            item.tags.any { it == "직업" } -> Kind.CLASS
            item.tags.any { it == "전직" } -> Kind.ASCENDANCY
            else -> Kind.PASSIVE
        }
        else -> Kind.OTHER
    }

    /**
     * 툴팁에 그대로 찍는 자료.
     *
     * @param meta 레벨·소모·공격 피해처럼 이름 아래에 작게 붙는 줄
     * @param stats 파란색으로 찍는 효과 수치 줄
     * @param quality `퀄리티로 인한 추가 효과:` 아래로 따로 빼는 줄
     * @param sections 수치 아래에 이름과 설명을 늘어놓는 묶음 (전직 패시브·전직 목록)
     */
    data class Card(
        val name: String,
        val nameEn: String,
        val icon: String,
        val kind: Kind,
        val kindLabel: String,
        val tags: List<String>,
        val meta: String,
        val summary: String,
        val stats: List<String>,
        val quality: List<String>,
        val sections: List<Section>,
    ) {
        val support: Boolean get() = kind == Kind.SUPPORT
    }

    /** 묶음 하나 — 제목 아래에 [rows]가 이어진다. */
    data class Section(val title: String, val rows: List<Row>)

    /** 묶음 안의 한 줄 — [text]가 비면 이름만 찍는다. */
    data class Row(val title: String, val text: String = "")

    /** `[Life|생명력]` 같은 원문 표시를 화면에 보이는 글자로 바꾼다. */
    private val MARKUP_PAIR = Regex("""\[[^\[\]|]*\|([^\[\]]*)]""")
    private val MARKUP_PLAIN = Regex("""\[([^\[\]|]*)]""")

    /** 게임에 쓰지 않는 표시 — 원문에 남아 있어도 화면에는 내보내지 않는다. */
    private const val UNUSED_MARK = "[DNT-UNUSED]"

    fun plain(text: String): String = text
        .replace('\u00A0', ' ')
        .replace(UNUSED_MARK, " ")
        .replace(MARKUP_PAIR, "$1")
        .replace(MARKUP_PLAIN, "$1")
        // 짝이 빠진 괄호는 긁어 온 자료의 흔적이라 지운다 (예: "저주 스킬]이 주위의 오라")
        .replace("[", "")
        .replace("]", "")
        .replace(Regex("""\s{2,}"""), " ")
        .trim()

    /**
     * 항목 하나를 툴팁 자료로 옮긴다.
     *
     * @param ascendancies 직업·전직·전직 패시브를 서로 이어 주는 색인.
     *   비워 두면 카탈로그에 적힌 이름만 가지고 만든다.
     */
    fun card(item: CatalogItem, ascendancies: AscendancyIndex = AscendancyIndex.EMPTY): Card {
        val kind = kindOf(item)
        val all = item.stats.map { plain(it) }.filter { it.isNotEmpty() }.distinct()
        // 게임 툴팁은 퀄리티로 붙는 효과를 구분선 아래에 따로 적는다.
        val quality = all.filter { it.startsWith("퀄리티로 인한") }
        val stats = when (kind) {
            // 전직 패시브의 "캐릭터: 워리어"는 효과가 아니라 소속이라 이름 줄로 보낸다
            Kind.PASSIVE -> all.filter { it !in quality && !it.startsWith("캐릭터:") }
            else -> all - quality.toSet()
        }
        val summary = plain(item.summary)
        val meta = plain(item.meta)
        val sections = when (kind) {
            Kind.ASCENDANCY -> ascendancySection(item, ascendancies)
            Kind.CLASS -> classSection(item, ascendancies)
            Kind.PASSIVE -> siblingSection(item, ascendancies)
            else -> emptyList()
        }
        val body = when {
            // 전직 패시브의 설명 줄은 소속뿐이라 이름 아래 줄로 이미 적었다
            kind == Kind.PASSIVE -> ""
            kind == Kind.ASCENDANCY && summary.isBlank() && ascendancies.passives(item.name).isEmpty() ->
                NO_ASCENDANCY_PASSIVE
            kind == Kind.CLASS && ascendancies.ascendancies(item.name).isEmpty() ->
                NO_ASCENDANCY_CLASS
            summary.isNotBlank() || stats.isNotEmpty() || quality.isNotEmpty() || sections.isNotEmpty() ->
                summary
            // 긁어 온 자료에 수치가 비어 있는 기본형 아이템도 있다
            else -> NO_DETAIL
        }
        return Card(
            name = plain(item.name),
            nameEn = plain(item.nameEn),
            icon = item.icon,
            kind = kind,
            kindLabel = kindLabel(item, kind),
            tags = item.tags.map { plain(it) }.filter { it.isNotEmpty() },
            meta = when (kind) {
                Kind.PASSIVE -> ownerLine(summary)
                Kind.ASCENDANCY -> ascendancies.classOf(item.name)
                Kind.CLASS -> classMeta(item, ascendancies)
                else -> meta
            },
            summary = body,
            stats = stats,
            quality = quality,
            sections = sections,
        )
    }

    /** 직업·전직·전직 패시브는 이름 줄에 무엇인지 밝혀 적는다. */
    private fun kindLabel(item: CatalogItem, kind: Kind): String = when (kind) {
        Kind.CLASS -> "직업"
        Kind.ASCENDANCY -> "전직"
        Kind.PASSIVE -> "전직 패시브"
        else -> when {
            item.catLabel.isNotBlank() -> plain(item.catLabel)
            kind == Kind.SUPPORT -> "보조 젬"
            kind == Kind.SKILL -> "스킬 젬"
            else -> ""
        }
    }

    /** "전직: 타이탄 · 캐릭터: 워리어" → "타이탄 · 워리어" */
    private fun ownerLine(summary: String): String {
        val (ascendancy, className) = AscendancyIndex.owner(summary)
        return listOf(ascendancy, className).filter { it.isNotEmpty() }.joinToString(" · ")
    }

    /** 직업 카드의 이름 아래 줄 — 전직이 몇 종인지 */
    private fun classMeta(item: CatalogItem, ascendancies: AscendancyIndex): String {
        val count = ascendancies.ascendancies(item.name).size
        return if (count > 0) "전직 ${count}종" else ""
    }

    /** 전직 카드 — 이 전직의 패시브 이름과 핵심 효과를 모아 보여 준다. */
    private fun ascendancySection(item: CatalogItem, ascendancies: AscendancyIndex): List<Section> {
        val passives = ascendancies.passives(item.name)
        if (passives.isEmpty()) return emptyList()
        val rows = passives.map { passive ->
            Row(
                title = plain(passive.name),
                text = effectOf(passive),
            )
        }
        return listOf(Section("전직 패시브 ${passives.size}개", rows))
    }

    /** 직업 카드 — 이 직업으로 갈 수 있는 전직과 그 특징을 한 줄씩 */
    private fun classSection(item: CatalogItem, ascendancies: AscendancyIndex): List<Section> {
        val list = ascendancies.ascendancies(item.name)
        if (list.isEmpty()) return emptyList()
        val rows = list.map { ascendancy ->
            val passives = ascendancies.passives(ascendancy.name)
            val text = if (passives.isEmpty()) {
                NO_ASCENDANCY_SHORT
            } else {
                "패시브 ${passives.size}개 · " + passives.take(3).joinToString(" · ") { plain(it.name) }
            }
            Row(title = plain(ascendancy.name), text = text)
        }
        return listOf(Section("전직", rows))
    }

    /** 전직 패시브 카드 — 같은 전직의 다른 패시브 이름을 곁들인다. */
    private fun siblingSection(item: CatalogItem, ascendancies: AscendancyIndex): List<Section> {
        val (ascendancy, _) = AscendancyIndex.owner(item.summary)
        val siblings = ascendancies.passives(ascendancy)
            .filter { it.url != item.url }
        if (siblings.isEmpty()) return emptyList()
        return listOf(
            Section(
                title = "${ascendancy}의 다른 패시브 ${siblings.size}개",
                rows = siblings.map { Row(plain(it.name)) },
            )
        )
    }

    /** 패시브 한 줄의 효과 — "캐릭터: 워리어"처럼 소속만 적은 줄은 뺀다. */
    private fun effectOf(passive: CatalogItem): String = passive.stats
        .map { plain(it) }
        .filter { it.isNotEmpty() && !it.startsWith("캐릭터:") }
        .distinct()
        .joinToString(" · ")

    private const val NO_ASCENDANCY_PASSIVE = "아직 공개된 전직 패시브가 없습니다."
    private const val NO_ASCENDANCY_CLASS = "아직 공개된 전직 정보가 없습니다."
    private const val NO_ASCENDANCY_SHORT = "아직 공개된 패시브가 없습니다."
    private const val NO_DETAIL = "poe2db에 아직 상세 정보가 없습니다."
}

/**
 * 전직·직업·전직 패시브를 서로 이어 주는 색인.
 *
 * 카탈로그의 전직 패시브는 설명 첫머리에 `전직: 타이탄 · 캐릭터: 워리어`처럼 소속을 적어 둔다.
 * 이 한 줄로 직업 → 전직 → 패시브가 이어지므로, 자기 설명이 비어 있는 직업·전직 카드도
 * 무엇을 하는지 보여 줄 수 있다.
 *
 * 아직 패시브가 하나도 없는 전직(심연의 리치)은 아이콘 이름으로 직업을 찾는다.
 * 직업 아이콘이 `IconIntFour`, 그 전직 아이콘이 `IconIntFour_Witch3b`처럼 앞머리를 같이 쓰기 때문이다.
 */
class AscendancyIndex private constructor(
    private val passivesByAscendancy: Map<String, List<CatalogItem>>,
    private val ascendanciesByClass: Map<String, List<CatalogItem>>,
    private val classByAscendancy: Map<String, String>,
) {

    fun passives(ascendancy: String): List<CatalogItem> =
        passivesByAscendancy[key(ascendancy)].orEmpty()

    fun ascendancies(className: String): List<CatalogItem> =
        ascendanciesByClass[key(className)].orEmpty()

    /** 이 전직이 속한 직업 이름 (모르면 빈 글자) */
    fun classOf(ascendancy: String): String =
        classByAscendancy[key(ascendancy)].orEmpty()

    companion object {

        val EMPTY = AscendancyIndex(emptyMap(), emptyMap(), emptyMap())

        /** "전직: 타이탄 · 캐릭터: 워리어" → (타이탄, 워리어) */
        fun owner(summary: String): Pair<String, String> {
            var ascendancy = ""
            var className = ""
            GemTooltip.plain(summary).split("·").forEach { piece ->
                val text = piece.trim()
                when {
                    text.startsWith("전직:") -> ascendancy = text.removePrefix("전직:").trim()
                    text.startsWith("캐릭터:") -> className = text.removePrefix("캐릭터:").trim()
                }
            }
            return ascendancy to className
        }

        fun of(items: List<CatalogItem>): AscendancyIndex {
            val classes = items.filter { it.cat == "ascendancy" && it.tags.any { tag -> tag == "직업" } }
            val ascendancies = items.filter { it.cat == "ascendancy" && it.tags.any { tag -> tag == "전직" } }
            val passiveItems = items.filter {
                it.cat == "ascendancy" && it.tags.any { tag -> tag == "전직 패시브" }
            }

            val passives = LinkedHashMap<String, MutableList<CatalogItem>>()
            val classByAscendancy = LinkedHashMap<String, String>()
            passiveItems.forEach { passive ->
                val (ascendancy, className) = owner(passive.summary)
                if (ascendancy.isEmpty()) return@forEach
                passives.getOrPut(ascendancy) { ArrayList() }.add(passive)
                if (className.isNotEmpty()) classByAscendancy.putIfAbsent(ascendancy, className)
            }

            // 패시브가 아직 없는 전직은 아이콘 앞머리로 직업을 찾는다.
            val classIcons = classes
                .mapNotNull { cls -> iconBase(cls.icon)?.let { base -> base to cls.name } }
                .sortedByDescending { it.first.length }
            ascendancies.forEach { ascendancy ->
                if (classByAscendancy.containsKey(ascendancy.name)) return@forEach
                val icon = iconBase(ascendancy.icon) ?: return@forEach
                val owner = classIcons.firstOrNull { (base, _) -> icon.startsWith(base + "_") }
                if (owner != null) classByAscendancy[ascendancy.name] = owner.second
            }

            val byClass = LinkedHashMap<String, MutableList<CatalogItem>>()
            ascendancies.forEach { ascendancy ->
                classByAscendancy[ascendancy.name]?.let { className ->
                    byClass.getOrPut(className) { ArrayList() }.add(ascendancy)
                }
            }

            if (passives.isEmpty() && byClass.isEmpty()) return EMPTY
            return AscendancyIndex(passives, byClass, classByAscendancy)
        }

        private fun key(name: String): String = GemTooltip.plain(name).trim()

        /** 주소에서 파일 이름만 — `…/IconIntFour_Witch3b.webp` → `IconIntFour_Witch3b` */
        private fun iconBase(url: String): String? =
            url.substringAfterLast('/').substringBefore('.').ifBlank { null }
    }
}

/** 글에서 찾아낸 키워드 하나 — [start]는 글자 시작 위치, [end]는 끝 다음 위치 */
data class KeywordHit(val start: Int, val end: Int, val name: String)

/**
 * 카탈로그의 키워드 766건(이름 756가지)을 글에서 찾아 주는 사전.
 *
 * 게임처럼 **긴 이름을 먼저** 맞춘다: `물리 피해`가 있으면 그 안의 `물리`를 따로 긋지 않고,
 * `기절 축적`이 있으면 `기절`만 긋지 않는다. 한 글자 키워드(힘·검·활…)는 낱말로 선 자리에서만
 * 맞춘다 — `힘없이`의 `힘`에 밑줄이 그이지 않게.
 */
class KeywordIndex private constructor(
    private val summaries: Map<String, String>,
    private val pattern: Regex?,
) {

    val names: List<String> get() = summaries.keys.toList()

    val size: Int get() = summaries.size

    fun summary(name: String): String? = summaries[name]

    fun find(text: String): List<KeywordHit> {
        val regex = pattern ?: return emptyList()
        if (text.isEmpty()) return emptyList()
        val hits = ArrayList<KeywordHit>(4)
        for (match in regex.findAll(text)) {
            if (match.value.isEmpty()) continue
            hits += KeywordHit(match.range.first, match.range.last + 1, match.value)
        }
        return hits
    }

    companion object {

        val EMPTY = KeywordIndex(emptyMap(), null)

        /** 한 글자 키워드는 낱말로 선 자리에서만 (앞뒤가 한글이 아닐 때) 맞춘다. */
        private const val HANGUL = "\uAC00-\uD7A3"

        fun of(items: List<CatalogItem>): KeywordIndex = ofEntries(
            items.filter { it.cat == "keyword" }.map { it.name to it.summary }
        )

        fun ofEntries(entries: List<Pair<String, String>>): KeywordIndex {
            val summaries = LinkedHashMap<String, String>()
            entries.forEach { (rawName, rawSummary) ->
                val name = GemTooltip.plain(rawName)
                val summary = GemTooltip.plain(rawSummary)
                if (name.isBlank() || summary.isBlank()) return@forEach
                summaries.putIfAbsent(name, summary)
            }
            if (summaries.isEmpty()) return EMPTY
            val alternatives = summaries.keys
                .sortedWith(compareByDescending<String> { it.length }.thenBy { it })
                .map { name ->
                    val escaped = Regex.escape(name)
                    if (name.length == 1) {
                        "(?<![$HANGUL])$escaped(?![$HANGUL])"
                    } else {
                        escaped
                    }
                }
            val pattern = runCatching { Regex(alternatives.joinToString("|")) }.getOrNull()
            return KeywordIndex(summaries, pattern)
        }
    }
}
