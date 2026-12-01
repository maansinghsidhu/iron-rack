package io.appfactory.ironrack.platform

import android.content.Context

object PlatformFactory {
    fun createAccountAuthRepository(context: Context): AccountAuthRepository = PlatformAccountAuthRepository(context)

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository = PlatformAiAdvisorRepository(context)
}
