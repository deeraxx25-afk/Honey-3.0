
package com.honey.assistant

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

class AIManager(
    private val onReply: (String) -> Unit
) {

    private val executor = Executors.newSingleThreadExecutor()

    // Replace this with your Cloudflare Worker URL
    private val serverUrl =
        "https://YOUR-CLOUDFLARE-WORKER.workers.dev"

    fun ask(message: String) {

        executor.execute {

            var connection: HttpURLConnection? = null

            try {
                connection = URL(serverUrl)
                    .openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 30000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                val json = JSONObject().apply {
                    put("message", message)
                }

                OutputStreamWriter(
                    connection.outputStream,
                    Charsets.UTF_8
                ).use {
                    it.write(json.toString())
                }

                val responseCode = connection.responseCode

                val stream = if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use {
                    it.readText()
                }

                if (responseCode !in 200..299) {
                    throw Exception("Server error: $responseCode")
                }

                val reply = JSONObject(response)
                    .optString("reply", "")

                if (reply.isBlank()) {
                    throw Exception("Empty AI response")
                }

                onReply(reply)

            } catch (error: Exception) {
                onReply(
                    "Sorry, I couldn't connect to my AI brain. Please try again."
                )
            } finally {
                connection?.disconnect()
            }
        }
    }

    fun shutdown() {
        executor.shutdownNow()
    }
}
