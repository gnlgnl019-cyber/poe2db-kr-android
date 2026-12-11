package com.sunuhwi.poe2dbkr

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.CharacterStyle
import android.text.style.ClickableSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import coil.load

/**
 * 인게임식 설명창.
 *
 * 게임에서 아이템이나 젬 위에 마우스를 올린 것처럼 어두운 판에 아이콘·이름·태그·설명·수치를 찍고,
 * 설명 속 키워드에는 점선 밑줄을 그어 누르면 그 키워드 설명이 검은 카드로 겹쳐 뜬다.
 * 자료는 [GemTooltip]이 만들고, 이 파일은 그리기만 한다.
 */
object GemTooltipView {

    private const val NAME_SKILL = "#45D8C6"
    private const val NAME_SUPPORT = "#A6B6FF"
    private const val NAME_UNIQUE = "#D47738"
    private const val NAME_CURRENCY = "#DFCF99"
    private const val NAME_ASCENDANCY = "#E0B866"
    private const val NAME_PASSIVE = "#E8CE94"
    private const val NAME_GEAR = "#E4DECC"
    private const val NAME_KEYWORD = "#E9DDB6"
    private const val TAG_TEXT = "#5FD3BE"
    private const val META_TEXT = "#9099A6"
    private const val BODY_TEXT = "#DAD4C6"
    private const val STAT_GEM = "#B2A9F0"
    private const val STAT_ASCENDANCY = "#D8C9A6"
    private const val STAT_GEAR = "#A9BEE8"
    private const val QUALITY_TEXT = "#D3CCF6"
    private const val FOOTER_TEXT = "#8A8F99"
    private const val EN_TEXT = "#7C828C"
    private const val KEYWORD_ON_BODY = "#F2EBD8"
    private const val KEYWORD_ON_GEM_STAT = "#D5CDFD"
    private const val KEYWORD_ON_ASCENDANCY_STAT = "#F3E4BE"
    private const val KEYWORD_ON_GEAR_STAT = "#D7E4FA"
    private const val KEYWORD_ON_TAG = "#7BE6D2"
    private const val SECTION_TITLE = "#C7A96B"
    private const val SECTION_NAME = "#E3D5B4"
    private const val KEYWORD_ON_SECTION = "#F6E7C4"
    private const val POPUP_TITLE = "#E9DDB6"
    private const val POPUP_BODY = "#E4DECC"
    private const val PANEL_TOP = "#12161C"
    private const val PANEL_BG = "#0D1014"
    private const val PANEL_BORDER = "#565E69"
    private const val DIVIDER = "#2B3139"

