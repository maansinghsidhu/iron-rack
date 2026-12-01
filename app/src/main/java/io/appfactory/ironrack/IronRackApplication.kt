package io.appfactory.ironrack

import android.app.Application

class IronRackApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
