package com.aodtile.app

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.InputStream
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/**
 * Runs shell commands through Shizuku (shell user). The process handling is adapted from the
 * Apache-2.0 TrueColorOS project (github.com/thedeadunknown/TrueColorOS).
 */
object Shell {
    data class Result(val exitCode: Int, val output: String, val timedOut: Boolean = false) {
        val ok: Boolean get() = exitCode == 0 && !timedOut
    }

    private val pool = Executors.newCachedThreadPool()

    fun isRunning(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        isRunning() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    /** Blocking. Call from a background thread. */
    fun run(command: String, timeoutMs: Long = 20_000L): Result {
        if (!isRunning()) return Result(-1, "Shizuku is not running")
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java,
            )
            method.isAccessible = true
            val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            collect(process, timeoutMs)
        } catch (t: Throwable) {
            Result(-1, t.cause?.message ?: t.message ?: "unknown error")
        }
    }

    private fun drain(stream: InputStream): Future<String> = pool.submit<String> {
        stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun collect(process: Process, timeoutMs: Long): Result {
        val stdout = drain(process.inputStream)
        val stderr = drain(process.errorStream)
        runCatching { process.outputStream.close() }

        val finished = waitForExit(process, timeoutMs)
        if (!finished) runCatching { process.destroy() }
        val code = if (finished) runCatching { process.exitValue() }.getOrDefault(-1) else -1
        val out = runCatching { stdout.get(3, TimeUnit.SECONDS) }.getOrDefault("")
        val err = runCatching { stderr.get(3, TimeUnit.SECONDS) }.getOrDefault("")
        return Result(code, (out + "\n" + err).trim(), !finished)
    }

    private fun waitForExit(process: Process, timeoutMs: Long): Boolean {
        val aliveMethod = runCatching { process.javaClass.getMethod("alive") }.getOrNull()
        if (aliveMethod != null) {
            val deadline = System.currentTimeMillis() + timeoutMs
            while (System.currentTimeMillis() < deadline) {
                val alive = runCatching { aliveMethod.invoke(process) as? Boolean }.getOrNull()
                if (alive == false) return true
                if (alive == null) break
                try {
                    Thread.sleep(25L)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    return false
                }
            }
            return runCatching { aliveMethod.invoke(process) as? Boolean }.getOrNull() == false
        }
        return runCatching { process.waitFor(timeoutMs, TimeUnit.MILLISECONDS) }.getOrDefault(false)
    }
}
