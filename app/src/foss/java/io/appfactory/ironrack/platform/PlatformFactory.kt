package io.appfactory.ironrack.platform

import android.content.Context

object PlatformFactory {
    fun createAccountAuthRepository(context: Context): AccountAuthRepository = PlatformAccountAuthRepository()

    fun createCloudSyncRepository(context: Context): CloudSyncRepository = PlatformCloudSyncRepository()

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository = PlatformAiAdvisorRepository()

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
