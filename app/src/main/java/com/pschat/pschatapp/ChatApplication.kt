package com.pschat.pschatapp

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize
import com.pschat.pschatapp.di.appModule
import com.pschat.pschatapp.di.imageModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin

class ChatApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Firebase.initialize(context = this)
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance(),
        )
        // TODO: Replace debug with play integrity
        //PlayIntegrityAppCheckProviderFactory.getInstance(),



        // Basic Firebase config sanity check: ensure default app exists
        try {
            val app = com.google.firebase.FirebaseApp.getInstance()
            app.name // access to avoid unused warnings
        } catch (_: IllegalStateException) {
            // No default app, try to initialize again
            Firebase.initialize(context = this)
        }
        //03FDF833-3D8C-4CEA-90CB-4737B99B744B


        startKoin {
            androidContext(this@ChatApplication)
            modules(appModule, imageModule)
        }

    }

}