package com.github.andreyasadchy.xtra.ui.view

import android.content.Context
import android.util.AttributeSet
import android.widget.RelativeLayout

class ChatLayout : RelativeLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    var isPortrait = false
    /** Mobile fullscreen portrait mode: fraction of parent height occupied by the bottom chat overlay (0f = off). */
    var portraitOverlayFraction = 0f

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (portraitOverlayFraction > 0f) {
            val minHeightPx = (200f * resources.displayMetrics.density).toInt()
            val overlayHeight = (measuredHeight * portraitOverlayFraction).toInt()
                .coerceAtLeast(minHeightPx)
                .coerceAtMost(measuredHeight)
            super.onMeasure(
                widthMeasureSpec,
                MeasureSpec.makeMeasureSpec(overlayHeight, MeasureSpec.EXACTLY)
            )
        } else if (isPortrait) {
            val playerHeight = (measuredWidth / (16f / 9f)).toInt()
            super.onMeasure(
                widthMeasureSpec,
                MeasureSpec.makeMeasureSpec(measuredHeight - playerHeight, MeasureSpec.EXACTLY)
            )
        }
    }
}