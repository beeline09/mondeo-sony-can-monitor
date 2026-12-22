package ru.mondeosonycan.adg

import android.app.Application
import ru.mondeosonycan.adg.services.EndlessService

class App : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Can be refused when the process is created in the background, see EndlessService.start
        EndlessService.start(this)
    }
}