    /**
     * 설명창을 띄운다.
     *
     * @param keywords 설명 속 키워드 사전
     * @param ascendancies 직업·전직·전직 패시브를 이어 주는 색인
     * @param starred 즐겨찾기에 담긴 항목인지
     * @param onStar 별을 눌렀을 때 (담았으면 true) — null이면 별을 두지 않는다
     */
    fun show(
        activity: Activity,
        item: CatalogItem,
        keywords: KeywordIndex,
        ascendancies: AscendancyIndex = AscendancyIndex.EMPTY,
        starred: Boolean,
        notice: String? = null,
        onStar: (() -> Boolean)? = null,
    ): Dialog {
        val card = GemTooltip.card(item, ascendancies)
        val density = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val dash = DashPathEffect(floatArrayOf(0.9f * density, 1.7f * density), 0f)
        val metrics = activity.resources.displayMetrics

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val dim = FrameLayout(activity).apply {
            setBackgroundColor(Color.parseColor("#C405070A"))
            isClickable = true
            setOnClickListener { dialog.dismiss() }
        }

        // ---------------------------------------------------------------- 키워드 카드 (판 위에 겹쳐 뜬다)
        lateinit var popup: FrameLayout
        fun hidePopup() {
            popup.isVisible = false
            popup.removeAllViews()
        }

        fun openKeyword(name: String) {
            val summary = keywords.summary(name) ?: return
            popup.removeAllViews()
            val box = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                background = ContextCompat.getDrawable(activity, R.drawable.bg_gem_keyword)
                isClickable = true
                setPadding(dp(18), dp(16), dp(18), dp(16))
            }
            box.addView(TextView(activity).apply {
                text = name
                setTextColor(Color.parseColor(POPUP_TITLE))
                textSize = 19f
                gravity = Gravity.CENTER_HORIZONTAL
                setTypeface(typeface, Typeface.BOLD)
                setPadding(0, 0, 0, dp(10))
            })
            val content = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            content.addView(keywordText(
                activity = activity,
                text = summary,
                baseColor = POPUP_BODY,
                keywordColor = KEYWORD_ON_BODY,
                keywords = keywords,
                dash = dash,
                textSize = 14f,
                onTap = { openKeyword(it) },
            ))
            box.addView(MaxHeightScrollView(activity, (metrics.heightPixels * 0.6f).toInt()).apply {
                isVerticalScrollBarEnabled = false
                addView(content)
            })
            popup.addView(box, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                gravity = Gravity.CENTER
                leftMargin = dp(18)
                rightMargin = dp(18)
            })
            popup.isVisible = true
        }

        popup = FrameLayout(activity).apply {
            isVisible = false
            isClickable = true
            setOnClickListener { hidePopup() }
        }

        // ---------------------------------------------------------------- 툴팁 판
        val panel = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = panelBackground(dp(10))
            clipToOutline = true
            isClickable = true
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply {
                gravity = Gravity.CENTER
                leftMargin = dp(12)
                rightMargin = dp(12)
                topMargin = dp(16)
                bottomMargin = dp(16)
            }
            setOnClickListener { /* 판 안을 눌러도 닫히지 않는다 */ }
        }

        // 인게임 아이템 창처럼 맨 위에 금색 실선
        panel.addView(View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(2))
            setBackgroundColor(Color.parseColor("#8A6E27"))
        })

        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(10), dp(8), dp(10))
        }
        val iconBox = FrameLayout(activity).apply {
            layoutParams = LinearLayout.LayoutParams(dp(58), dp(58))
            setBackgroundResource(R.drawable.bg_gem_socket)
        }
        iconBox.addView(ImageView(activity).apply {
            layoutParams = FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = null
            if (card.icon.isNotBlank()) {
                load(card.icon) {
                    placeholder(R.drawable.bg_icon)
                    error(R.drawable.bg_icon)
                    crossfade(80)
                }
            } else {
                setImageResource(R.drawable.bg_icon)
            }
        })
        header.addView(iconBox)

        val titles = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                .apply { marginStart = dp(11) }
        }
        titles.addView(TextView(activity).apply {
            text = card.name
            setTextColor(Color.parseColor(nameColor(card.kind)))
            textSize = 17f
            setTypeface(typeface, Typeface.BOLD)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        if (card.tags.isNotEmpty()) {
            titles.addView(keywordText(
                activity = activity,
                text = card.tags.joinToString(" · "),
                baseColor = TAG_TEXT,
                keywordColor = KEYWORD_ON_TAG,
                keywords = keywords,
                dash = dash,
                textSize = 12f,
                topPadding = dp(3),
                onTap = { openKeyword(it) },
            ))
        }
        // 태그와 같은 말은 이름 아래에 두 번 적지 않는다 (룬·화폐·직업처럼 태그가 곺 종류명인 경우)
        val metaLine = listOf(card.kindLabel, card.meta)
            .filter { it.isNotBlank() && it !in card.tags }
            .joinToString(" · ")
        if (metaLine.isNotBlank()) {
            titles.addView(TextView(activity).apply {
                text = metaLine
                setTextColor(Color.parseColor(META_TEXT))
                textSize = 10.5f
                setPadding(0, dp(3), 0, 0)
            })
        }
        header.addView(titles)

        if (onStar != null) {
            header.addView(ImageButton(activity).apply {
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
                    .apply { marginStart = dp(4) }
                setBackgroundResource(0)
                setImageResource(if (starred) R.drawable.ic_star else R.drawable.ic_star_border)
                setColorFilter(Color.parseColor("#D4AF37"))
                setPadding(dp(9), dp(9), dp(9), dp(9))
                contentDescription = activity.getString(
                    if (starred) R.string.bookmark_remove else R.string.bookmark_add
                )
                setOnClickListener { view ->
                    val saved = onStar.invoke()
                    (view as ImageButton).setImageResource(
                        if (saved) R.drawable.ic_star else R.drawable.ic_star_border
                    )
                    view.contentDescription = activity.getString(
                        if (saved) R.string.bookmark_remove else R.string.bookmark_add
                    )
                }
            })
        }
        panel.addView(header)

        val statColor = statColor(card.kind)
        val statKeyword = statKeywordColor(card.kind)
        val body = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(2), dp(14), dp(12))
        }
        if (card.summary.isNotBlank()) {
            body.addView(keywordText(
                activity = activity,
                text = card.summary,
                baseColor = BODY_TEXT,
                keywordColor = KEYWORD_ON_BODY,
                keywords = keywords,
                dash = dash,
                textSize = 14f,
                lineSpacing = dp(5),
                topPadding = dp(4),
                bottomPadding = dp(10),
                // 키워드 사전은 글이 길어 왼쪽부터 읽는 편이 낫다
                center = card.kind != GemTooltip.Kind.KEYWORD,
                onTap = { openKeyword(it) },
            ))
        }
        if (card.stats.isNotEmpty()) {
            body.addView(divider(activity, ::dp))
            card.stats.forEachIndexed { index, line ->
                body.addView(keywordText(
                    activity = activity,
                    text = line,
                    baseColor = statColor,
                    keywordColor = statKeyword,
                    keywords = keywords,
                    dash = dash,
                    textSize = 13f,
                    lineSpacing = dp(3),
                    topPadding = if (index == 0) dp(9) else dp(2),
                    bottomPadding = dp(2),
                    center = true,
                    onTap = { openKeyword(it) },
                ))
            }
        }
        if (card.quality.isNotEmpty()) {
            body.addView(divider(activity, ::dp))
            body.addView(TextView(activity).apply {
                text = activity.getString(R.string.gem_tooltip_quality)
                setTextColor(Color.parseColor(QUALITY_TEXT))
                textSize = 12.5f
                gravity = Gravity.CENTER_HORIZONTAL
                setTypeface(typeface, Typeface.BOLD)
                setPadding(0, dp(9), 0, dp(3))
            })
            card.quality.forEach { line ->
                body.addView(keywordText(
                    activity = activity,
                    text = line,
                    baseColor = statColor,
                    keywordColor = statKeyword,
                    keywords = keywords,
                    dash = dash,
                    textSize = 13f,
                    lineSpacing = dp(3),
                    topPadding = dp(2),
                    bottomPadding = dp(2),
                    center = true,
                    onTap = { openKeyword(it) },
                ))
            }
        }
        // 전직 패시브 목록처럼 이름과 설명을 줄줄이 놓는 묶음
        card.sections.forEach { section ->
            body.addView(divider(activity, ::dp))
            body.addView(TextView(activity).apply {
                text = section.title
                setTextColor(Color.parseColor(SECTION_TITLE))
                textSize = 12f
                setTypeface(typeface, Typeface.BOLD)
                setPadding(0, dp(10), 0, dp(3))
            })
            section.rows.forEachIndexed { index, row ->
                val rowBox = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, if (index == 0) dp(1) else dp(7), 0, 0)
                }
                rowBox.addView(keywordText(
                    activity = activity,
                    text = row.title,
                    baseColor = SECTION_NAME,
                    keywordColor = KEYWORD_ON_SECTION,
                    keywords = keywords,
                    dash = dash,
                    textSize = 13f,
                    onTap = { openKeyword(it) },
                ))
                if (row.text.isNotBlank()) {
                    rowBox.addView(keywordText(
                        activity = activity,
                        text = row.text,
                        baseColor = BODY_TEXT,
                        keywordColor = KEYWORD_ON_BODY,
                        keywords = keywords,
                        dash = dash,
                        textSize = 12.5f,
                        lineSpacing = dp(3),
                        topPadding = dp(1),
                        onTap = { openKeyword(it) },
                    ))
                }
                body.addView(rowBox)
            }
        }
        notice?.takeIf { it.isNotBlank() }?.let { line ->
            body.addView(TextView(activity).apply {
                text = line
                setTextColor(Color.parseColor(FOOTER_TEXT))
                textSize = 11f
                gravity = Gravity.CENTER_HORIZONTAL
                setTypeface(typeface, Typeface.ITALIC)
                setPadding(0, dp(10), 0, 0)
            })
        }
        footerRes(card.kind)?.let { footer ->
            body.addView(TextView(activity).apply {
                text = activity.getString(footer)
                setTextColor(Color.parseColor(FOOTER_TEXT))
                textSize = 11.5f
                gravity = Gravity.CENTER_HORIZONTAL
                setTypeface(typeface, Typeface.ITALIC)
                setPadding(0, dp(12), 0, dp(2))
            })
        }
        if (card.nameEn.isNotBlank()) {
            body.addView(TextView(activity).apply {
                text = card.nameEn.uppercase()
                setTextColor(Color.parseColor(EN_TEXT))
                textSize = 11.5f
                gravity = Gravity.CENTER_HORIZONTAL
                letterSpacing = 0.14f
                setPadding(0, dp(2), 0, dp(2))
            })
        }

        panel.addView(MaxHeightScrollView(activity, (metrics.heightPixels * 0.62f).toInt()).apply {
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            addView(body)
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ))
        dim.addView(panel)
        dim.addView(popup, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        ))

        dialog.setContentView(dim)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP && popup.isVisible) {
                hidePopup()
                true
            } else {
                false
            }
        }
        // 창이 뜨기 전에 바탕을 비워 둔다 — 흰 판이 한 번 번쩍이지 않게
        dialog.window?.let { window ->
            window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        return dialog
    }

    // ------------------------------------------------------------------ 그리기 도우미

    /** 항목 종류별 이름 색 — 게임 아이템 창의 희귀도 색을 따른다. */
    private fun nameColor(kind: GemTooltip.Kind): String = when (kind) {
        GemTooltip.Kind.SKILL -> NAME_SKILL
        GemTooltip.Kind.SUPPORT -> NAME_SUPPORT
        GemTooltip.Kind.UNIQUE -> NAME_UNIQUE
        GemTooltip.Kind.RUNE, GemTooltip.Kind.CURRENCY -> NAME_CURRENCY
        GemTooltip.Kind.CLASS, GemTooltip.Kind.ASCENDANCY -> NAME_ASCENDANCY
        GemTooltip.Kind.PASSIVE -> NAME_PASSIVE
        GemTooltip.Kind.KEYWORD -> NAME_KEYWORD
        else -> NAME_GEAR
    }

    private fun statColor(kind: GemTooltip.Kind): String = when (kind) {
        GemTooltip.Kind.SKILL, GemTooltip.Kind.SUPPORT -> STAT_GEM
        GemTooltip.Kind.CLASS, GemTooltip.Kind.ASCENDANCY, GemTooltip.Kind.PASSIVE -> STAT_ASCENDANCY
        GemTooltip.Kind.KEYWORD -> BODY_TEXT
        else -> STAT_GEAR
    }

    private fun statKeywordColor(kind: GemTooltip.Kind): String = when (kind) {
        GemTooltip.Kind.SKILL, GemTooltip.Kind.SUPPORT -> KEYWORD_ON_GEM_STAT
        GemTooltip.Kind.CLASS, GemTooltip.Kind.ASCENDANCY, GemTooltip.Kind.PASSIVE ->
            KEYWORD_ON_ASCENDANCY_STAT
        GemTooltip.Kind.KEYWORD -> KEYWORD_ON_BODY
        else -> KEYWORD_ON_GEAR_STAT
    }

    /** 판 아래 작은 안내 — 이 항목을 어디서 쓰는지 */
    @StringRes
    private fun footerRes(kind: GemTooltip.Kind): Int? = when (kind) {
        GemTooltip.Kind.SKILL -> R.string.gem_tooltip_footer_skill
        GemTooltip.Kind.SUPPORT -> R.string.gem_tooltip_footer_support
        GemTooltip.Kind.UNIQUE -> R.string.tooltip_footer_unique
        GemTooltip.Kind.WEAPON, GemTooltip.Kind.ARMOUR, GemTooltip.Kind.JEWELLERY ->
            R.string.tooltip_footer_gear
        GemTooltip.Kind.RUNE -> R.string.tooltip_footer_rune
        GemTooltip.Kind.CURRENCY -> R.string.tooltip_footer_currency
        GemTooltip.Kind.CLASS, GemTooltip.Kind.ASCENDANCY, GemTooltip.Kind.PASSIVE ->
            R.string.tooltip_footer_ascendancy
        GemTooltip.Kind.KEYWORD -> R.string.tooltip_footer_keyword
        else -> null
    }

    private fun panelBackground(radius: Int): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(Color.parseColor(PANEL_TOP), Color.parseColor(PANEL_BG)),
    ).apply {
        cornerRadius = radius.toFloat()
        setStroke(1, Color.parseColor(PANEL_BORDER))
    }

    private fun divider(activity: Activity, dp: (Int) -> Int): View = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(6), 0, 0)
        addView(View(activity).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1)
            setBackgroundColor(Color.parseColor(DIVIDER))
        })
    }

    /** 설명 한 줄 — 키워드에 점선 밑줄을 긋고, 누르면 [onTap]을 부른다. */
    private fun keywordText(
        activity: Activity,
        text: String,
        baseColor: String,
        keywordColor: String,
        keywords: KeywordIndex,
        dash: DashPathEffect,
        textSize: Float,
        onTap: (String) -> Unit,
        lineSpacing: Int = 0,
        topPadding: Int = 0,
        bottomPadding: Int = 0,
        center: Boolean = false,
    ): TextView = TextView(activity).apply {
        val base = Color.parseColor(baseColor)
        val hits = keywords.find(text)
        if (hits.isEmpty()) {
            setText(text)
        } else {
            val spanned = SpannableString(text)
            var cursor = 0
            hits.forEach { hit ->
                if (hit.start > cursor) {
                    spanned.setSpan(PlainPaintSpan(base), cursor, hit.start, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                spanned.setSpan(
                    DottedKeywordSpan(Color.parseColor(keywordColor), hit.name, dash, onTap),
                    hit.start,
                    hit.end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                )
                cursor = hit.end
            }
            if (cursor < text.length) {
                spanned.setSpan(PlainPaintSpan(base), cursor, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            setText(spanned)
        }
        setTextColor(base)
        this.textSize = textSize
        if (lineSpacing > 0) setLineSpacing(lineSpacing.toFloat(), 1f)
        if (center) gravity = Gravity.CENTER_HORIZONTAL
        setPadding(0, topPadding, 0, bottomPadding)
        if (hits.isNotEmpty()) {
            movementMethod = LinkMovementMethod.getInstance()
            highlightColor = Color.TRANSPARENT
            linksClickable = true
        }
    }

    /** 키워드가 아닌 글 — 앞 키워드의 색·밑줄이 번지지 않게 되돌린다. */
    private class PlainPaintSpan(private val color: Int) : CharacterStyle() {
        override fun updateDrawState(tp: TextPaint) {
            tp.color = color
            tp.isUnderlineText = false
            tp.pathEffect = null
        }
    }

    /** 점선 밑줄이 그어진 키워드 */
    private class DottedKeywordSpan(
        private val color: Int,
        private val keyword: String,
        private val dash: DashPathEffect,
        private val onTap: (String) -> Unit,
    ) : ClickableSpan() {

        override fun updateDrawState(ds: TextPaint) {
            ds.color = color
            ds.isUnderlineText = true
            ds.pathEffect = dash
        }

        override fun onClick(widget: View) {
            onTap(keyword)
        }
    }

    /** 내용이 길어도 화면을 다 덮지 않게 높이를 제한하는 스크롤 판 */
    private class MaxHeightScrollView(context: Context, private val limit: Int) : ScrollView(context) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val capped = MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST)
            super.onMeasure(widthMeasureSpec, capped)
        }
    }
}
