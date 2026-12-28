package com.acenxn.apti.data.mapper

import com.acenxn.apti.data.content.dto.BankDto
import com.acenxn.apti.domain.model.ContentBank

internal fun BankDto.toDomain() = ContentBank(topics, tricks, questions)
