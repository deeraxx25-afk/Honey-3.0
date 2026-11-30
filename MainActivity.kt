

package com.honey.assistant

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.Manifest
import android.content.pm.PackageManager

class MainActivity : Activity() {

    private lateinit var chatBox: LinearLayout
    private lateinit var input: EditText
    private lateinit var voice: VoiceManager
    private lateinit var speech: SpeechManager
    private lateinit var ai: AIManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(9, 9, 20)
        window.navigationBarColor = Color.rgb(9, 9, 20)

        voice = VoiceManager(this)

        ai = AIManager { reply ->
            runOnUiThread {
                addMessage("HONEY: $reply")
                voice.speak(reply)
            }
        }

        speech = SpeechManager(
            this,
            { message ->
                runOnUiThread {
                    input.setText(message)
                    sendMessage()
                }
            },
            { error ->
                runOnUiThread {
                    addMessage("HONEY: $error")
                }
            }
        )

        createScreen()
    }

    private fun createScreen() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 25, 22, 18)
            setBackgroundColor(Color.rgb(9, 9, 20))
        }

        val title = TextView(this).apply {
            text = "HONEY 3.0"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        val subtitle = TextView(this).apply {
            text = "Your Personal AI Assistant"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        val orb = TextView(this).apply {
            text = "H"
            textSize = 55f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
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
            setSingleLine(true)
        }

        val mic = Button(this).apply {
            text = "🎙️"
            setOnClickListener {
                startVoice()
            }
        }

        val send = Button(this).apply {
            text = "SEND"
            setOnClickListener {
                sendMessage()
            }
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(
                input,
                LinearLayout.LayoutParams(0, 55, 1f)
            )
            addView(mic)
            addView(send)
        }

        root.addView(title)
        root.addView(subtitle)

        root.addView(
            orb,
            LinearLayout.LayoutParams(170, 170).apply {
                gravity = Gravity.CENTER
                topMargin = 35
                bottomMargin = 25
            }
        )

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1, 0, 1f
            )
        )

        root.addView(controls)

        setContentView(root)

        addMessage("HONEY: Hello! I'm ready to help you.")
    }

    private fun sendMessage() {

        val message = input.text.toString().trim()

        if (message.isEmpty()) return

        addMessage("YOU: $message")
        input.text.clear()

        ai.ask(message)
    }

    private fun startVoice() {

        if (checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                101
            )
            return
        }

        addMessage("HONEY: I'm listening...")
        speech.startListening()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startVoice()
        }
    }

    private fun addMessage(message: String) {

        val text = TextView(this).apply {
            this.text = message
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(12, 14, 12, 14)
        }

        chatBox.addView(text)
    }

    override fun onDestroy() {
        speech.stopListening()
        voice.release()
        ai.shutdown()
        super.onDestroy()
    }
}
