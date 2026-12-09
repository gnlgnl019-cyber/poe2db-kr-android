package com.sunuhwi.poe2dbkr

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 화면 아래에서 올라오는 시트 대화상자.
 *
 * Material의 BottomSheetDialog는 만들 때마다 Android 15에서 지원 중단된
 * `Window.setStatusBarColor()`를 부른다. 앱 코드에서는 한 줄도 쓰지 않는데도 그 호출이
 * 배포판 dex에 남아 Play Console의 '지원 중단된 API를 사용합니다' 경고의 발원지가 되므로,
 * 필요한 동작(아래에 붙고, 바깥을 누르면 닫히고, 시스템 바·키보드에 가리지 않음)만
 * 직접 만든다.
 */
class SheetDialog(context: Context) : Dialog(context, R.style.Theme_PoE2DB_Sheet) {

    private val container = SheetContainer(context).apply {
        // 위쪽 모서리를 둥글게 — 내용이 자기 배경을 칠해도 모서리까지 깎이게 클립한다.
        setBackgroundResource(R.drawable.bg_sheet)
        clipToOutline = true
    }

    init {
        setCanceledOnTouchOutside(true)
    }

    /** 시트에 넣을 내용. 아래 내비게이션 바·키보드 높이만큼 아래 여백을 비워 둔다. */
    fun setSheetContentView(view: View) {
        container.removeAllViews()
        container.addView(
            view,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )
        ViewCompat.setOnApplyWindowInsetsListener(container) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, 0, bars.right, maxOf(bars.bottom, ime.bottom))
            insets
        }
        setContentView(container)
    }

    override fun show() {
        window?.apply {
            setGravity(Gravity.BOTTOM)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.6f)
        }
        super.show()
        // 폭은 화면 끝까지, 높이는 내용만큼 (SheetContainer가 화면의 90%로 제한한다).
        window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }
}

/** 시트 내용을 화면 높이의 90%까지만 늘린다. 넘는 내용은 안에서 스크롤한다. */
private class SheetContainer(context: Context) : FrameLayout(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val maxHeight = (resources.displayMetrics.heightPixels * 0.9f).toInt()
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST))
    }
}
