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

    private val touchRect = Rect()
    private var isTouchStarted = false

    fun isMinimized(): Boolean {
        return currentState == R.id.end
    }

//    @SuppressLint("ClickableViewAccessibility")
//    override fun onTouchEvent(event: MotionEvent): Boolean {
//        when (event.actionMasked) {
//            MotionEvent.ACTION_DOWN -> {
//                val playerView = findViewById<View>(R.id.ly_youtube_player_view)
//                playerView?.getHitRect(touchRect)
//
//                isTouchStarted = if (isMinimized()) {
//                    playerView != null && playerView.alpha > 0f &&
//                        touchRect.contains(event.x.toInt(), event.y.toInt())
//                } else {
//                    true
//                }
//            }
//        }
//        return isTouchStarted && super.onTouchEvent(event)
//    }
}
