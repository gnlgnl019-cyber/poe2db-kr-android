package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 인게임 젬 툴팁 검증.
 *
 * 1) 카탈로그 항목이 툴팁 자료(이름·태그·설명·수치·퀄리티 줄)로 제대로 옮겨지는지,
 * 2) 설명 속 키워드를 긴 이름부터 맞추고 한 글자 키워드는 낱말일 때만 맞추는지,
 * 3) 앱에 들어 있는 실제 카탈로그(poe2db_kr.json)의 키워드 766건과 젬 1,043종이
 *    빠짐없이 처리되는지 본다.
 */
class GemTooltipTest {

    // ------------------------------------------------------------------ 손으로 적은 자료

    private fun item(
        name: String,
        nameEn: String = "",
        cat: String = "skill_gem",
        tags: List<String> = emptyList(),
        summary: String = "",
        meta: String = "",
        stats: List<String> = emptyList(),
        icon: String = "",
        url: String = "https://poe2db.tw/kr/$nameEn",
    ) = CatalogItem(
        name = name,
        nameEn = nameEn,
        cat = cat,
        catLabel = when (cat) {
            "skill_gem" -> "스킬 젬"
            "support_gem" -> "보조 젬"
            "keyword" -> "키워드"
            else -> "무기"
        },
        tags = tags,
        summary = summary,
        meta = meta,
        stats = stats,
        icon = icon,
        url = url,
    )

    private val leapSlam = item(
        name = "도약 강타",
        nameEn = "Leap Slam",
        tags = listOf("공격", "효과 범위", "근접", "강타", "이동 전용"),
        summary = "공중으로 도약 후 착지하면서 무기로 적들에게 피해를 주고 밀어냅니다. 착지 지점의 적은 바깥으로 밀려납니다.",
        meta = "레벨: (1—20) · 소모: 마나 (14—97)",
        stats = listOf(
            "총 공격 시간 +0.65초, 이동한 거리에 따라 최대+0.5초 추가",
            "쌍수 장착 시 두 무기 모두 30% 감폭한 피해로 명중",
            "기절 축적 (50—88)% 감폭",
            "기절 축적 (50—88)% 감폭",
        ),
        icon = "https://cdn.poe2db.tw/image/Art/2DArt/SkillIcons/BruteLeapSlam.webp",
    )

    // ------------------------------------------------------------------ 툴팁 자료

    @Test
    fun gemOrNot() {
        assertTrue(GemTooltip.isGem(leapSlam))
        assertTrue(GemTooltip.isGem(item(name = "관통", cat = "support_gem")))
        assertFalse(GemTooltip.isGem(item(name = "좁은 철퇴", cat = "weapon")))
        assertFalse(GemTooltip.isGem(item(name = "물리 피해", cat = "keyword")))
    }

    @Test
    fun cardKeepsNameTagsAndMeta() {
        val card = GemTooltip.card(leapSlam)
        assertEquals("도약 강타", card.name)
        assertEquals("Leap Slam", card.nameEn)
        assertEquals(listOf("공격", "효과 범위", "근접", "강타", "이동 전용"), card.tags)
        assertEquals("레벨: (1—20) · 소모: 마나 (14—97)", card.meta)
        assertTrue(card.summary.startsWith("공중으로 도약"))
        assertFalse(card.support)
        assertEquals("스킬 젬", card.kindLabel)
    }

    @Test
    fun cardDropsDuplicateStats() {
        val card = GemTooltip.card(leapSlam)
        assertEquals(3, card.stats.size)
        assertEquals("기절 축적 (50—88)% 감폭", card.stats.last())
    }

    @Test
    fun cardSeparatesQualityLines() {
        val card = GemTooltip.card(
            item(
                name = "시험 젬",
                nameEn = "Test Gem",
                stats = listOf(
                    "(8—224)~(12—336) 화염 피해",
                    "퀄리티로 인한 추가 효과: 효과 범위 (0—20)% 증폭",
                ),
            )
        )
        assertEquals(listOf("(8—224)~(12—336) 화염 피해"), card.stats)
        assertEquals(listOf("퀄리티로 인한 추가 효과: 효과 범위 (0—20)% 증폭"), card.quality)
    }

