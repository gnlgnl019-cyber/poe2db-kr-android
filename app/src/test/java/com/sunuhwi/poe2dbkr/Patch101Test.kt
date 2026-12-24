package com.sunuhwi.poe2dbkr

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * PoE2 1.0.1 (+ Hotfix 1~3) 패치 반영 확인.
 *
 * 카탈로그에 1.0.1 신규 보조 젬·고유 아이템·목걸이·화폐와 갱신된 스킬 수치가 들어왔는지,
 * 홈 배너·패치노트 화면이 1.0.1 기준으로 바뀌었는지 실제 자산 파일을 읽어 확인한다.
 */
class Patch101Test {

    private val catalog: List<CatalogItem> by lazy {
        val root = JSONObject(File("src/main/assets/poe2db_kr.json").readText())
        val items = root.optJSONArray("items") ?: return@lazy emptyList()
        (0 until items.length()).mapNotNull { index ->
            val obj = items.optJSONObject(index) ?: return@mapNotNull null
            fun strings(name: String): List<String> {
                val array = obj.optJSONArray(name) ?: return emptyList()
                return (0 until array.length()).map { array.optString(it) }
            }
            CatalogItem(
                name = obj.optString("name"),
                nameEn = obj.optString("nameEn"),
                cat = obj.optString("cat"),
                catLabel = obj.optString("catLabel"),
                tags = strings("tags"),
                summary = obj.optString("summary"),
                meta = obj.optString("meta"),
                stats = strings("stats"),
                icon = obj.optString("icon"),
                url = obj.optString("url"),
            )
        }
    }

    private fun find(cat: String, nameEn: String): CatalogItem? =
        catalog.firstOrNull { it.cat == cat && it.nameEn.replace("’", "'") == nameEn }

    private val strings: String by lazy { File("src/main/res/values/strings.xml").readText() }

    @Test
    fun catalogCarriesThe101SupportsAndItems() {
        val toxic = find("support_gem", "Toxic Residue")
        val fragments = find("support_gem", "Scattered Fragments")
        assertNotNull("맹독성 찌꺼기(Toxic Residue)가 없다", toxic)
        assertNotNull("흩어진 파편(Scattered Fragments)이 없다", fragments)
        assertEquals("맹독성 찌꺼기", toxic!!.name)
        assertEquals("흩어진 파편", fragments!!.name)
        assertTrue("맹독성 찌꺼기 설명이 비었다", toxic.summary.isNotBlank())
        assertTrue("흩어진 파편 설명이 비었다", fragments.summary.isNotBlank())

        // 드롭이 열린 고유 3종
        assertEquals("금을 빚는 자", find("unique", "Goldshaper")?.name)
        assertEquals("관문파괴자", find("unique", "Gatecrasher")?.name)
        assertEquals("잘라틀의 노여움", find("unique", "Zalatls Ire")?.name)

        // 새 목걸이 2종·혈귀 정수 2종
        assertEquals("풍부한 진홍색 목걸이", find("jewellery", "Enriched Crimson Amulet")?.name)
        assertEquals("풍부한 혈석 목걸이", find("jewellery", "Enriched Bloodstone Amulet")?.name)
        assertEquals("혈귀의 정수", find("currency", "Essence of the Sanguar")?.name)
        assertEquals("혈속박 정수", find("currency", "Bloodbound Essence")?.name)

        // 1.0.1에 바뀐 스킬 — 역병의 전령 중독 확산 3~5체가 데이터에 들어왔는지
        val plague = find("skill_gem", "Herald of Plague")
        assertNotNull(plague)
        val plagueText = (plague!!.stats + plague.summary).joinToString(" ")
        assertTrue("역병의 전령 중독 확산 3~5체가 반영되지 않았다: $plagueText", plagueText.contains("3—5") || plagueText.contains("3-5"))
        // 보조 젬·스킬 이름이 사이트 갱신 표기로 들어왔는지 (1.0.1 변경 대상)
        assertEquals("다중 덫", find("support_gem", "Multitrap")?.name)
        assertEquals("회오리바람", find("skill_gem", "Cyclone")?.name)
        assertEquals("그림자 환상", find("skill_gem", "Shadow Illusion")?.name)
        assertEquals("폭풍사냥", find("skill_gem", "Stormhunt")?.name)
        // 1.0.1 키워드 '내장 적출 추가 타격'
        assertTrue("내장 적출 추가 타격 키워드가 없다", catalog.any { it.cat == "keyword" && it.nameEn == "Eviscerate Additional Strikes" })
    }

