package com.sunuhwi.poe2dbkr

/**
 * 스킬 젬·보조 젬의 인게임 툴팁 자료.
 *
 * 선우휘님 요청(2026-12-09): 스킬 설명을 보려고 누르면 poe2db 웹페이지로 넘어가던 것을 없애고,
 * 게임 안에서 젬 위에 마우스를 올렸을 때처럼 어두운 창에 이름·태그·설명·수치를 보여 준다.
 * 설명에 나오는 키워드(공격·물리 피해·기절 축적 …)에는 점선 밑줄을 긋고, 누르면 그 키워드의
 * 설명이 검은 카드로 뜬다.
 *
 * 이 파일은 안드로이드 화면 코드 없이 자료만 다룬다 (단위 시험에서 그대로 돌린다).
 * 화면은 [GemTooltipView]가 그린다.
 */
object GemTooltip {

    /** 카탈로그에서 젬으로 보는 분류 */
    private val GEM_CATEGORIES = setOf("skill_gem", "support_gem")

    fun isGem(item: CatalogItem): Boolean = item.cat in GEM_CATEGORIES

    /**
     * 툴팁에 그대로 찍는 자료.
     *
     * @param meta 레벨·소모·공격 피해처럼 이름 아래에 작게 붙는 줄
     * @param stats 파란색으로 찍는 효과 수치 줄
     * @param quality `퀄리티로 인한 추가 효과:` 아래로 따로 빼는 줄
     */
    data class Card(
        val name: String,
        val nameEn: String,
        val icon: String,
        val kindLabel: String,
        val tags: List<String>,
        val meta: String,
        val summary: String,
        val stats: List<String>,
        val quality: List<String>,
        val support: Boolean,
    )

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

    /** 젬 하나를 툴팁 자료로 옮긴다. 설명이 비어 있는 젬은 빈 줄로 남긴다. */
    fun card(item: CatalogItem): Card {
        val all = item.stats.map { plain(it) }.filter { it.isNotEmpty() }.distinct()
        // 게임 툴팁은 퀄리티로 붙는 효과를 구분선 아래에 따로 적는다.
        val quality = all.filter { it.startsWith("퀄리티로 인한") }
        val stats = all - quality.toSet()
        return Card(
            name = plain(item.name),
            nameEn = plain(item.nameEn),
            icon = item.icon,
            kindLabel = if (item.catLabel.isNotBlank()) item.catLabel else if (item.cat == "support_gem") "보조 젬" else "스킬 젬",
            tags = item.tags.map { plain(it) }.filter { it.isNotEmpty() },
            meta = plain(item.meta),
            summary = plain(item.summary),
            stats = stats,
            quality = quality,
            support = item.cat == "support_gem",
        )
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
