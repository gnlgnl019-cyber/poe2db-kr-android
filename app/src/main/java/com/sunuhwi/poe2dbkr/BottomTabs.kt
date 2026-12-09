package com.sunuhwi.poe2dbkr

/**
 * 하단 탭 줄의 항목과 차례.
 *
 * Material `BottomNavigationView`는 항목이 5개를 넘으면 런타임 예외를 던진다.
 * 이 앱은 `스킬` 탭이 더해져 6개가 되므로 [BottomTabBar]가 같은 모양을 직접 그린다.
 * 탭을 그리는 쪽과 시험(test)이 같은 표를 보도록 차례는 여기 한 곳에만 적는다.
 */
object BottomTabs {

    /** 탭 하나 — 항목 id, 아이콘, 이름 (BottomNavigationView의 MenuItem과 같은 이름을 쓴다) */
    data class Item(val itemId: Int, val icon: Int, val label: Int)

    /** 왼쪽부터: DB · 시세 · 패시브 · 스킬 · PoB · 즐겨찾기 */
    val items: List<Item> = listOf(
        Item(R.id.nav_home, R.drawable.ic_home, R.string.tab_db),
        Item(R.id.nav_market, R.drawable.ic_market, R.string.tab_market),
        Item(R.id.nav_tree, R.drawable.ic_tree, R.string.tab_tree),
        Item(R.id.nav_skills, R.drawable.ic_skill, R.string.tab_skills),
        Item(R.id.nav_pob, R.drawable.ic_pob, R.string.tab_pob),
        Item(R.id.nav_favorites, R.drawable.ic_star_border, R.string.tab_favorites),
    )

    fun itemOf(id: Int): Item? = items.firstOrNull { it.itemId == id }
}
