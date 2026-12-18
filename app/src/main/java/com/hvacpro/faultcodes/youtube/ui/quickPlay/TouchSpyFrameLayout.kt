package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout

class TouchSpyFrameLayout(context: Context, attrs: AttributeSet) : FrameLayout( context ,  attrs) {
    var onTouchSpy : (()-> Unit)? = null
    var onTouchSpy2 : (()-> Unit)? = null

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        val handled  = super.dispatchTouchEvent(ev)
        if(ev?.action == MotionEvent.ACTION_UP){
            val centerZone = Rect(
                0,
                (height  * 0.20f).toInt(),
                width ,
                (height  * 0.80f).toInt()
            )
            val centerZone2 = Rect(
                0,
                (height  * 0.97f).toInt(),
                width ,
                height
            )
            if(centerZone.contains(ev.x.toInt(), ev.y.toInt()) ||
                centerZone2.contains(ev.x.toInt(), ev.y.toInt())
                )
            {
                onTouchSpy?.invoke()
            }
            else{
                val fullscreenButtonZone = Rect(
                    (width  * 0.90f).toInt(),
                    (height  * 0.90f).toInt(),
                    width ,
                    height
                )
                if(!fullscreenButtonZone.contains(ev.x.toInt(), ev.y.toInt())){
                    onTouchSpy2?.invoke()
                }
            }
        }
        return handled
    }

}