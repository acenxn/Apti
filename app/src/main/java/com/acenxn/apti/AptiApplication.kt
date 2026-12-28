package com.acenxn.apti

import android.app.Application
import androidx.room.Room
import com.acenxn.apti.data.content.ContentLoader
import com.acenxn.apti.data.local.AptiDatabase
import com.acenxn.apti.data.local.RoomProgress
import com.acenxn.apti.domain.repository.ContentRepository

class AptiApplication : Application() {
    val container by lazy { AppContainer(this) }
}

class AppContainer(app: Application) {
    val content: ContentRepository = ContentLoader(app.assets)
    val database by lazy { Room.databaseBuilder(app, AptiDatabase::class.java, "apti.db").build() }
    val progress by lazy { RoomProgress(database) }
}