    @Test
    fun cardTurnsMarkupIntoPlainText() {
        val card = GemTooltip.card(
            item(
                name = "앗지리의 성찬식",
                nameEn = "Atziri's Communion",
                cat = "support_gem",
                summary = "보조 대상 스킬이 정신력이 아닌 [Life|생명력]을 점유합니다. [HitDamage|명중]도 봅니다.",
                stats = listOf("[DNT-UNUSED] 보조 대상 스킬이 생명력을 점유"),
            )
        )
        assertEquals(
            "보조 대상 스킬이 정신력이 아닌 생명력을 점유합니다. 명중도 봅니다.",
            card.summary,
        )
        assertEquals(listOf("보조 대상 스킬이 생명력을 점유"), card.stats)
        assertTrue(card.support)
        assertEquals("보조 젬", card.kindLabel)
    }

    // ------------------------------------------------------------------ 키워드 맞추기

    private fun index(vararg entries: Pair<String, String>) =
        KeywordIndex.ofEntries(entries.toList())

    private val sampleIndex = index(
        "공격" to "공격은 보통 장착 중인 무기를 사용해 적에게 직접 피해를 주는 스킬입니다.",
        "근접" to "근접은 가까이 붙어 때리는 공격입니다.",
        "물리 피해" to "물리 피해는 다섯 가지 피해 유형 중 하나입니다.",
        "물리" to "물리 짧은 이름.",
        "기절 축적" to "기절 축적은 강력 기절을 일으키는 수치입니다.",
        "기절" to "기절은 잠깐 움직이지 못하는 상태입니다.",
        "힘" to "힘은 능력치입니다.",
    )

    @Test
    fun longestNameWins() {
        val hits = sampleIndex.find("물리 피해의 80%를 번개 피해로 전환").map { it.name }
        assertEquals(listOf("물리 피해"), hits)
        assertEquals(listOf("기절 축적"), sampleIndex.find("기절 축적 (50—88)% 감폭").map { it.name })
    }

    @Test
    fun keywordInsideParticleIsFound() {
        // 게임처럼 '공격은'·'공격이'처럼 조사가 붙어도 밑줄을 긋는다
        assertEquals(listOf("공격"), sampleIndex.find("공격은 보통 무기를 씁니다").map { it.name })
        assertEquals(listOf("공격", "근접"), sampleIndex.find("공격이 아닙니다 · 근접").map { it.name })
    }

    @Test
    fun oneLetterKeywordNeedsStandaloneWord() {
        assertEquals(listOf("힘"), sampleIndex.find("힘 0 · 민첩 0").map { it.name })
        assertTrue(sampleIndex.find("힘없이 밀려났다").isEmpty())
    }

    @Test
    fun hitsNeverOverlapAndKeepOrder() {
        val text = "공격은 물리 피해를 주고 기절 축적을 쌓습니다. 힘 10."
        val hits = sampleIndex.find(text)
        assertTrue(hits.isNotEmpty())
        var cursor = 0
        hits.forEach { hit ->
            assertTrue("앞 키워드와 겹쳤다: $hit", hit.start >= cursor)
            assertTrue(hit.end > hit.start)
            assertTrue(hit.end <= text.length)
            assertEquals(text.substring(hit.start, hit.end), hit.name)
            cursor = hit.end
        }
    }

    @Test
    fun summaryIsReachableFromHit() {
        val hit = sampleIndex.find("기절 축적").first()
        assertNotNull(sampleIndex.summary(hit.name))
        assertTrue(sampleIndex.summary(hit.name)!!.startsWith("기절 축적은"))
    }

    @Test
    fun noKeywordsMeansNoSpans() {
        val empty = KeywordIndex.ofEntries(emptyList())
        assertEquals(0, empty.size)
        assertTrue(empty.find("공격은 보통 무기를 씁니다").isEmpty())
    }

    // ------------------------------------------------------------------ 실제 카탈로그

    private val catalog: List<CatalogItem> by lazy { readCatalog() }

    /** 테스트용 JSON 배열 → 글 목록 (테스트의 org.json 스텁이 곧 이 타입이다) */
    private fun strings(array: org.json.JSONArray?): List<String> {
        if (array == null) return emptyList()
        val out = ArrayList<String>()
        for (index in 0 until array.length()) {
            val value = array.optString(index)
            if (value.isNotEmpty()) out.add(value)
        }
        return out
    }

