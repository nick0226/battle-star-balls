package com.game.application.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.game.application.data.local.database.AppDatabase
import com.game.application.data.local.preferences.UserPreferences
import com.game.application.data.repository.GameStatsRepositoryImpl
import com.game.application.data.repository.UserRepositoryImpl
import com.game.application.domain.repository.GameStatsRepository
import com.game.application.domain.repository.UserRepository
import com.game.application.domain.usecase.LoginAnonymouslyUseCase
import com.game.application.domain.usecase.LoginUseCase
import com.game.application.domain.usecase.RegisterUseCase
import com.game.application.presentation.screens.auth.login.LoginViewModel
import com.game.application.presentation.screens.auth.register.RegisterViewModel
import com.game.application.presentation.screens.game.GameViewModel
import com.game.application.presentation.screens.main.MainViewModel
import com.game.application.presentation.screens.splash.SplashViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

val appModule = module {

    single { AppDatabase.create(androidContext()) }
    single { get<AppDatabase>().userDao() }
    single { get<AppDatabase>().gameStatsDao() }

    single { androidContext().dataStore }
    single { UserPreferences(get()) }

    single<UserRepository> { UserRepositoryImpl(get(), get()) }
    single<GameStatsRepository> {
        GameStatsRepositoryImpl(get())
    }

    single { LoginUseCase(get()) }
    single { RegisterUseCase(get()) }
    single { LoginAnonymouslyUseCase(get()) }

    viewModel { SplashViewModel(get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get(), get()) }
    viewModel { MainViewModel(get(), get()) }
    viewModel { GameViewModel(get()) }

}
