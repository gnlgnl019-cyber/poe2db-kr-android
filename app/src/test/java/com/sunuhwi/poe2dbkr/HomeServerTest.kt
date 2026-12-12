package com.sunuhwi.poe2dbkr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 홈·패치 화면, 4×3 상단 메뉴, 서버(리그) 선택, 한국어 전용 자원을 확인한다.
 *
 * 화면 코드가 직접 들고 있는 표(메뉴 12칸·서버 매핑·패치 카드)와, 실제로 앱에 들어가는
 * 파일(패치노트·strings.xml·레이아웃)을 함께 읽어 서로 어긋나지 않는지 본다.
 * 앱은 한국어 전용이라 영어·일본어·중국어 자원과 언어 전환 코드가 남아 있지 않은지도 본다.
 */
class HomeServerTest {

    private val baseStrings: Map<String, String> by lazy { readStrings("values") }

    private fun readStrings(folder: String): Map<String, String> {
        val file = File("src/main/res/$folder/strings.xml")
        assertTrue("문자열 파일이 없다: ${file.path}", file.isFile)
        val xml = file.readText()
        return Regex("<string name=\"([^\"]+)\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml)
            .associate { it.groupValues[1] to it.groupValues[2] }
    }

    private fun stringOf(folder: String, res: Int): String {
        val name = R.string::class.java.fields.firstOrNull {
            it.type == Int::class.javaPrimitiveType && it.getInt(null) == res
        }?.name ?: error("문자열 이름을 찾지 못함: $res")
        return readStrings(folder)[name] ?: error("$folder 에 $name 이 없다")
    }

    private fun patchDoc(asset: String): PatchDoc {
        val file = File("src/main/assets/$asset")
        assertTrue("패치노트 파일이 없다: ${file.path}", file.isFile)
        return PatchNotes.parse(file.readText())
    }

    private fun source(file: String): String {
        val target = File("src/main/java/com/sunuhwi/poe2dbkr/$file")
        assertTrue("소스 파일이 없다: ${target.path}", target.isFile)
        return target.readText()
    }

    /** build.gradle.kts 에 남긴 resourceConfigurations 값 */
    private fun resourceConfigurations(): List<String> {
        val gradle = File("build.gradle.kts").readText()
        val line = gradle.lineSequence().firstOrNull { it.contains("resourceConfigurations") }
            ?: error("resourceConfigurations 줄이 없다")
        return Regex("\"([a-z]{2})\"").findAll(line).map { it.groupValues[1] }.toList()
    }

    // ------------------------------------------------------------------ 상단 메뉴

    @Test
    fun menuHasTwelveCellsInFourColumns() {
        val items = DbMenus.items
        assertEquals("상단 메뉴는 12칸", 12, items.size)
        assertEquals("4칸씩 세 줄", 3, DbMenus.rows.size)
        DbMenus.rows.forEach { row -> assertEquals(4, row.size) }
        assertEquals(MenuKind.HOME, items[0].kind)
        assertEquals(MenuKind.ALL, items[1].kind)
        assertEquals("나머지 열 칸은 카탈로그 카테고리", DbMenus.categories.size, items.size - 2)
        assertEquals(DbMenus.categories.map { it.id }, items.drop(2).map { it.categoryId })
        assertEquals(12, items.map { it.label }.toSet().size)
        println("[MENU] " + items.joinToString(" | ") { "${it.kind}/${it.categoryId ?: "-"}" })
    }

    @Test
    fun menuLabelsComeFromStrings() {
        DbMenus.items.forEach { menu ->
            val text = stringOf("values", menu.label)
            assertTrue("메뉴 이름이 비었다: ${menu.label}", text.isNotBlank())
        }
        assertEquals("홈 · 패치", stringOf("values", R.string.menu_home_patch))
        assertEquals("전체 DB", stringOf("values", R.string.menu_all_db))
        assertEquals("9자 이하", true, stringOf("values", R.string.menu_all_db).length <= 8)
    }

    @Test
    fun menuGridIsNotAHorizontalChipRow() {
        val layout = File("src/main/res/layout/pane_list.xml").readText()
        assertFalse("가로 스크롤 칩 줄을 없앴다", layout.contains("HorizontalScrollView"))
        assertFalse("ChipGroup을 쓰지 않는다", layout.contains("ChipGroup"))
        assertTrue("4×3 메뉴 판이 있다", layout.contains("android:id=\"@+id/menuGrid\""))
        assertTrue("홈 화면 판을 품는다", layout.contains("android:id=\"@+id/homePane\""))
        assertTrue("목록 판이 남아 있다", layout.contains("android:id=\"@+id/rvList\""))
    }

    @Test
    fun homeTabIsNamedHomeAndKeepsSixTabs() {
        assertEquals("홈", stringOf("values", R.string.tab_db))
        assertEquals(6, BottomTabs.items.size)
        assertEquals("홈", stringOf("values", BottomTabs.items.first().label))
    }

    // ------------------------------------------------------------------ 서버 매핑

    private fun league(id: String, name: String = id) = MarketLeague(id, name)

    @Test
    fun currentLeagueNeedsAnActiveChallengeLeague() {
        val leagues = listOf(
            league("Standard"),
            league("Hardcore"),
            league("Conquerors of Wraeclast"),
            league("Hardcore Conquerors of Wraeclast"),
        )
        val pick = ServerLeagues.pick(GameServer.CURRENT, leagues)
        assertNotNull(pick)
        assertEquals("Conquerors of Wraeclast", pick!!.league.id)
        assertFalse("챌린지 리그가 있으면 fallback이 아니다", pick.fallback)
    }

    @Test
    fun currentLeagueFallsBackToStandardWhenNotOpenYet() {
        // 실제 poe.ninja PoE2 응답이 지금 이 둘뿐이다.
        val leagues = listOf(league("Standard"), league("Hardcore"))
        val pick = ServerLeagues.pick(GameServer.CURRENT, leagues)
        assertNotNull(pick)
        assertEquals("Standard", pick!!.league.id)
        assertTrue("없는 리그를 대신 쓰면 표시해야 한다", pick.fallback)
        println("[SERVER] 현재 리그 → ${pick.league.id} (fallback=${pick.fallback})")
    }

    @Test
    fun standardAndHardcoreAvoidSsfVariants() {
        val leagues = listOf(
            league("Standard"),
            league("Hardcore"),
            league("SSF Hardcore"),
            league("Conquerors of Wraeclast"),
        )
        assertEquals("Standard", ServerLeagues.pick(GameServer.STANDARD, leagues)?.league?.id)
        assertEquals("Hardcore", ServerLeagues.pick(GameServer.HARDCORE, leagues)?.league?.id)
    }

    @Test
    fun hardcorePrefersThePlainHardcoreLeague() {
        val leagues = listOf(
            league("Standard"),
            league("Hardcore Conquerors of Wraeclast"),
            league("Hardcore"),
        )
        assertEquals("Hardcore", ServerLeagues.pick(GameServer.HARDCORE, leagues)?.league?.id)
    }

    @Test
    fun requestedServerWithoutItsOwnLeagueIsMarkedAsFallback() {
        val leagues = listOf(league("Conquerors of Wraeclast"))
        val pick = ServerLeagues.pick(GameServer.HARDCORE, leagues)
        assertNotNull(pick)
        assertEquals("Conquerors of Wraeclast", pick!!.league.id)
        assertTrue(pick.fallback)
    }

    @Test
    fun emptyLeagueListPicksNothing() {
        assertNull(ServerLeagues.pick(GameServer.CURRENT, emptyList()))
        assertNull(ServerLeagues.pick(GameServer.STANDARD, emptyList()))
        assertNull(ServerLeagues.pick(GameServer.HARDCORE, emptyList()))
    }

    @Test
    fun spinnerLeagueMapsBackToTheServer() {
        val leagues = listOf(
            league("Standard"),
            league("Hardcore"),
            league("Conquerors of Wraeclast"),
        )
        assertEquals(GameServer.CURRENT, ServerLeagues.serverFor("Conquerors of Wraeclast", leagues))
        assertEquals(GameServer.STANDARD, ServerLeagues.serverFor("Standard", leagues))
        assertEquals(GameServer.HARDCORE, ServerLeagues.serverFor("Hardcore", leagues))
        // 어느 서버의 제 리그도 아니면 서버를 바꾸지 않는다.
        assertNull(ServerLeagues.serverFor("SSF Standard", leagues))
    }

    @Test
    fun standardLeagueOnlyListStillMapsSpinnerToStandard() {
        // 챌린지 리그가 아직 없을 때 현재 리그는 Standard를 대신 쓴다. 그때도 스피너의
        // Standard가 '현재 리그'로 둔갑하지 않고 스탠다드로 남아야 한다.
        val leagues = listOf(league("Standard"), league("Hardcore"))
        assertEquals(GameServer.STANDARD, ServerLeagues.serverFor("Standard", leagues))
    }

    @Test
    fun serverChoicesAreSavedAndRestored() {
        GameServer.entries.forEach { server ->
            assertEquals(server, GameServer.of(server.key))
        }
        assertEquals(GameServer.CURRENT, GameServer.of(null))
        assertEquals(GameServer.CURRENT, GameServer.of("없는키"))
    }

    // ------------------------------------------------------------------ 패치노트

    @Test
    fun koreanPatchNotesParseIntoSections() {
        val doc = patchDoc(PatchNotes.ASSET)
        assertTrue("절이 20개를 넘어야 한다: ${doc.sections.size}", doc.sections.size >= 20)
        doc.sections.forEach { section ->
            assertTrue("절 제목이 비었다", section.title.isNotBlank())
            assertTrue("절 본문이 비었다: ${section.title}", PatchNotes.textOf(section).isNotBlank())
        }
        println("[PATCH] ${doc.title} · 절 ${doc.sections.size}개 · 첫 절=${doc.sections.first().title}")
    }

    @Test
    fun everyCardOpensARealSection() {
        val doc = patchDoc(PatchNotes.ASSET)
        PatchNotes.CARDS.forEach { card ->
            val sections = PatchNotes.sectionsFor(
                doc,
                PatchNotes.prefixes(stringOf("values", card.sectionRes)),
            )
            assertTrue("카드가 절을 못 찾음: ${card.titleRes}", sections.isNotEmpty())
            sections.forEach { section ->
                assertTrue("절 본문이 비었다: ${section.title}", PatchNotes.textOf(section).isNotBlank())
            }
        }
    }

    @Test
    fun markdownIsReadIntoTheRightLineKinds() {
        val doc = PatchNotes.parse(
            """
            # 제목

            ## 1. 절 하나

            - 첫 줄
              - 안쪽 줄

            | 항목 | 내용 |
            |---|---|
            | 캠페인 | 액트 5·6 |

            ### 작은 제목

            **굵은** 문단
            """.trimIndent(),
        )
        assertEquals("제목", doc.title)
        assertEquals(1, doc.sections.size)
        val lines = doc.sections.first().lines
        assertTrue(lines.any { it is PatchLine.Bullet && it.depth == 0 })
        assertTrue(lines.any { it is PatchLine.Bullet && it.depth == 1 })
        assertTrue(lines.any { it is PatchLine.Heading && it.level == 2 })
        val table = lines.filterIsInstance<PatchLine.Table>().firstOrNull()
        assertNotNull("표를 읽어야 한다", table)
        assertTrue("표의 머리줄과 값줄을 함께 읽는다", table!!.rows.contains(listOf("캠페인", "액트 5·6")))
        assertEquals("굵은 문단", PatchNotes.plain("**굵은** 문단"))
    }

    // ------------------------------------------------------------------ 한국어 전용

    @Test
    fun onlyKoreanStringsAreBundled() {
        val res = File("src/main/res")
        val locales = res.listFiles().orEmpty()
            .map { it.name }
            .filter { it.startsWith("values-") }
            .filter { it !in setOf("values-night", "values-v26", "values-v31") }
        assertEquals("한국어 외 언어 자원이 남아 있다: $locales", emptyList<String>(), locales)
        assertTrue("한국어 자원은 있어야 한다", File("src/main/res/values/strings.xml").isFile)
        assertEquals("패치노트도 한국어 한 벌만 둔다", 1, File("src/main/assets").listFiles()
            .orEmpty().count { it.name.startsWith("patch_notes_1_0_0") })
        val strayLanguageKeys = baseStrings.keys.filter { it.startsWith("language_") }
        assertTrue("쓰지 않는 언어 문자열이 남았다: $strayLanguageKeys", strayLanguageKeys.isEmpty())
        assertFalse("언어 바꾸기 문자열이 남았다", baseStrings.containsKey("info_open_language"))
        assertFalse("번역 요약 안내가 남았다", baseStrings.containsKey("patch_language_note"))
        assertEquals("언어 목록 자원은 ko 하나", listOf("ko"), resourceConfigurations())
    }

    @Test
    fun languageSwitcherCodeIsGone() {
        assertFalse("AppLanguage.kt 가 남았다", File("src/main/java/com/sunuhwi/poe2dbkr/AppLanguage.kt").exists())
        listOf("en", "ja", "zh").forEach { tag ->
            assertFalse("패치노트 $tag 판이 남았다", File("src/main/assets/patch_notes_1_0_0.$tag.md").exists())
            assertFalse("번역 사전 $tag 가 남았다", File("scripts/i18n_$tag.json").exists())
        }
        assertFalse("번역 생성 스크립트가 남았다", File("scripts/make_i18n.py").exists())

        val activity = source("MainActivity.kt")
        listOf("AppLanguage", "AppLocale", "LanguageStore", "showLanguageDialog", "attachBaseContext")
            .forEach { token -> assertFalse("$token 이 남았다", activity.contains(token)) }
        assertFalse("목록 어댑터에 영문 이름 모드가 남았다", source("CatalogAdapter.kt").contains("englishNames"))
        assertFalse("시세 어댑터에 영문 이름 모드가 남았다", source("Market.kt").contains("englishNames"))
        assertFalse("패치노트 언어별 파일 규칙이 남았다", source("PatchNotes.kt").contains("assetFor"))
    }

    @Test
    fun globeButtonOpensTheKoreanSite() {
        val header = File("src/main/res/layout/activity_main.xml").readText()
        assertTrue(
            "상단 지구본 단추는 poe2db 사이트 안내를 그대로 쓴다",
            header.contains("android:contentDescription=\"@string/site_description\""),
        )
        assertFalse("언어 고르기 안내가 남았다", header.contains("@string/language_title"))
        val activity = source("MainActivity.kt")
        assertTrue(
            "지구본 단추가 poe2db 한국어 홈을 연다",
            activity.contains("binding.btnSite.setOnClickListener { openSite(HOME_URL) }"),
        )
        assertTrue("한국어 홈 주소가 있다", activity.contains("const val HOME_URL = \"https://poe2db.tw/kr/\""))
        assertFalse("언어별 주소 변환이 남았다", activity.contains("AppLocale.siteUrl"))
    }

    @Test
    fun serverBarAndServerBadgeExistInLayouts() {
        val header = File("src/main/res/layout/activity_main.xml").readText()
        listOf("serverRow", "btnServerCurrent", "btnServerStandard", "btnServerHardcore", "tvServerNote")
            .forEach { id -> assertTrue("activity_main.xml에 $id 가 없다", header.contains("android:id=\"@+id/$id\"")) }
        val pob = File("src/main/res/layout/pane_pob.xml").readText()
        assertTrue("PoB 개요에 서버 표시가 있다", pob.contains("android:id=\"@+id/tvServerBadge\""))
    }
}