    @Test
    fun patchNotesAssetIs101WithHotfixes() {
        val file = File("src/main/assets/${PatchNotes.ASSET}")
        assertTrue("1.0.1 패치노트 자산이 없다: ${file.absolutePath}", file.isFile)
        assertEquals("patch_notes_1_0_1.md", PatchNotes.ASSET)
        assertFalse("예전 1.0.0 패치노트가 남았다", File("src/main/assets/patch_notes_1_0_0.md").exists())
        val doc = PatchNotes.parse(file.readText())
        println("[PATCH101] ${doc.title} · 절 ${doc.sections.size}개")
        assertTrue("제목이 1.0.1이 아니다: ${doc.title}", doc.title.contains("1.0.1"))
        assertTrue("절이 20개를 넘어야 한다: ${doc.sections.size}", doc.sections.size >= 20)
        val titles = doc.sections.map { it.title }
        assertTrue("Hotfix 1 절이 없다", titles.any { it.startsWith("18. 1.0.1 Hotfix 1") })
        assertTrue("Hotfix 3 절이 없다", titles.any { it.startsWith("19. 1.0.1 Hotfix 3") })
        assertTrue("전체 본문에 Hotfix 3가 없다", PatchNotes.textOf(doc.sections.first { it.title.startsWith("19. 1.0.1 Hotfix 3") }).contains("연쇄 투사체"))
        PatchNotes.CARDS.forEach { card ->
            val sections = PatchNotes.sectionsFor(doc, PatchNotes.prefixes(stringOf("values", card.sectionRes)))
            assertTrue("카드가 절을 못 찾음: ${card.titleRes}", sections.isNotEmpty())
        }
    }

    @Test
    fun homeBannerAndStringsAre101() {
        assertTrue("홈 배지가 1.0.1이 아니다", strings.contains("<string name=\"patch_badge\">LATEST PATCH · 1.0.1</string>"))
        assertFalse("옛 1.0.0 배지가 남았다", strings.contains("LATEST PATCH · 1.0.0"))
        assertTrue(strings.contains("patch_banner_title\">Path of Exile 2 : 1.0.1 패치노트<"))
        assertTrue(strings.contains("patch_open_full\">1.0.1 전체 패치노트 전문 보기<"))
        assertTrue(strings.contains("patch_notes_title\">1.0.1 전체 패치노트<"))
        assertTrue("배너 부제에 핫픽스가 없다", strings.contains("Hotfix 1~3"))
        val activity = File("src/main/java/com/sunuhwi/poe2dbkr/MainActivity.kt").readText()
        assertTrue("원문 주소가 1.0.1이 아니다", activity.contains("https://poe2db.tw/kr/Version_1.0.1"))
        assertFalse("원문 주소에 1.0.0이 남았다", activity.contains("Version_1.0.0"))
    }

    @Test
    fun simulationRelevant101SkillsMapToTheirMotions() {
        // 1.0.1에 손댄 스킬들이 각자의 모션으로 분류되는지 (회오리바람·내장 적출 등)
        assertEquals(SkillMotion.CYCLONE, SkillMotions.detect("회오리바람"))
        assertEquals(SkillMotion.FLICKER, SkillMotions.detect("내장 적출"))
        assertTrue(SkillProfiles.ofNames("Eviscerate", "내장 적출").form == SkillForm.STRIKE)
        assertTrue(SkillProfiles.ofNames("Herald of Plague", "역병의 전령").element == SkillElement.CHAOS)
        assertTrue(SkillProfiles.ofNames("Blade Vortex", "칼날 소용돌이").form == SkillForm.BLADE_VORTEX ||
            SkillProfiles.ofNames("Blade Vortex", "칼날 소용돌이").form == SkillForm.WHIRL)
    }

    private fun stringOf(name: String, res: Int): String {
        val key = R.string::class.java.fields.firstOrNull {
            it.type == Int::class.javaPrimitiveType && it.getInt(null) == res
        }?.name ?: return ""
        val match = Regex("<string name=\"$key\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL).find(strings) ?: return ""
        return match.groupValues[1]
    }
}
