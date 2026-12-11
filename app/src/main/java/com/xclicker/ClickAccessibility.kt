package com.xclicker

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.content.SharedPreferences
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private lateinit var intervalInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("xclicker", MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 30, 28, 30)
            setBackgroundColor(Color.rgb(15, 18, 28))
        }

        fun text(value: String, size: Float): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            }
        }

        fun input(hint: String, value: String): EditText {
            return EditText(this).apply {
                this.hint = hint
                setSingleLine()
                setText(value)
                setTextColor(Color.WHITE)
                setHintTextColor(Color.GRAY)
                inputType = 2
                setPadding(16, 12, 16, 12)
            }
        }

        fun button(label: String, action: () -> Unit) {
            layout.addView(Button(this).apply {
                text = label
                setOnClickListener { action() }
            })
        }

        layout.addView(text("X-CLICKER", 32f))
        layout.addView(text("AUTO TOUCH CONTROL • V1.0", 12f))

        layout.addView(text("Target X", 15f))
        xInput = input(
            "X coordinate",
            prefs.getInt("x", 500).toString()
        )
        layout.addView(xInput)

        layout.addView(text("Target Y", 15f))
        yInput = input(
            "Y coordinate",
            prefs.getInt("y", 900).toString()
        )
        layout.addView(yInput)

        layout.addView(text("Interval (milliseconds)", 15f))
        intervalInput = input(
            "Interval",
            prefs.getLong("interval", 500L).toString()
        )
        layout.addView(intervalInput)

        button("SAVE CONFIGURATION") {
            saveConfig()
            Toast.makeText(
                this,
                "Configuration saved",
                Toast.LENGTH_SHORT
            ).show()
        }

        button("ENABLE ACCESSIBILITY") {
            startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            )
        }

        button("OPEN CLICK CONTROLLER") {
            saveConfig()
            Toast.makeText(
                this,
                "Enable X-CLICKER Accessibility first",
                Toast.LENGTH_LONG
            ).show()
        }

        setContentView(layout)
    }

    private fun saveConfig() {
        val x = xInput.text.toString().toIntOrNull() ?: 500
        val y = yInput.text.toString().toIntOrNull() ?: 900
        val interval = intervalInput.text.toString()
            .toLongOrNull()?.coerceIn(100L, 60000L) ?: 500L

        prefs.edit()
            .putInt("x", x.coerceAtLeast(0))
            .putInt("y", y.coerceAtLeast(0))
            .putLong("interval", interval)
            .apply()
    }
}
