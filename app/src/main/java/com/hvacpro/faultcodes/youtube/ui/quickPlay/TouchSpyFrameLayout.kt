package com.hvacpro.faultcodes.youtube.ui.quickPlay

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.util.Log
import android.view.ActionMode
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.FrameLayout

class TouchSpyFrameLayout(context: Context, attrs: AttributeSet) : FrameLayout( context ,  attrs) {
    var onCenterTap : (()-> Unit)? = null
    var onEdgeTap : (()-> Unit)? = null
    var onDoubleTap : (()-> Unit)? = null
    var a = 0f
    var b = 0f
    val gestureDetector = GestureDetector(context,object : GestureDetector.SimpleOnGestureListener(){
        override fun onSingleTapUp(ev: MotionEvent): Boolean {
            val centerTapZone = Rect(
                0,
                (height  * 0.20f).toInt(),
                width ,
                (height  * 0.80f).toInt()
            )
            val bottomEdgeZone = Rect(
                0,
                (height  * 0.97f).toInt(),
                width ,
                height
            )
            if(centerTapZone.contains(ev.x.toInt(), ev.y.toInt()) ||
                bottomEdgeZone.contains(ev.x.toInt(), ev.y.toInt())
                )
            {
                onCenterTap?.invoke()
            }
            else{
                val fullscreenButtonZone = Rect(
                    (width  * 0.90f).toInt(),
                    (height  * 0.90f).toInt(),
                    width ,
                    height
                )
                if(!fullscreenButtonZone.contains(ev.x.toInt(), ev.y.toInt())){
                    onEdgeTap?.invoke()
                }
            }
            return super.onSingleTapUp(ev)
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            onDoubleTap?.invoke()
            return super.onDoubleTap(e)
        }
    })
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev != null) {
            gestureDetector.onTouchEvent(ev)
        }
        if(ev?.actionMasked == MotionEvent.ACTION_DOWN){
            a = ev.x + 2f
            b = ev.y+ 80f
        }
        if(ev?.actionMasked == MotionEvent.ACTION_MOVE){
            x= ev.rawX - a
            y = ev.rawY - b }
        return super.dispatchTouchEvent(ev)
    }
}