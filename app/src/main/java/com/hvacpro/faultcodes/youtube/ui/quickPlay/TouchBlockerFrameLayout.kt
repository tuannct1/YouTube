package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout

class TouchBlockerFrameLayout(context: Context, attrs: AttributeSet) : FrameLayout(context, attrs) {
    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return true
    }
}
