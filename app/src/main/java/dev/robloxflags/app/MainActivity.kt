package dev.robloxflags.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var jsonInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = ScrollView(this)
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        root.addView(column)

        val title = TextView(this).apply {
            text = "Roblox Flags"
            textSize = 22f
            setTextColor(Color.WHITE)
        }
        column.addView(title)

        val subtitle = TextView(this).apply {
            text = "Запись FastFlags в /data/local/tmp/ClientAppSettings.json" +
                "\nТребуются root (su) или Shizuku."
            textSize = 13f
            setTextColor(Color.parseColor("#BBBBBB"))
        }
        column.addView(subtitle)

        // Пресеты
        for ((name, json) in FlagsWriter.PRESETS) {
            val b = Button(this).apply {
                text = name
                setOnClickListener {
                    jsonInput.setText(json)
                    status.text = "Пресет выбран: $name"
                }
            }
            column.addView(b, lp())
        }

        jsonInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setTextColor(Color.WHITE)
            hint = "{\"DFIntTaskSchedulerTargetFps\":120}"
            setPadding(16, 16, 16, 16)
        }
        column.addView(jsonInput, lp())

        val apply = Button(this).apply {
            text = "Применить и перезапустить Roblox"
            setOnClickListener {
                val ok = FlagsWriter.apply(jsonInput.text.toString())
                status.text = if (ok) {
                    "✓ Применено. Roblox перезапущен."
                } else {
                    "✗ Не удалось. Нужны root/Shizuku."
                }
            }
        }
        column.addView(apply, lp())

        status = TextView(this).apply {
            text = "Статус: —"
            textSize = 14f
            setTextColor(Color.WHITE)
        }
        column.addView(status)

        setContentView(root)
    }

    private fun lp(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 28
            gravity = Gravity.CENTER_HORIZONTAL
        }
}
