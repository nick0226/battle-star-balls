package com.game.application

import android.app.Application
import com.game.application.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GameApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidContext(this@GameApplication)
            modules(appModule)
        }
    }
} 