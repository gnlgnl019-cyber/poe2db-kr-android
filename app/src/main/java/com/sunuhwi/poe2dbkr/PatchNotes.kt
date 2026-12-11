package com.sunuhwi.poe2dbkr

import androidx.annotation.StringRes

/**
 * 1.0.0 정식 출시 패치노트(assets/patch_notes_1_0_0.md)를 읽는 쪽.
 *
 * 문서는 `##` 절과 `###` 절, `-` 목록, `|` 표로만 되어 있는 단순한 마크다운이라
 * 라이브러리 없이 필요한 만큼만 해석한다. 해석 결과는 화면이 그대로 그린다.
 */
data class PatchDoc(
    val title: String,
    val preamble: List<PatchLine>,
    val sections: List<PatchSection>,
) {
    fun sectionAt(index: Int): PatchSection? = sections.getOrNull(index)

    /** 제목이 [prefix]로 시작하는 첫 절의 자리 */
    fun indexOfSection(prefix: String): Int =
        sections.indexOfFirst { it.title.startsWith(prefix) }
}

data class PatchSection(val title: String, val lines: List<PatchLine>)

sealed class PatchLine {
    /** `###`로 시작하는 작은 제목. level 2는 `###`, 3은 `####` */
    data class Heading(val text: String, val level: Int) : PatchLine()

    /** `-` 목록. depth 0이 바깥, 1부터 안쪽 */
    data class Bullet(val text: String, val depth: Int) : PatchLine()

    /** 그냥 문단 한 줄 */
    data class Text(val text: String) : PatchLine()

    /** `|`로 둘러싼 표 한 덩어리 */
    data class Table(val rows: List<List<String>>) : PatchLine()
}

/**
 * 홈 화면에 놓는 핵심 변경사항 카드.
 *
 * 글이 화면에 나가는 문자열 자원([titleRes]·[lineRes])과, 카드가 여는 패치노트 절의
 * 머리말([sectionRes], `|`로 구분)을 담는다. 절 머리말도 언어마다 달라서 자원에 둔다.
 */
data class PatchCard(
    @StringRes val titleRes: Int,
    @StringRes val lineRes: List<Int>,
    val accent: String,
    @StringRes val sectionRes: Int,
)

object PatchNotes {

    /** assets 안의 패치노트 파일 이름 */
    const val ASSET = "patch_notes_1_0_0.md"

    /** 카드 왼쪽에 세우는 색 띠 */
    const val ACCENT_CAMPAIGN = "#C8A64B"
    const val ACCENT_LEAGUE = "#7FB77E"
    const val ACCENT_ITEMS = "#B47AFF"
    const val ACCENT_ENDGAME = "#6C9BE0"

    val CARDS: List<PatchCard> = listOf(
        PatchCard(
            titleRes = R.string.patch_card1_title,
            lineRes = listOf(R.string.patch_card1_line1, R.string.patch_card1_line2),
            accent = ACCENT_CAMPAIGN,
            sectionRes = R.string.patch_card1_sections,
        ),
        PatchCard(
            titleRes = R.string.patch_card2_title,
            lineRes = listOf(R.string.patch_card2_line1, R.string.patch_card2_line2),
            accent = ACCENT_LEAGUE,
            sectionRes = R.string.patch_card2_sections,
        ),
        PatchCard(
            titleRes = R.string.patch_card3_title,
            lineRes = listOf(R.string.patch_card3_line1, R.string.patch_card3_line2),
            accent = ACCENT_ITEMS,
            sectionRes = R.string.patch_card3_sections,
        ),
        PatchCard(
            titleRes = R.string.patch_card4_title,
            lineRes = listOf(R.string.patch_card4_line1, R.string.patch_card4_line2),
            accent = ACCENT_ENDGAME,
            sectionRes = R.string.patch_card4_sections,
        ),
    )

    fun cards(): List<PatchCard> = CARDS