    private fun readCatalog(): List<CatalogItem> {
        val raw = File("src/main/assets/poe2db_kr.json").readText()
        val items = JSONObject(raw).optJSONArray("items") ?: return emptyList()
        val result = ArrayList<CatalogItem>(items.length())
        for (index in 0 until items.length()) {
            val obj = items.optJSONObject(index) ?: continue
            result.add(
                CatalogItem(
                    name = obj.optString("name"),
                    nameEn = obj.optString("nameEn"),
                    cat = obj.optString("cat"),
                    catLabel = obj.optString("catLabel"),
                    tags = strings(obj.optJSONArray("tags")),
                    summary = obj.optString("summary"),
                    meta = obj.optString("meta"),
                    stats = strings(obj.optJSONArray("stats")),
                    icon = obj.optString("icon"),
                    url = obj.optString("url"),
                )
            )
        }
        return result
    }

    @Test
    fun realCatalogBringsEveryKeyword() {
        val index = KeywordIndex.of(catalog)
        val keywordItems = catalog.count { it.cat == "keyword" }
        println("[TEST] 키워드 항목 ${keywordItems}건 → 사전 ${index.size}가지")
        assertEquals(766, keywordItems)
        assertTrue("키워드 사전이 비었다", index.size >= 700)
        assertTrue(index.names.all { index.summary(it)!!.isNotBlank() })
    }

    @Test
    fun everyKeywordFindsItself() {
        val index = KeywordIndex.of(catalog)
        val missed = index.names.filter { name ->
            index.find(name).none { it.name == name && it.start == 0 }
        }
        println("[TEST] 자기 이름을 못 찾은 키워드: $missed")
        assertTrue("키워드 이름 매칭이 빠졌다: $missed", missed.isEmpty())
    }

    @Test
    fun leapSlamTagsAndStatsAreLinked() {
        val index = KeywordIndex.of(catalog)
        val card = GemTooltip.card(leapSlam)
        val tagHits = index.find(card.tags.joinToString(" · ")).map { it.name }
        println("[TEST] 도약 강타 태그 키워드: $tagHits")
        assertTrue(tagHits.contains("공격"))
        assertTrue(tagHits.contains("근접"))
        assertTrue(tagHits.contains("강타"))
        assertEquals(listOf("공격"), index.find("공격").map { it.name })
    }

    @Test
    fun realGemStatsAreMatched() {
        val index = KeywordIndex.of(catalog)
        val hits = index.find("물리 피해의 80%를 번개 피해로 전환").map { it.name }
        println("[TEST] 번개 화살 전환 줄 키워드: $hits")
        assertTrue(hits.contains("물리 피해"))
        assertTrue(hits.contains("번개 피해"))
    }

    @Test
    fun everyGemMakesATooltip() {
        val gems = catalog.filter { GemTooltip.isGem(it) }
        println("[TEST] 젬 ${gems.size}종")
        assertTrue(gems.size >= 1000)
        val broken = ArrayList<String>()
        val withMarkup = ArrayList<String>()
        gems.forEach { gem ->
            val card = GemTooltip.card(gem)
            if (card.name.isBlank()) broken += gem.url
            if (card.summary.isBlank() && card.stats.isEmpty()) broken += gem.url
            val texts = listOf(card.summary, card.meta) + card.stats + card.quality + card.tags
            if (texts.any { it.contains('[') || it.contains(']') }) withMarkup += gem.name
        }
        println("[TEST] 이름·설명이 빈 젬: $broken")
        println("[TEST] 표시가 남은 젬: $withMarkup")
        assertTrue("툴팁 자료가 빈 젬: $broken", broken.isEmpty())
        assertTrue("원문 표시가 남았다: $withMarkup", withMarkup.isEmpty())
    }

    @Test
    fun tooltipTextsAreAllMatchedSafely() {
        val index = KeywordIndex.of(catalog)
        catalog.filter { GemTooltip.isGem(it) }.forEach { gem ->
            val card = GemTooltip.card(gem)
            (listOf(card.summary) + card.stats + card.quality).forEach { text ->
                val hits = index.find(text)
                var cursor = 0
                hits.forEach { hit ->
                    assertTrue("${gem.name}: 겹친 키워드 $hit", hit.start >= cursor)
                    cursor = hit.end
                }
            }
        }
    }

    // ------------------------------------------------------------------ 모든 항목

    private val ascendancyIndex: AscendancyIndex by lazy { AscendancyIndex.of(catalog) }

