package com.sunuhwi.poe2dbkr

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

/**
 * 패치노트를 보여 주는 화면 조각들.
 *
 * 홈의 요약 카드와, 카드를 눌렀을 때 열리는 절, 그리고 전문 읽기 창을 만든다.
 * 해석은 [PatchNotes]가 하고 이 파일은 그리기만 한다.
 */
object PatchNotesView {

    private fun dp(activity: Activity, value: Int): Int =
        (value * activity.resources.displayMetrics.density).toInt()

    private fun color(activity: Activity, res: Int): Int = ContextCompat.getColor(activity, res)

    /** `**굵게**`를 굵은 글씨로 바꾼 글 */
    fun boldAware(text: String): CharSequence {
        val builder = SpannableStringBuilder()
        var index = 0
        var bold = false
        while (index < text.length) {
            val at = text.indexOf("**", index)
            if (at < 0) {
                builder.append(text.substring(index))
                break
            }
            builder.append(text.substring(index, at))
            if (bold) {
                builder.setSpan(
                    StyleSpan(Typeface.BOLD),
                    builder.length - (at - index),
                    builder.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                )
            }
            bold = !bold
            index = at + 2
        }
        return builder
    }

    // ------------------------------------------------------------------ 홈의 요약 카드

    fun card(
        activity: Activity,
        title: String,
        lines: List<String>,
        accentColor: String,
        onClick: () -> Unit,
    ): View {
        val accent = Color.parseColor(accentColor)
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            background = ContextCompat.getDrawable(activity, R.drawable.bg_menu_normal)
            setPadding(dp(activity, 12), dp(activity, 11), dp(activity, 10), dp(activity, 11))
            isClickable = true
            setOnClickListener { onClick() }
        }
        row.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = dp(activity, 8) }

        row.addView(View(activity).apply {
            setBackgroundColor(accent)
            layoutParams = LinearLayout.LayoutParams(dp(activity, 3), ViewGroup.LayoutParams.MATCH_PARENT)
        })

        val texts = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(dp(activity, 10), 0, dp(activity, 6), 0)
        }
        texts.addView(TextView(activity).apply {
            text = title
            setTextColor(color(activity, R.color.text_primary))
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
        })
        lines.forEach { line ->
            texts.addView(TextView(activity).apply {
                text = boldAware(line)
                setTextColor(color(activity, R.color.text_secondary))
                textSize = 11.5f
                setLineSpacing(dp(activity, 1).toFloat(), 1f)
                setPadding(0, dp(activity, 2), 0, 0)
            })
        }
        row.addView(texts)
        row.addView(TextView(activity).apply {
            text = "›"
            setTextColor(color(activity, R.color.gold))
            textSize = 16f
            gravity = Gravity.CENTER_VERTICAL
        })
        return row
    }

    // ------------------------------------------------------------------ 카드 하나의 절

    /** 카드가 가리키는 절들을 시트 하나에 모아 보여 준다 */
    fun showCard(activity: Activity, title: String, sections: List<PatchSection>) {
        val dialog = SheetDialog(activity)
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 8))
        }

        root.addView(TextView(activity).apply {
            text = activity.getString(R.string.patch_card_title, title)
            setTextColor(color(activity, R.color.gold))
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
        })
        if (sections.isNotEmpty()) {
            root.addView(TextView(activity).apply {
                text = sections.joinToString(" · ") { it.title }
                setTextColor(color(activity, R.color.text_muted))
                textSize = 11f
                setPadding(0, dp(activity, 3), 0, dp(activity, 4))
            })
        }

        val scroll = ScrollView(activity).apply {
            isFillViewport = false
        }
        val box = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(box)
        root.addView(scroll)
        if (sections.isEmpty()) {
            box.addView(TextView(activity).apply {
                text = activity.getString(R.string.patch_failed)
                setTextColor(color(activity, R.color.text_muted))
                textSize = 12f
            })
        } else {
            sections.forEach { section ->
                box.addView(TextView(activity).apply {
                    text = section.title
                    setTextColor(color(activity, R.color.gold_soft))
                    textSize = 15f
                    setTypeface(typeface, Typeface.BOLD)
                    setPadding(0, dp(activity, 8), 0, dp(activity, 4))
                })
                renderSection(activity, section, box)
            }
        }

        val close = TextView(activity).apply {
            text = activity.getString(R.string.patch_close)
            setTextColor(color(activity, R.color.text_primary))
            textSize = 13f
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(activity, R.drawable.bg_menu_normal)
            setPadding(0, dp(activity, 10), 0, dp(activity, 10))
            isClickable = true
            setOnClickListener { dialog.dismiss() }
        }
        root.addView(close, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = dp(activity, 8) })

        dialog.setSheetContentView(root)
        dialog.show()
    }

    // ------------------------------------------------------------------ 전문 읽기

    /** 목차 칩 + 절 하나를 보여 주는 전문 읽기 창 */
    fun showFull(
        activity: Activity,
        doc: PatchDoc,
        startIndex: Int,
        note: String?,
        onSite: (() -> Unit)? = null,
    ) {
        if (doc.sections.isEmpty()) return
        val dialog = SheetDialog(activity)
        var index = startIndex.coerceIn(0, doc.sections.size - 1)
        lateinit var render: () -> Unit

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 10))
        }

        root.addView(TextView(activity).apply {
            text = activity.getString(R.string.patch_notes_title)
            setTextColor(color(activity, R.color.gold))
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
        })
        root.addView(TextView(activity).apply {
            text = activity.getString(R.string.patch_notes_sub, doc.sections.size)
            setTextColor(color(activity, R.color.text_muted))
            textSize = 11f
            setPadding(0, dp(activity, 3), 0, 0)
        })
        if (!note.isNullOrBlank()) {
            root.addView(TextView(activity).apply {
                text = note
                setTextColor(color(activity, R.color.text_muted))
                textSize = 10.5f
                setPadding(0, dp(activity, 4), 0, 0)
            })
        }

        val position = TextView(activity).apply {
            setTextColor(color(activity, R.color.gold_soft))
            textSize = 11.5f
            setPadding(0, dp(activity, 8), 0, 0)
        }
        root.addView(position)

        val chipRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        val chipScroll = HorizontalScrollView(activity).apply {
            isHorizontalScrollBarEnabled = false
            addView(LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(chipRow)
            })
        }
        chipScroll.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = dp(activity, 6) }
        root.addView(chipScroll)

        val scroll = ScrollView(activity)
        val content = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll)

        val chips = ArrayList<TextView>()
        doc.sections.forEachIndexed { i, _ ->
            val chip = TextView(activity).apply {
                text = (i + 1).toString()
                gravity = Gravity.CENTER
                textSize = 11f
                setPadding(dp(activity, 11), dp(activity, 6), dp(activity, 11), dp(activity, 6))
                isClickable = true
                setOnClickListener { index = i; render() }
            }
            chip.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { marginEnd = dp(activity, 5) }
            chipRow.addView(chip)
            chips.add(chip)
        }

        val buttons = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(activity, 8), 0, 0)
        }
        lateinit var prev: MaterialButton
        lateinit var next: MaterialButton
        prev = navButton(activity, R.string.patch_prev) { if (index > 0) { index--; render() } }
        prev.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            .apply { marginEnd = dp(activity, 4) }
        next = navButton(activity, R.string.patch_next) {
            if (index < doc.sections.size - 1) { index++; render() }
        }
        next.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            .apply { marginStart = dp(activity, 4) }
        buttons.addView(prev)
        buttons.addView(next)
        root.addView(buttons)

        if (onSite != null) {
            val site = navButton(activity, R.string.patch_site) { onSite() }
            site.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(activity, 6) }
            root.addView(site)
        }
        val close = navButton(activity, R.string.patch_close) { dialog.dismiss() }
        close.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = dp(activity, 6) }
        root.addView(close)

        render = {
            val section = doc.sections[index]
            position.text = activity.getString(R.string.patch_position, index + 1, doc.sections.size) +
                " · " + section.title
            chips.forEachIndexed { i, chip ->
                val selected = i == index
                chip.background = ContextCompat.getDrawable(
                    activity,
                    if (selected) R.drawable.bg_menu_selected else R.drawable.bg_menu_normal,
                )
                chip.setTextColor(
                    color(activity, if (selected) R.color.gold else R.color.text_secondary),
                )
            }
            prev.isEnabled = index > 0
            next.isEnabled = index < doc.sections.size - 1
            content.removeAllViews()
            content.addView(TextView(activity).apply {
                text = section.title
                setTextColor(color(activity, R.color.gold))
                textSize = 15f
                setTypeface(typeface, Typeface.BOLD)
                setPadding(0, dp(activity, 10), 0, dp(activity, 6))
            })
            renderSection(activity, section, content)
            scroll.scrollTo(0, 0)
            chips.getOrNull(index)?.let { chip ->
                chipScroll.post { chipScroll.smoothScrollTo(chip.left - dp(activity, 40), 0) }
            }
        }

        dialog.setSheetContentView(root)
        dialog.show()
        render()
    }

    private fun navButton(activity: Activity, label: Int, action: () -> Unit): MaterialButton =
        MaterialButton(activity, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = activity.getString(label)
            textSize = 12.5f
            minHeight = dp(activity, 42)
            insetTop = 0
            insetBottom = 0
            strokeColor = ColorStateList.valueOf(color(activity, R.color.gold_40))
            strokeWidth = dp(activity, 1)
            setTextColor(color(activity, R.color.gold))
            setOnClickListener { action() }
        }

    // ------------------------------------------------------------------ 절 본문

    /** 절 하나를 줄 종류에 맞춰 그린다 */
    fun renderSection(activity: Activity, section: PatchSection, into: LinearLayout) {
        section.lines.forEach { line ->
            when (line) {
                is PatchLine.Heading -> {
                    into.addView(TextView(activity).apply {
                        text = boldAware(line.text)
                        setTextColor(color(activity, R.color.gold_soft))
                        textSize = if (line.level == 3) 13f else 14f
                        setTypeface(typeface, Typeface.BOLD)
                        setPadding(0, dp(activity, if (line.level == 3) 9 else 12), 0, dp(activity, 3))
                    })
                }

                is PatchLine.Bullet -> {
                    into.addView(TextView(activity).apply {
                        text = boldAware("• " + line.text)
                        setTextColor(color(activity, R.color.text_secondary))
                        textSize = 12.5f
                        setLineSpacing(dp(activity, 2).toFloat(), 1f)
                        setPadding(dp(activity, 2 + line.depth * 12), dp(activity, 2), 0, 0)
                    })
                }

                is PatchLine.Text -> {
                    into.addView(TextView(activity).apply {
                        text = boldAware(line.text)
                        setTextColor(color(activity, R.color.text_secondary))
                        textSize = 12.5f
                        setLineSpacing(dp(activity, 2).toFloat(), 1f)
                        setPadding(0, dp(activity, 3), 0, 0)
                    })
                }

                is PatchLine.Table -> {
                    line.rows.forEach { row ->
                        into.addView(TextView(activity).apply {
                            text = boldAware(row.joinToString("  ·  "))
                            setTextColor(color(activity, R.color.text_secondary))
                            textSize = 12f
                            setLineSpacing(dp(activity, 2).toFloat(), 1f)
                            setPadding(0, dp(activity, 2), 0, 0)
                        })
                    }
                }
            }
        }
    }
}