    /** 카드가 여는 절들. [prefixes]는 그 언어의 절 머리말 목록 */
    fun sectionsFor(doc: PatchDoc, prefixes: List<String>): List<PatchSection> =
        prefixes.mapNotNull { prefix ->
            doc.sections.firstOrNull { it.title.startsWith(prefix) }
        }.distinctBy { it.title }

    /** `|`로 이어 둔 절 머리말을 목록으로 가른다 */
    fun prefixes(raw: String): List<String> =
        raw.split('|').map { it.trim() }.filter { it.isNotEmpty() }

    /** 그 언어의 패치노트 파일 이름 */
    fun assetFor(tag: String): String = if (tag == "ko") ASSET else "patch_notes_1_0_0.$tag.md"

    fun parse(raw: String): PatchDoc {
        var title = ""
        val preamble = ArrayList<PatchLine>()
        val sections = ArrayList<PatchSection>()
        var currentTitle: String? = null
        var body = ArrayList<PatchLine>()
        val tableRows = ArrayList<List<String>>()

        fun flushTable() {
            if (tableRows.isEmpty()) return
            body.add(PatchLine.Table(tableRows.toList()))
            tableRows.clear()
        }

        fun closeSection() {
            flushTable()
            val name = currentTitle ?: return
            sections.add(PatchSection(name, body.toList()))
            body = ArrayList()
        }

        raw.lineSequence().forEach { line ->
            val trimmed = line.trimEnd()
            when {
                trimmed.startsWith("# ") -> {
                    if (title.isEmpty()) title = trimmed.removePrefix("# ").trim()
                }

                trimmed.startsWith("## ") -> {
                    closeSection()
                    currentTitle = trimmed.removePrefix("## ").trim()
                }

                trimmed.startsWith("### ") || trimmed.startsWith("#### ") -> {
                    val deep = trimmed.startsWith("#### ")
                    val text = if (deep) trimmed.removePrefix("#### ").trim()
                    else trimmed.removePrefix("### ").trim()
                    if (currentTitle != null) {
                        flushTable()
                        body.add(PatchLine.Heading(text, if (deep) 3 else 2))
                    }
                }

                trimmed.startsWith("|") -> {
                    if (currentTitle == null) return@forEach
                    val cells = trimmed.trim('|').split('|').map { it.trim() }
                    val divider = cells.isNotEmpty() && cells.all { cell ->
                        cell.isNotEmpty() && cell.all { it == '-' || it == ':' }
                    }
                    if (!divider) tableRows.add(cells)
                }

                trimmed.trimStart().startsWith("- ") -> {
                    flushTable()
                    val indent = line.length - line.trimStart().length
                    val text = trimmed.trimStart().removePrefix("- ").trim()
                    add(PatchLine.Bullet(text, indent / 2), currentTitle, preamble, body)
                }

                trimmed.isBlank() || trimmed == "---" -> flushTable()

                else -> {
                    flushTable()
                    add(PatchLine.Text(trimmed.trim()), currentTitle, preamble, body)
                }
            }
        }
        closeSection()
        return PatchDoc(title = title.ifBlank { "1.0.0 패치노트" }, preamble = preamble, sections = sections)
    }

    private fun add(
        line: PatchLine,
        sectionTitle: String?,
        preamble: MutableList<PatchLine>,
        body: MutableList<PatchLine>,
    ) {
        if (sectionTitle == null) preamble.add(line) else body.add(line)
    }

    /** `**굵게**` 표시를 걷어 낸 글 (검색·시험용) */
    fun plain(text: String): String = text.replace("**", "").trim()

    /** 절 본문을 글자로 이어 붙인 것 (비어 있는지 확인할 때) */
    fun textOf(section: PatchSection): String = section.lines.joinToString("\n") { line ->
        when (line) {
            is PatchLine.Heading -> plain(line.text)
            is PatchLine.Bullet -> plain(line.text)
            is PatchLine.Text -> plain(line.text)
            is PatchLine.Table -> line.rows.joinToString("\n") { row -> row.joinToString(" · ") { plain(it) } }
        }
    }
}