    private fun db(name: String): CatalogItem =
        catalog.first { it.url.substringAfterLast('/') == name }

    @Test
    fun everyCategoryGetsItsOwnKind() {
        val kinds = catalog.map { GemTooltip.kindOf(it) }.toSet()
        assertEquals(
            setOf(
                GemTooltip.Kind.SKILL, GemTooltip.Kind.SUPPORT, GemTooltip.Kind.WEAPON,
                GemTooltip.Kind.ARMOUR, GemTooltip.Kind.JEWELLERY, GemTooltip.Kind.RUNE,
                GemTooltip.Kind.CURRENCY, GemTooltip.Kind.UNIQUE, GemTooltip.Kind.CLASS,
                GemTooltip.Kind.ASCENDANCY, GemTooltip.Kind.PASSIVE, GemTooltip.Kind.KEYWORD,
            ),
            kinds,
        )
        assertEquals(GemTooltip.Kind.CLASS, GemTooltip.kindOf(db("Ranger")))
        assertEquals(GemTooltip.Kind.ASCENDANCY, GemTooltip.kindOf(db("Deadeye")))
        assertEquals(GemTooltip.Kind.PASSIVE, GemTooltip.kindOf(db("Earthbreaker")))
    }

    @Test
    fun everyCatalogItemMakesATooltip() {
        val broken = ArrayList<String>()
        catalog.forEach { item ->
            val card = GemTooltip.card(item, ascendancyIndex)
            if (card.name.isBlank()) broken += item.url
            if (card.summary.isBlank() && card.stats.isEmpty() && card.sections.isEmpty()) broken += item.url
            val texts = listOf(card.summary, card.meta) + card.stats + card.quality + card.tags +
                card.sections.flatMap { section ->
                    listOf(section.title) + section.rows.flatMap { listOf(it.title, it.text) }
                }
            if (texts.any { it.contains('[') || it.contains(']') }) broken += item.url
        }
        println("[TEST] 설명창이 빈 항목: ${broken.size}건 $broken")
        assertTrue("설명창으로 만들지 못한 항목: $broken", broken.isEmpty())
    }

    @Test
    fun gearCardKeepsTheNumbers() {
        val bow = db("Crude_Bow")
        val card = GemTooltip.card(bow, ascendancyIndex)
        assertEquals(GemTooltip.Kind.WEAPON, card.kind)
        assertEquals("무기", card.kindLabel)
        assertEquals("활", card.tags.single())
        assertTrue(card.summary.startsWith("물리 피해"))
        assertEquals(listOf("치명타 명중 확률: 5%", "초당 공격 횟수: 1.2"), card.stats)
        assertFalse(card.support)
        assertTrue(card.sections.isEmpty())
    }

    @Test
    fun baseItemWithoutNumbersSaysSo() {
        val card = GemTooltip.card(db("Ring"), ascendancyIndex)
        assertEquals(GemTooltip.Kind.JEWELLERY, card.kind)
        assertEquals("장신구", card.kindLabel)
        assertTrue(card.summary.contains("상세 정보가 없습니다"))
    }

    @Test
    fun uniqueCardKeepsItsBaseType() {
        val card = GemTooltip.card(db("Frostbreath"), ascendancyIndex)
        assertEquals(GemTooltip.Kind.UNIQUE, card.kind)
        assertEquals("유니크 아이템", card.kindLabel)
        assertEquals("좁은 철퇴", card.meta)
        assertTrue(card.stats.any { it.contains("동결 축적") })
    }

    @Test
    fun keywordCardIsItsOwnDefinition() {
        val keyword = catalog.first { it.cat == "keyword" && it.name == "물리 피해" }
        val card = GemTooltip.card(keyword, ascendancyIndex)
        assertEquals(GemTooltip.Kind.KEYWORD, card.kind)
        assertEquals("키워드", card.kindLabel)
        assertTrue(card.summary.startsWith("물리 피해는"))
        assertTrue(card.stats.isEmpty())
    }

    // ------------------------------------------------------------------ 직업·전직

