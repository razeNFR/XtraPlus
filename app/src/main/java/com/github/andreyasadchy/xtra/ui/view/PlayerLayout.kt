package com.github.andreyasadchy.xtra.ui.view

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout

class PlayerLayout : FrameLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    var isPortrait = false
    /** Mobile portrait compact height override in pixels (0 = standard 16:9 video height). */
    var compactPortraitHeightPx = 0

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (isPortrait) {
            val playerHeight = resolvePortraitHeightPx(measuredWidth, compactPortraitHeightPx)
            super.onMeasure(
                widthMeasureSpec,
                MeasureSpec.makeMeasureSpec(playerHeight, MeasureSpec.EXACTLY)
            )
        }
    }

    companion object {
        fun resolvePortraitHeightPx(measuredWidth: Int, compactPortraitHeightPx: Int): Int {
            val standardHeight = (measuredWidth / (16f / 9f)).toInt().coerceAtLeast(0)
            if (compactPortraitHeightPx <= 0) return standardHeight
            return compactPortraitHeightPx.coerceAtMost(standardHeight)
        }
    }
}