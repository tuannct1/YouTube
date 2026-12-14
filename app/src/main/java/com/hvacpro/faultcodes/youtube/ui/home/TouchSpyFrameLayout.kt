package com.hvacpro.faultcodes.youtube.ui.home

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.annotation.NonNull
import androidx.annotation.Nullable

class TouchSpyFrameLayout(context: Context, attrs: AttributeSet) : FrameLayout( context ,  attrs) {
    var onTouchSpy : (()-> Unit)? = null
    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        if(ev?.action == MotionEvent.ACTION_DOWN){
            onTouchSpy?.invoke()
        }
        return super.onInterceptTouchEvent(ev)
    }
}