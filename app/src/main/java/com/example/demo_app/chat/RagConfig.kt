package com.example.demo_app.chat


/** Edit these two values. */
object RagConfig {
    /**
     * Android emulator -> your PC:           http://10.0.2.2:8000
     * Real phone on the same Wi-Fi as the PC: http://<PC LAN IP>:8000   (rag_server.py prints it)
     * Anything outside your home network:    use HTTPS (see the guide).
     */
    const val BASE_URL = "http://10.170.50.219:8000"

    /** Same value as the KRISHNA_API_KEY environment variable on the server, or null for none. */
    val API_KEY: String? = null
}
