package com.acenxn.apti.data.content

import android.content.res.AssetManager
import com.acenxn.apti.data.content.dto.BankDto
import com.acenxn.apti.data.mapper.toDomain
import com.acenxn.apti.domain.model.ContentBank
import com.acenxn.apti.domain.repository.ContentRepository
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json

class ContentLoader(private val assets: AssetManager) : ContentRepository {
    override suspend fun load(): ContentBank = withContext(Dispatchers.IO) {
        assets.open("content/sample_bank.json").bufferedReader().use { parse(it.readText()) }
    }

    companion object {
        fun parse(text: String): ContentBank =
            Json.decodeFromString<BankDto>(text).also(::validate).toDomain()
    }
}
