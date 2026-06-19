package com.example.personalizednews

import android.app.Application
import com.example.personalizednews.data.AppContainer
import com.example.personalizednews.worker.NewsUpdateScheduler

class NewsApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NewsUpdateScheduler.schedule(this)
    }
}
