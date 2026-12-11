package com.sunuhwi.poe2dbkr

import androidx.annotation.StringRes

/** 상단 메뉴 한 칸이 무엇을 여는지 */
enum class MenuKind {
    /** 패치 내역 홈 */
    HOME,

    /** 카테고리 구분 없이 전체 DB 목록 */
    ALL,

    /** 카탈로그의 카테고리 하나 */
    CATEGORY,
}

/**
 * 상단 메뉴 한 칸.
 *
 * DB 목록 위쪽에 4×3으로 놓이며, 첫 칸은 패치 내역 홈, 둘째 칸은 전체 DB,
 * 나머지 열 칸은 카탈로그 카테고리다. 가로로 밀지 않고 한 화면에 다 보이게 한다.
 */
data class DbMenu(
    val kind: MenuKind,
    @StringRes val label: Int,
    val categoryId: String?,
)

object DbMenus {

    /** 한 줄에 네 칸 */
    const val COLUMNS = 4

    /** 카탈로그 카테고리 — 카탈로그와 상단 메뉴가 같은 표를 본다 */
    val categories: List<Category> = listOf(
        Category("weapon", R.string.chip_weapon),
        Category("armour", R.string.chip_armour),
        Category("jewellery", R.string.chip_jewellery),
        Category("rune", R.string.chip_rune),
        Category("currency", R.string.chip_currency),
        Category("unique", R.string.chip_unique),
        Category("skill_gem", R.string.chip_skill),
        Category("support_gem", R.string.chip_support),
        Category("ascendancy", R.string.chip_ascendancy),
        Category("keyword", R.string.chip_keyword),
    )

    val items: List<DbMenu> = listOf(
        DbMenu(MenuKind.HOME, R.string.menu_home_patch, null),
        DbMenu(MenuKind.ALL, R.string.menu_all_db, null),
    ) + categories.map { DbMenu(MenuKind.CATEGORY, it.label, it.id) }

    /** 네 칸씩 끊은 줄 (3줄) */
    val rows: List<List<DbMenu>> get() = items.chunked(COLUMNS)

    /** 첫 칸(홈·패치)의 자리 */
    val homeIndex: Int get() = items.indexOfFirst { it.kind == MenuKind.HOME }

    /** 둘째 칸(전체 DB)의 자리 */
    val allIndex: Int get() = items.indexOfFirst { it.kind == MenuKind.ALL }

    /** 카테고리 id로 그 칸의 자리를 찾는다 (없으면 전체 DB) */
    fun indexOfCategory(categoryId: String?): Int =
        items.indexOfFirst { it.categoryId == categoryId && it.categoryId != null }
            .takeIf { it >= 0 } ?: allIndex
}
