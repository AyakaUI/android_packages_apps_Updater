/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.ayaka.ota.R
import net.ayaka.ota.deviceinfo.DeviceInfoUtils
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed interface ChangelogState {
    data object Idle : ChangelogState
    data object Loading : ChangelogState
    data class Loaded(val markdown: String) : ChangelogState
    data object Error : ChangelogState
}

class ChangelogRepository(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .callTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    @Volatile
    private var cachedKey: String? = null

    @Volatile
    private var cachedMarkdown: String? = null

    /**
     * Busca o conteúdo RAW do changelog do GitHub.
     *
     * @param forceRefresh quando verdadeiro ignora o cache em memória e busca novamente no
     *                     repositório, capturando alterações recentes.
     */
    suspend fun fetchChangelog(forceRefresh: Boolean = false): String = withContext(Dispatchers.IO) {
        val device = DeviceInfoUtils.device
        val branch = DeviceInfoUtils.otaBranch
        require(device.isNotBlank()) { "Missing ro.custom.device" }
        require(branch.isNotBlank()) { "Missing net.ayaka.version" }

        val key = "$branch/$device"
        if (!forceRefresh && cachedKey == key) {
            cachedMarkdown?.let { return@withContext it }
        }

        val url = context.getString(R.string.changelog_url)
            .replace("{branch}", branch)
            .replace("{device}", device)
        require(url.startsWith("https://")) { "Changelog URL must use HTTPS" }

        val markdown = client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Unexpected changelog HTTP status: ${response.code} for URL: $url")
            }
            val body = response.body ?: throw IOException("Empty changelog response")
            val contentLength = body.contentLength()
            if (contentLength > MAX_RESPONSE_BYTES) {
                throw IOException("Changelog is too large: $contentLength bytes")
            }
            // ResponseBody is a one-shot stream. Do not request MAX_RESPONSE_BYTES + 1
            // bytes explicitly: readByteArray(byteCount) requires that exact amount and
            // throws EOFException for normal, shorter changelog files.
            val content = body.string()
            val responseSize = content.toByteArray(Charsets.UTF_8).size
            if (responseSize > MAX_RESPONSE_BYTES) {
                throw IOException("Changelog exceeds $MAX_RESPONSE_BYTES bytes: $responseSize bytes")
            }
            if (content.isBlank()) {
                throw IOException("Changelog response body is empty for URL: $url")
            }
            content.trim()
        }

        cachedKey = key
        cachedMarkdown = markdown
        markdown
    }

    /** Limpa o cache em memória do changelog para forçar uma nova leitura do GitHub. */
    fun clearCache() {
        cachedKey = null
        cachedMarkdown = null
    }

    private companion object {
        const val MAX_RESPONSE_BYTES = 256L * 1024L
    }
}
