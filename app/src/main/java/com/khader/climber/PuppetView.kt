package com.khader.climber

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.*

enum class Pose { SIDE, TOP, PEEK, AIR }

// روبوت أصلي بمفاصل حقيقية، يرسم في مساحة 100×100
class PuppetView(c: Context) : View(c) {
    var pose = Pose.SIDE
    var right = false
    var phase = 0f      // دورة التسلق
    var clock = 0f
    var swing = 0f      // درجات التأرجح
    var wave = 0f       // ثواني التلويح المتبقية
    var scared = false
    var peek = 0f       // 0 مختبئ .. 1 ظاهر

    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val body = Color.rgb(20, 160, 150)
    private val dark = Color.rgb(20, 70, 80)
    private val accent = Color.rgb(170, 220, 60)

    private fun line(c: Canvas, a: PointF, b: PointF, w: Float, col: Int) {
        p.color = dark; p.strokeWidth = w + 2.5f; c.drawLine(a.x, a.y, b.x, b.y, p)
        p.color = col; p.strokeWidth = w; c.drawLine(a.x, a.y, b.x, b.y, p)
        p.color = 0x55FFFFFF; p.strokeWidth = w * .25f // لمعة
        c.drawLine(a.x - 1.2f, a.y - 1.2f, b.x - 1.2f, b.y - 1.2f, p)
    }
    private fun dot(c: Canvas, x: Float, y: Float, r: Float, col: Int) { p.color = col; c.drawCircle(x, y, r, p) }

    // حركية عكسية لطرف من قطعتين
    private fun limb(c: Canvas, x: Float, y: Float, tx: Float, ty: Float, len: Float, bend: Int, col: Int) {
        val d = hypot(tx - x, ty - y).coerceIn(1f, len * 2 - 0.1f)
        val a = atan2(ty - y, tx - x)
        val j = a + bend * acos(d / (2 * len))
        val mid = PointF(x + len * cos(j), y + len * sin(j))
        val end = PointF(x + d * cos(a), y + d * sin(a))
        line(c, PointF(x, y), mid, 8f, col)
        line(c, mid, end, 7f, col)
        dot(c, mid.x, mid.y, 3.2f, accent)
        dot(c, end.x, end.y, 4.8f, dark)
        for (k in -1..1) { // ثلاثة أصابع قابضة
            val f = a + k * .7f
            line(c, end, PointF(end.x + 6 * cos(f), end.y + 6 * sin(f)), 1.6f, accent)
        }
    }

    private fun shade(x: Float, y: Float, r: Float) =
        RadialGradient(x - r * .4f, y - r * .5f, r * 1.8f, Color.rgb(90, 225, 210), body, Shader.TileMode.CLAMP)

