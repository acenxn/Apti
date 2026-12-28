package com.acenxn.apti.data.local.converter

import androidx.room.TypeConverter
import java.time.LocalDate

class DateConverter {
    @TypeConverter fun encode(day: LocalDate?): Long? = day?.toEpochDay()
    @TypeConverter fun decode(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)
}