    @Test
    fun ascendancyIndexJoinsClassesAndPassives() {
        assertEquals("워리어", ascendancyIndex.classOf("타이탄"))
        assertEquals("위치", ascendancyIndex.classOf("심연의 리치"))
        assertEquals(8, ascendancyIndex.passives("타이탄").size)
        assertEquals(18, ascendancyIndex.passives("스미스 오브 키타바").size)
        assertEquals(
            listOf("데드아이", "패스파인더"),
            ascendancyIndex.ascendancies("레인저").map { it.name },
        )
        assertEquals(
            listOf("인퍼널리스트", "블러드 메이지", "리치", "심연의 리치"),
            ascendancyIndex.ascendancies("위치").map { it.name },
        )
        assertTrue(ascendancyIndex.ascendancies("머라우더").isEmpty())
    }

    @Test
    fun ascendancyCardListsNameAndEffectOfEveryPassive() {
        val card = GemTooltip.card(db("Titan"), ascendancyIndex)
        assertEquals(GemTooltip.Kind.ASCENDANCY, card.kind)
        assertEquals("전직", card.kindLabel)
        assertEquals("워리어", card.meta)
        assertTrue(card.summary.isBlank())
        val section = card.sections.single()
        assertEquals("전직 패시브 8개", section.title)
        assertEquals("대지 분쇄자", section.rows.first().title)
        assertTrue(section.rows.first().text.contains("여진"))
        assertTrue(section.rows.all { it.text.isNotBlank() })
        assertTrue(section.rows.none { it.text.startsWith("캐릭터:") })
    }

    @Test
    fun ascendancyWithoutPassivesSaysSo() {
        val card = GemTooltip.card(db("Abyssal_Lich"), ascendancyIndex)
        assertEquals(GemTooltip.Kind.ASCENDANCY, card.kind)
        assertEquals("위치", card.meta)
        assertTrue(card.sections.isEmpty())
        assertTrue(card.summary.contains("전직 패시브가 없습니다"))
    }

    @Test
    fun classCardListsItsAscendancies() {
        val card = GemTooltip.card(db("Ranger"), ascendancyIndex)
        assertEquals(GemTooltip.Kind.CLASS, card.kind)
        assertEquals("직업", card.kindLabel)
        assertEquals("전직 2종", card.meta)
        val section = card.sections.single()
        assertEquals("전직", section.title)
        assertEquals(listOf("데드아이", "패스파인더"), section.rows.map { it.title })
        assertTrue(section.rows.first().text.startsWith("패시브 8개"))
    }

    @Test
    fun classWithoutAscendanciesSaysSo() {
        val card = GemTooltip.card(db("Marauder"), ascendancyIndex)
        assertEquals(GemTooltip.Kind.CLASS, card.kind)
        assertEquals("", card.meta)
        assertTrue(card.sections.isEmpty())
        assertTrue(card.summary.contains("전직 정보가 없습니다"))
    }

    @Test
    fun passiveCardShowsItsAscendancyAndNeighbours() {
        val card = GemTooltip.card(db("Earthbreaker"), ascendancyIndex)
        assertEquals(GemTooltip.Kind.PASSIVE, card.kind)
        assertEquals("전직 패시브", card.kindLabel)
        assertEquals("타이탄 · 워리어", card.meta)
        assertTrue(card.stats.none { it.startsWith("캐릭터:") })
        assertTrue(card.stats.any { it.contains("여진") })
        val section = card.sections.single()
        assertEquals("타이탄의 다른 패시브 7개", section.title)
        assertTrue(section.rows.none { it.title == "대지 분쇄자" })
        assertTrue(section.rows.all { it.text.isBlank() })
    }

    @Test
    fun tooltipDoesNotNeedTheIndex() {
        // 색인이 없어도 직업·전직 카드는 이름만으로 만들어져야 한다
        val card = GemTooltip.card(db("Deadeye"))
        assertEquals(GemTooltip.Kind.ASCENDANCY, card.kind)
        assertEquals("", card.meta)
        assertTrue(card.summary.contains("전직 패시브가 없습니다"))
    }

    @Test
    fun ascendancyTextsAreMatchedSafely() {
        val index = KeywordIndex.of(catalog)
        catalog.filter { it.cat == "ascendancy" }.forEach { item ->
            val card = GemTooltip.card(item, ascendancyIndex)
            val texts = listOf(card.summary) + card.stats +
                card.sections.flatMap { section -> listOf(section.title) + section.rows.map { it.text } }
            texts.forEach { text ->
                var cursor = 0
                index.find(text).forEach { hit ->
                    assertTrue("${item.name}: 겹친 키워드 $hit", hit.start >= cursor)
                    cursor = hit.end
                }
            }
        }
    }
}
