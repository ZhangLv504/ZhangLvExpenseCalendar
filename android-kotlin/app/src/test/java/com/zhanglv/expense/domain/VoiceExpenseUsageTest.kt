package com.zhanglv.expense.domain

import com.zhanglv.expense.data.VoiceConfig
import com.zhanglv.expense.data.VoiceUsageJson
import com.zhanglv.expense.speech.VoiceExpenseService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.file.Files
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class VoiceExpenseUsageTest {
    private val categories = listOf(
        CategoryRecord(1L, TxType.EXPENSE, "餐饮", true),
        CategoryRecord(2L, TxType.EXPENSE, "交通", true)
    )

    @Test
    fun unconfiguredVoiceRecognitionSplitsLocalDraftsAndPersistsTheOfflineUsage() = runBlocking {
        val tracker = VoiceUsageRecorder {}
        val stages = mutableListOf<String>()
        val audio = Files.createTempFile("voice-usage", ".m4a").toFile()
        val service = VoiceExpenseService {
            assertEquals(audio, it)
            "午饭35元，打车20元。"
        }
        val batch = service.transcribeAndParse(
            audio, 2000L, VoiceConfig(), categories, tracker, onStage = { stages += it }
        )
        assertEquals(2, batch.drafts.size)
        assertEquals(listOf(3500L, 2000L), batch.drafts.map { it.amountCents })
        val usage = tracker.snapshot()
        assertEquals(VoiceParsing.LOCAL, usage.parsing)
        assertEquals(LocalTranscription(VoiceExpenseService.LOCAL_MODEL, 2000L), usage.localTranscription)
        assertTrue(usage.calls.isEmpty())
        assertEquals(listOf(usage), VoiceUsageJson.decode(VoiceUsageJson.encode(listOf(usage))))
        assertEquals(listOf("正在本地转写语音…", "正在尝试本地解析…", "本地解析完成"), stages)
        assertTrue(!audio.exists())
    }

    @Test
    fun tracksTranscriptionAndModelResponsesSeparately() = runBlocking {
        val server = ServerSocket(0, 2, InetAddress.getByName("127.0.0.1")).apply { soTimeout = 10000 }
        val responder = Executors.newSingleThreadExecutor()
        val audio = Files.createTempFile("voice-usage", ".m4a").toFile()
        try {
            val replies = responder.submit {
                reply(server, "/chat/completions", 503, """{"error":{"message":"busy"}}""")
                reply(server, "/chat/completions", 200, """
                    {
                      "model":"llm",
                      "usage":{"prompt_tokens":100,"completion_tokens":20},
                      "choices":[{"message":{"content":"{\"items\":[{\"t\":\"e\",\"a\":\"35.00\",\"c\":1,\"n\":\"午饭\"}]}"}}]
                    }
                """.trimIndent())
            }
            val baseUrl = "http://127.0.0.1:${server.localPort}"
            val config = VoiceConfig(
                llmBaseUrl = baseUrl, llmApiKey = "test", llmModel = "llm",
                llmInputYuanPerMillion = "2", llmOutputYuanPerMillion = "6"
            )
            val tracker = VoiceUsageRecorder {}
            val stages = mutableListOf<String>()
            val batch = VoiceExpenseService { "上周五午饭35元。" }.transcribeAndParse(
                audio, 2000L, config, categories, tracker, onStage = { stages += it }
            )
            assertEquals(3500L, batch.drafts.single().amountCents)
            assertEquals(VoiceParsing.MODEL, tracker.snapshot().parsing)
            replies.get(5, TimeUnit.SECONDS)
            assertEquals(LocalTranscription(VoiceExpenseService.LOCAL_MODEL, 2000L), tracker.snapshot().localTranscription)
            assertEquals(2, tracker.snapshot().calls.size)
            val (failed, model) = tracker.snapshot().calls
            assertEquals(VoiceServiceKind.MODEL, model.kind)
            assertEquals(503, failed.httpStatus)
            assertNull(failed.estimatedYuan)
            assertEquals(VoiceTokens(100L, 20L, 120L), model.tokens)
            assertEquals(BigDecimal("0.00032"), model.estimatedYuan?.stripTrailingZeros())
            assertEquals(listOf("正在本地转写语音…", "正在尝试本地解析…", "正在调用大模型…"), stages)
            assertTrue(!audio.exists())
        } finally {
            server.close()
            responder.shutdownNow()
            audio.delete()
        }
    }

    private fun reply(server: ServerSocket, path: String, status: Int, response: String) {
        server.accept().use { socket ->
            socket.soTimeout = 10000
            val input = socket.getInputStream().buffered()
            fun readLine(): String {
                val line = StringBuilder()
                while (true) {
                    val next = input.read()
                    if (next == -1 || next == '\n'.code) return line.toString().trimEnd('\r')
                    line.append(next.toChar())
                }
            }
            assertTrue(readLine().startsWith("POST $path "))
            val headers = generateSequence(::readLine).takeWhile(String::isNotEmpty).toList()
            val length = headers.first { it.startsWith("Content-Length:", ignoreCase = true) }
                .substringAfter(':').trim().toInt()
            val request = String(input.readNBytes(length), Charsets.UTF_8)
            assertTrue(request.contains("上周五午饭35元。"))

            val body = response.toByteArray()
            val output = socket.getOutputStream()
            val statusText = if (status == 200) "OK" else "Service Unavailable"
            output.write((
                "HTTP/1.1 $status $statusText\r\nContent-Type: application/json\r\n" +
                    "Content-Length: ${body.size}\r\nConnection: close\r\n\r\n"
                ).toByteArray(Charsets.US_ASCII))
            output.write(body)
            output.flush()
        }
    }
}
