package com.example.zeppelinpredictor

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private lateinit var input: EditText
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 22)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }
        val title = TextView(this).apply {
            text = "Zeppelin Predictor"
            textSize = 25f
            setTextColor(0xFF14233B.toInt())
            typeface = Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "تحلیل آماری تاریخچه ضرایب"
            textSize = 16f
            setTextColor(0xFF40536D.toInt())
            setPadding(0, 8, 0, 18)
        }
        input = EditText(this).apply {
            hint = "ضرایب را با ویرگول وارد کن؛ مثال: 1.24, 2.10, 1.03, 4.5"
            minLines = 3
            gravity = Gravity.TOP
            textSize = 15f
            setPadding(14, 14, 14, 14)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val button = Button(this).apply {
            text = "تحلیل ضرایب"
            setOnClickListener { analyze() }
        }
        result = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFF14233B.toInt())
            setPadding(0, 18, 0, 0)
        }
        val note = TextView(this).apply {
            text = "توجه: این ابزار فقط آمار گذشته را محاسبه می‌کند؛ نتیجه دور بعد را پیش‌بینی قطعی نمی‌کند. اتصال خودکار به کانن‌بت هنوز فراهم/تأیید نشده است."
            textSize = 13f
            setTextColor(0xFF8A3B20.toInt())
            setPadding(0, 20, 0, 0)
        }
        root.addView(title); root.addView(subtitle)
        root.addView(input, LinearLayout.LayoutParams(-1, 150))
        root.addView(button); root.addView(result); root.addView(note)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun analyze() {
        val values = input.text.toString()
            .replace("،", ",").replace("\n", ",")
            .split(",").mapNotNull { it.trim().toDoubleOrNull() }
            .filter { it >= 1.0 && it.isFinite() }
        if (values.size < 5) {
            result.text = "حداقل ۵ ضریب معتبر وارد کن."
            return
        }
        val n = values.size
        fun pct(test: (Double) -> Boolean) = values.count(test) * 100.0 / n
        val avg = values.average()
        val sorted = values.sorted()
        val median = if (n % 2 == 0) (sorted[n/2-1] + sorted[n/2]) / 2 else sorted[n/2]
        val low = pct { it < 2.0 }
        val mid = pct { it >= 2.0 && it < 5.0 }
        val high = pct { it >= 5.0 }
        val last = values.last()
        result.text = """
            تعداد ضرایب بررسی‌شده: $n
            میانگین تاریخی: ${"%.2f".format(avg)}x
            میانه تاریخی: ${"%.2f".format(median)}x

            فراوانی در همین داده‌ها:
            کمتر از ۲x: ${"%.1f".format(low)}٪
            از ۲x تا کمتر از ۵x: ${"%.1f".format(mid)}٪
            ۵x و بیشتر: ${"%.1f".format(high)}٪

            آخرین ضریب واردشده: ${"%.2f".format(last)}x

            این درصدها فقط توصیف نمونه تاریخی‌اند، نه احتمال تضمین‌شده دور بعد.
        """.trimIndent()
    }
}
