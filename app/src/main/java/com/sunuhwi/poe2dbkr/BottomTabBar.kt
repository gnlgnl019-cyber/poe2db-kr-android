package com.sunuhwi.poe2dbkr

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat

/**
 * 하단 탭 줄 — 항목 6개를 같은 너비로 늘어놓는다.
 *
 * Material `BottomNavigationView`는 항목이 5개를 넘으면
 * `IllegalArgumentException`으로 앱을 죽이므로, 같은 모양(금색 표시등 + 아이콘 + 이름)을
 * 직접 그린다. 선택 색·표시등·높이는 쓰던 BottomNavigationView와 같게 맞췄다.
 * 시스템 바 여백은 MainActivity가 뿌리에 인셋으로 주므로 여기서는 다루지 않는다.
 */
class BottomTabBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {

    /** 탭 하나를 그리는 뷰 묶음 */
    private class TabView(
        val root: LinearLayout,
        val indicator: FrameLayout,
        val icon: ImageView,
        val label: TextView,
    )

    private val views = LinkedHashMap<Int, TabView>()
    private var selectListener: ((BottomTabs.Item) -> Boolean)? = null
    private var reselectListener: ((BottomTabs.Item) -> Unit)? = null

    /** 지금 골라진 탭. 고르면 [selectListener]가 불린다 (BottomNavigationView와 같은 방식). */
    var selectedItemId: Int = View.NO_ID
        set(value) {
            val item = BottomTabs.itemOf(value) ?: return
            if (item.itemId == field) return
            field = item.itemId
            applySelection()
            selectListener?.invoke(item)
        }

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isBaselineAligned = false
        BottomTabs.items.forEach { item ->
            val tab = buildItem(item)
            views[item.itemId] = tab
            addView(tab.root)
        }
        applySelection()
    }

    fun setOnItemSelectedListener(listener: ((BottomTabs.Item) -> Boolean)?) {
        selectListener = listener
    }

    fun setOnItemReselectedListener(listener: ((BottomTabs.Item) -> Unit)?) {
        reselectListener = listener
    }

    private fun buildItem(item: BottomTabs.Item): TabView {
        val root = LinearLayout(context).apply {
            orientation = VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            contentDescription = context.getString(item.label)
            background = ripple()
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
            setOnClickListener {
                if (item.itemId == selectedItemId) reselectListener?.invoke(item)
                else selectedItemId = item.itemId
            }
        }

        val indicator = FrameLayout(context).apply {
            layoutParams = LayoutParams(dp(56), dp(30))
        }
        val icon = ImageView(context).apply {
            setImageResource(item.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER)
        }
        indicator.addView(icon)

        val label = TextView(context).apply {
            setText(item.label)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            gravity = Gravity.CENTER
            isSingleLine = true
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                .apply { topMargin = dp(3) }
        }
        // 화면이 좁으면 이름만 조금 줄여 6칸 안에 넣는다 (기본 11sp, 8sp까지).
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            label, 8, 11, 1, TypedValue.COMPLEX_UNIT_SP,
        )

        root.addView(indicator)
        root.addView(label)
        return TabView(root, indicator, icon, label)
    }

    /** 고른 탭에만 금색 표시등·금색 아이콘·금색 이름을 준다. */
    private fun applySelection() {
        val gold = ContextCompat.getColor(context, R.color.gold)
        val muted = ContextCompat.getColor(context, R.color.text_muted)
        views.forEach { (id, tab) ->
            val on = id == selectedItemId
            tab.root.isSelected = on
            tab.indicator.background =
                if (on) ContextCompat.getDrawable(context, R.drawable.bg_nav_indicator) else null
            tab.icon.setColorFilter(if (on) gold else muted)
            tab.label.setTextColor(if (on) gold else muted)
            tab.label.setTypeface(null, if (on) Typeface.BOLD else Typeface.NORMAL)
        }
    }

    private fun ripple(): Drawable? {
        val value = TypedValue()
        val found = context.theme.resolveAttribute(
            android.R.attr.selectableItemBackgroundBorderless, value, true,
        )
        return if (found) ContextCompat.getDrawable(context, value.resourceId) else null
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
}
