/*
 * COSMOS atlas additions. GPL-2.0-or-later, like the host application.
 */
package space.celestia.mobilecelestia

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.hypot

/** Educational overview: sizes, distances and phases are deliberately schematic. */
class CosmosSolarMapView(
    context: Context,
    private val arabic: Boolean,
    private val onPlanet: (String) -> Unit
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val names = listOf("Mercury","Venus","Earth","Mars","Jupiter","Saturn","Uranus","Neptune")
    private val arabicNames = listOf("عطارد","الزهرة","الأرض","المريخ","المشتري","زحل","أورانوس","نبتون")
    private val colors = listOf(0xffb8ada0,0xffefc078,0xff4b9fea,0xffd46e49,0xffd4b08c,0xffe9d49c,0xff9edbe0,0xff5779d5).map { it.toInt() }
    private val points = mutableListOf<Triple<Float,Float,String>>()
    private val radii = listOf(4f,6f,7f,5f,11f,10f,8f,8f)
    init {
        isClickable = true
        contentDescription = if (arabic) "خريطة تعليمية للمجموعة الشمسية، اختر كوكباً" else "Schematic solar system, tap a planet"
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xff080e1b.toInt())
        val unit = minOf(width,height)/360f
        val cx = width/2f
        val cy = height/2f
        points.clear()
        paint.style = Paint.Style.FILL
        paint.color = 0xffffc65a.toInt()
        canvas.drawCircle(cx,cy,13f*unit,paint)
        points.add(Triple(cx,cy,"Sol"))
        names.forEachIndexed { i, name ->
            val r = (28f+i*18f)*unit
            paint.color = 0x804a6078.toInt()
            paint.strokeWidth = (0.75f*unit).coerceAtLeast(0.65f)
            paint.style = Paint.Style.STROKE
            canvas.drawCircle(cx,cy,r,paint)
            paint.style = Paint.Style.FILL
            val angle = i*2.399963
            val x = cx+r*cos(angle).toFloat()
            val y = cy+r*sin(angle).toFloat()
            paint.color = colors[i]
            val pr = radii[i]*unit
            paint.shader = android.graphics.RadialGradient(x-pr*0.28f, y-pr*0.32f, pr*1.5f, intArrayOf(colors[i], Color.rgb(22,28,43)), floatArrayOf(0.2f,1f), android.graphics.Shader.TileMode.CLAMP)
            canvas.drawCircle(x,y,pr,paint)
            paint.shader = null
            if (name == "Saturn") {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.8f*unit
                canvas.drawOval(x-17*unit,y-5*unit,x+17*unit,y+5*unit,paint)
                paint.style = Paint.Style.FILL
            }
            paint.color = Color.WHITE
            paint.typeface = Typeface.DEFAULT
            paint.textSize = 10.5f*unit
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(if (arabic) arabicNames[i] else name,x,y-(radii[i]+5)*unit,paint)
            points.add(Triple(x,y,"Sol/$name"))
        }
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            performClick()
            val nearest = points.minByOrNull { hypot(event.x-it.first,event.y-it.second) }
            if (nearest != null && hypot(event.x-nearest.first,event.y-nearest.second) <= minOf(width,height)*0.075f) onPlanet(nearest.third)
            return true
        }
        return event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_MOVE
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
