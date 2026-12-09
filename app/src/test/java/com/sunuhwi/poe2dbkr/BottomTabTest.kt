package com.sunuhwi.poe2dbkr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 하단 탭 줄이 6칸으로 안전하게 놓이는지 확인한다.
 *
 * Material BottomNavigationView는 항목이 5개를 넘으면 화면을 만드는 순간
 * IllegalArgumentException으로 앱을 죽인다. 그래서 이 앱은 BottomTabBar(LinearLayout)로
 * 직접 그리는데, 그때 빠지기 쉬운 것(항목 차례·이름·아이콘·레이아웃 교체)을 파일로 검사한다.
 */
class BottomTabTest {

    private val items = BottomTabs.items

    private val strings: Map<String, String> by lazy {
        val xml = File("src/main/res/values/strings.xml").readText()
        Regex("<string name=\"([^\"]+)\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml)
            .associate { it.groupValues[1] to it.groupValues[2] }
    }

    private fun nameOf(owner: Class<*>, id: Int): String? =
        owner.fields.firstOrNull { it.type == Int::class.javaPrimitiveType && it.getInt(null) == id }?.name

    @Test
    fun sixTabsInOrder() {
        assertEquals("하단 탭은 6칸", 6, items.size)
        assertEquals(
            listOf(
                R.id.nav_home, R.id.nav_market, R.id.nav_tree,
                R.id.nav_skills, R.id.nav_pob, R.id.nav_favorites,
            ),
            items.map { it.itemId },
        )
        println("[TAB] " + items.joinToString(" | ") { nameOf(R.id::class.java, it.itemId) ?: it.itemId.toString() })
    }

    @Test
    fun skillTabSitsBetweenPassiveAndPob() {
        val at = items.indexOfFirst { it.itemId == R.id.nav_skills }
        assertEquals("스킬 탭은 네 번째", 3, at)
        assertEquals(R.id.nav_tree, items[at - 1].itemId)
        assertEquals(R.id.nav_pob, items[at + 1].itemId)
    }

    @Test
    fun idsAreUnique() {
        assertEquals(items.size, items.map { it.itemId }.toSet().size)
        assertEquals(items.size, items.map { it.label }.toSet().size)
    }

    @Test
    fun everyTabHasIconAndShortLabel() {
        items.forEach { item ->
            val icon = nameOf(R.drawable::class.java, item.icon)
            assertNotNull("아이콘 리소스 이름을 찾지 못함: ${item.icon}", icon)
            val iconFile = listOf("drawable", "mipmap-anydpi-v26").any {
                File("src/main/res/$it/$icon.xml").isFile
            }
            assertTrue("아이콘 파일이 없음: $icon", iconFile)

            val label = nameOf(R.string::class.java, item.label)
            assertNotNull("이름 리소스 이름을 찾지 못함: ${item.label}", label)
            val text = strings[label]
            assertNotNull("strings.xml에 $label 가 없음", text)
            assertTrue("탭 이름이 비었음: $label", !text.isNullOrBlank())
            // 6칸에 들어가야 하므로 이름은 짧게 (즐겨찾기 = 4자)
            assertTrue("탭 이름이 너무 김: $label=$text", text!!.length <= 4)
        }
    }

    @Test
    fun mainLayoutUsesSixItemBarNotBottomNavigationView() {
        val layout = File("src/main/res/layout/activity_main.xml").readText()
        assertTrue("하단 줄은 BottomTabBar", layout.contains("com.sunuhwi.poe2dbkr.BottomTabBar"))
        assertTrue("id는 bottomNav", layout.contains("android:id=\"@+id/bottomNav\""))
        assertFalse("5개 제한이 있는 BottomNavigationView를 쓰면 안 됨", usesMaterialBottomNav(layout))
        assertFalse("메뉴 XML로 탭을 만들면 안 됨", layout.contains("@menu/bottom_nav"))
        assertTrue("하단 스킬 탭이 쓸 스킬 창 판이 남아 있어야 함", layout.contains("android:id=\"@+id/paneSkills\""))
    }

    @Test
    fun everyLayoutAvoidsFiveItemBottomNavigationView() {
        File("src/main/res/layout").listFiles().orEmpty().filter { it.extension == "xml" }.forEach { file ->
            assertFalse(
                "${file.name}에 BottomNavigationView 태그가 남아 있음",
                usesMaterialBottomNav(file.readText()),
            )
        }
    }

    /** 주석에 적힌 이름이 아니라 실제 태그로 BottomNavigationView를 썼는지 본다 */
    private fun usesMaterialBottomNav(xml: String): Boolean =
        xml.contains("com.google.android.material.bottomnavigation.BottomNavigationView") ||
            Regex("<BottomNavigationView").containsMatchIn(xml)

    @Test
    fun tabIdsDeclaredForCode() {
        val ids = File("src/main/res/values/ids.xml").readText()
        listOf("nav_home", "nav_market", "nav_tree", "nav_skills", "nav_pob", "nav_favorites").forEach { id ->
            assertTrue("ids.xml에 $id 가 없음", ids.contains("name=\"$id\""))
        }
    }
}
