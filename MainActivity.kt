
package com.honey.assistant

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var chatBox: LinearLayout
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(9, 9, 20)
        window.navigationBarColor = Color.rgb(9, 9, 20)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 20)
            setBackgroundColor(Color.rgb(9, 9, 20))
        }

        val title = TextView(this).apply {
            text = "HONEY 3.0"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Your Personal AI Assistant"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val orb = TextView(this).apply {
            text = "H"
            textSize = 55f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(100, 40, 170))
        }

        chatBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply {
            addView(chatBox)
        }

        input = EditText(this).apply {
            hint = "Talk to HONEY..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(true)
        }

        val send = Button(this).apply {
            text = "SEND"
            setOnClickListener {
                val message = input.text.toString().trim()

                if (message.isNotEmpty()) {
                    addMessage("You: $message")
                    addMessage("HONEY: AI connection coming soon!")
                    input.text.clear()
                }
            }
        }

        root.addView(title)
        root.addView(subtitle)

        root.addView(
            orb,
            LinearLayout.LayoutParams(180, 180).apply {
                gravity = Gravity.CENTER
                topMargin = 45
                bottomMargin = 35
            }
        )

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(input)
        root.addView(send)

        setContentView(root)

        addMessage("HONEY: Hello! I'm ready to assist you.")
    }

    private fun addMessage(message: String) {
        val text = TextView(this).apply {
            this.text = message
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
        }

        chatBox.addView(text)
    }
}
