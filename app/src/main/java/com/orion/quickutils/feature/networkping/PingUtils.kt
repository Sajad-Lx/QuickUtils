package com.orion.quickutils.feature.networkping

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.Locale

object PingUtils {

    fun executePing(host: String, count: Int = 4): Flow<String> = flow {
        try {
            // Validation: remove protocol, path, port and trim
            val cleanHost = host.trim()
                .lowercase(Locale.ROOT)
                .removePrefix("http://")
                .removePrefix("https://")
                .split("/")[0]
                .split(":")[0]

            if (cleanHost.isEmpty()) {
                emit("Error: Invalid host")
                return@flow
            }

            // Execute ping command
            // We'll run it once to get intermediate results if possible, 
            // but for a better user experience on Android, we can also run 
            // the command in a way that we read the stream line by line.
            
            val process = ProcessBuilder("ping", "-c", count.toString(), "-W", "2", cleanHost)
                .redirectErrorStream(true)
                .start()

            process.inputStream.bufferedReader().use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val currentLine = line ?: break
                    
                    // Filter lines to show only relevant info to user in real-time
                    if (currentLine.contains("bytes from") || currentLine.contains("time=")) {
                        val timeMatch = "time=([\\d.]+\\s*\\w+)".toRegex().find(currentLine)
                        val time = timeMatch?.groupValues?.get(1) ?: ""
                        if (time.isNotEmpty()) {
                            emit("Reply from $cleanHost: time=$time")
                        }
                    } else if (currentLine.contains("rtt min/avg/max")) {
                        val statsRegex = "rtt min/avg/max/mdev = ([\\d.]+)/([\\d.]+)/([\\d.]+)/([\\d.]+) ms".toRegex()
                        val match = statsRegex.find(currentLine)
                        if (match != null) {
                            val min = match.groupValues[1]
                            val avg = match.groupValues[2]
                            val max = match.groupValues[3]
                            emit("--- Statistics: min=$min, avg=$avg, max=$max ms ---")
                        }
                    } else if (currentLine.contains("packet loss")) {
                         emit(currentLine.trim())
                    }
                }
            }
            
            val exitValue = process.waitFor()
            if (exitValue != 0 && exitValue != 1) { // 1 is often just 'some packets lost'
                 emit("Ping finished with exit code: $exitValue")
            }

        } catch (e: Exception) {
            emit("Error: ${e.message ?: "Unknown error"}")
        }
    }.flowOn(Dispatchers.IO)
}
