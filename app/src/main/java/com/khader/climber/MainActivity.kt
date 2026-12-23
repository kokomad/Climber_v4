package com.khader.climber

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val bar = SeekBar(this).apply { max = 100; progress = 30 }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 60, 60, 60)
        }
        fun button(t: String, f: () -> Unit) =
            box.addView(Button(this).apply { text = t; setOnClickListener { f() } })
        box.addView(TextView(this).apply { text = "حجم الشخصية"; textSize = 20f; gravity = Gravity.CENTER })
        box.addView(bar)
        box.addView(TextView(this).apply { text = "نقرة: تلويح\nنقرتان: قفز للجهة الأخرى\nضغطة مطولة: إطلالة من الأسفل\nسحب: نقل الروبوت\nميلان وهز: يتفاعل معك"; gravity = Gravity.CENTER })
        button("تشغيل") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                startForegroundService(Intent(this, ClimbService::class.java).putExtra("size", 60 + bar.progress))
            }
        }
        button("إيقاف") { stopService(Intent(this, ClimbService::class.java)) }
        box.addView(TextView(this).apply { text = "khader abo salha\nmankhader@gmail.com"; gravity = Gravity.CENTER })
        setContentView(box)
    }
}
