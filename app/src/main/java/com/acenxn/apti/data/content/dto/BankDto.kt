package com.acenxn.apti.data.content.dto

import com.acenxn.apti.domain.model.*
import kotlinx.serialization.Serializable

@Serializable
data class BankDto(
    val schemaVersion: Int,
    val contentVersion: Int,
    val topics: List<Topic>,
    val tricks: List<Trick>,
    val questions: List<Question>
)