    private fun torso(c: Canvas, x: Float, y: Float) {
        // حقيبة التسلق ولفة الحبل
        p.color = Color.rgb(150, 100, 60); c.drawRoundRect(x + 6, y - 14, x + 21, y + 10, 6f, 6f, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 2.2f; p.color = Color.rgb(235, 190, 90)
        c.drawCircle(x + 15, y + 9, 6f, p); c.drawCircle(x + 15, y + 9, 3.5f, p)
        p.style = Paint.Style.FILL
        p.color = dark; c.drawRoundRect(x - 13, y - 15, x + 13, y + 15, 11f, 11f, p)
        p.shader = shade(x, y, 13f); c.drawRoundRect(x - 11, y - 13, x + 11, y + 13, 9f, 9f, p); p.shader = null
        p.color = dark; c.drawRect(x - 11, y + 4, x + 11, y + 8, p) // حزام
        dot(c, x, y + 6, 3f, accent)
    }

    private fun head(c: Canvas, x: Float, y: Float, look: Float) {
        line(c, PointF(x, y - 12), PointF(x + sin(clock * 3) * 3, y - 21), 1.5f, dark)
        dot(c, x + sin(clock * 3) * 3, y - 21, 2.8f, if (scared) Color.RED else accent)
        dot(c, x, y, 14f, dark)
        p.shader = shade(x, y, 12f); c.drawCircle(x, y, 12f, p); p.shader = null
        val happy = wave > 0 && !scared
        val sleepy = !happy && !scared && clock % 20f > 17f
        dot(c, x + look, y, if (scared) 8f else 6.5f, Color.WHITE)
        p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = dark
        val ex = x + look
        when {
            happy -> c.drawArc(ex - 4, y - 2, ex + 4, y + 5, 180f, 180f, false, p)
            sleepy || clock % 3.5f < .12f -> c.drawLine(ex - 5, y + 1, ex + 5, y + 1, p)
            else -> {
                p.style = Paint.Style.FILL
                dot(c, x + look * 1.4f, y + .5f, if (scared) 2f else 3.2f, dark)
                dot(c, x + look * 1.4f - 1, y - .8f, 1f, Color.WHITE)
            }
        }
        p.style = Paint.Style.FILL
    }

    override fun onDraw(c: Canvas) {
        c.scale(width / 100f, height / 100f)
        val s = sin(phase)
        val w = sin(clock * 12) * 8
        when (pose) {
            Pose.SIDE -> {
                if (right) c.scale(-1f, 1f, 50f, 50f)
                c.rotate(swing, 4f, 28f)
                limb(c, 40f, 63f, 5f, 84f + s * 9, 21f, 1, dark)
                limb(c, 40f, 42f, 5f, 24f + s * 12, 20f, -1, dark)
                torso(c, 39f, 52f)
                head(c, 36f, 27f, -3f)
                limb(c, 36f, 62f, 5f, 80f - s * 9, 21f, 1, body)
                if (wave > 0) limb(c, 44f, 43f, 78f + w, 22f, 20f, 1, body)
                else limb(c, 40f, 44f, 5f, 34f - s * 12, 20f, -1, body)
            }
            Pose.TOP -> {
                c.rotate(swing, 50f, 4f)
                val k = cos(phase) * 3
                limb(c, 43f, 66f, 40f + swing * .4f, 93f + s * 3, 17f, 1, dark)
                limb(c, 57f, 66f, 60f + swing * .4f, 93f - s * 3, 17f, -1, dark)
                torso(c, 50f, 54f)
                limb(c, 41f, 45f, 22f + s * 7, 5f + max(0f, k), 22f, -1, body)
                if (wave > 0) limb(c, 59f, 45f, 88f + w, 40f, 19f, 1, body)
                else limb(c, 59f, 45f, 78f + s * 7, 5f + max(0f, -k), 22f, 1, body)
                head(c, 50f, 30f, sin(clock) * 3)
            }
            Pose.PEEK -> {
                val dy = (1 - peek) * 55
                c.save(); c.clipRect(0f, 0f, 100f, 90f)
                torso(c, 50f, 84f + dy)
                head(c, 50f, 60f + dy, sin(clock * 1.7f) * 4)
                if (wave > 0) limb(c, 61f, 80f + dy, 86f + w, 48f + dy, 19f, 1, body)
                c.restore()
                val hy = 92f + dy * .2f
                limb(c, 39f, 80f + dy, 18f, hy, 18f, -1, body)
                if (wave <= 0) limb(c, 61f, 80f + dy, 82f, hy, 18f, 1, body)
            }
            Pose.AIR -> {
                val f = sin(clock * 14) * 10
                c.rotate(swing, 50f, 50f)
                limb(c, 43f, 62f, 30f + f, 86f, 17f, 1, dark)
                limb(c, 57f, 62f, 70f + f, 86f, 17f, -1, dark)
                torso(c, 50f, 52f)
                limb(c, 41f, 44f, 16f, 30f - f, 18f, -1, body)
                limb(c, 59f, 44f, 84f, 30f + f, 18f, 1, body)
                head(c, 50f, 30f, 0f)
            }
        }
    }
}
