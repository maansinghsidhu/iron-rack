package io.appfactory.ironrack

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import io.appfactory.ironrack.data.local.IronRackDatabase
import io.appfactory.ironrack.data.preferences.IronRackPreferencesRepository
import io.appfactory.ironrack.data.repository.IronRackRepository
import io.appfactory.ironrack.platform.AccountAuthRepository
import io.appfactory.ironrack.platform.AiAdvisorRepository
import io.appfactory.ironrack.platform.CloudSyncRepository
import io.appfactory.ironrack.platform.EntitlementRepository
import io.appfactory.ironrack.platform.InAppReviewHelper
import io.appfactory.ironrack.platform.LocalPreviewEntitlementRepository
import io.appfactory.ironrack.platform.PlatformFactory
import io.appfactory.ironrack.platform.RestTimerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

data class AppPlatformOverrides(
    val accountAuthRepository: AccountAuthRepository? = null,
    val cloudSyncRepository: CloudSyncRepository? = null,
    val entitlementRepository: EntitlementRepository? = null,
)

class AppContainer(
    context: Context,
    useInMemoryDb: Boolean = false,
    prefsDataStore: DataStore<Preferences>? = null,
    entitlementDataStore: DataStore<Preferences>? = null,
    platformOverrides: AppPlatformOverrides = AppPlatformOverrides(),
) {
    private val appContext = context.applicationContext

    fun appContextForWidget(): Context = appContext
    private val containerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: IronRackDatabase =
        if (useInMemoryDb) {
            IronRackDatabase.createInMemory(appContext)
        } else {
            IronRackDatabase.getInstance(appContext)
        }

    val repository: IronRackRepository = IronRackRepository(database)

    val preferencesRepository: IronRackPreferencesRepository =
        if (prefsDataStore != null) {
            IronRackPreferencesRepository(prefsDataStore)
        } else {
            IronRackPreferencesRepository(appContext)
        }

    val entitlementRepository: EntitlementRepository =
        platformOverrides.entitlementRepository
            ?: if (entitlementDataStore != null) {
                LocalPreviewEntitlementRepository(entitlementDataStore, containerScope)
            } else {
                PlatformFactory.createEntitlementRepository(appContext)
            }

    val accountAuthRepository: AccountAuthRepository =
        platformOverrides.accountAuthRepository ?: PlatformFactory.createAccountAuthRepository(appContext)

    val cloudSyncRepository: CloudSyncRepository =
        platformOverrides.cloudSyncRepository ?: PlatformFactory.createCloudSyncRepository(appContext)

    val aiAdvisorRepository: AiAdvisorRepository =
        PlatformFactory.createAiAdvisorRepository(appContext)

    val inAppReviewHelper: InAppReviewHelper =
        PlatformFactory.createInAppReviewHelper()

    val restTimerController: RestTimerController = RestTimerController(appContext)

    fun close() {
        restTimerController.close()
        containerScope.cancel()
        database.close()
    }
}
