package com.toaw.save

import android.app.Application
import com.toaw.save.data.PrefsStore
import com.toaw.save.data.ToawDatabase

class ToawApp : Application() {
    lateinit var database: ToawDatabase
        private set
    lateinit var prefs: PrefsStore
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = PrefsStore(this)
        database = ToawDatabase(this)
    }
}
