package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.constraintlayout.motion.widget.MotionLayout
import com.hvacpro.faultcodes.youtube.R

class PassThroughMotionLayout(
    context: Context,
    attrs: AttributeSet?
) : MotionLayout(context, attrs) {

    fun isMinimized(): Boolean {
        return currentState == R.id.end
    }
}
