package com.saz.wallet

import android.content.Intent
import androidx.biometric.BiometricPrompt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saz.base.legacy.SharedPrefs
import com.saz.base.legacy.Theme
import com.saz.base.legacy.stringRes
import com.saz.base.model.TransactionType
import com.saz.data.db.dao.read.SettingsDao
import com.saz.data.repository.LegalRepository
import com.saz.domain.AppStarter
import com.saz.frp.test.TestIdlingResource
import com.saz.legacy.SazWalletCtx
import com.saz.legacy.utils.ioThread
import com.saz.legacy.utils.readOnly
import com.saz.navigation.DisclaimerScreen
import com.saz.navigation.EditTransactionScreen
import com.saz.navigation.MainScreen
import com.saz.navigation.Navigation
import com.saz.navigation.OnboardingScreen
import com.saz.navigation.PlannedPaymentsScreen
import com.saz.ui.R
import com.saz.wallet.domain.deprecated.logic.notification.TransactionReminderLogic
import com.saz.wallet.migrations.MigrationsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

@HiltViewModel
@Suppress("LongParameterList", "TooManyFunctions")
class RootViewModel @Inject constructor(
    private val sazContext: SazWalletCtx,
    private val nav: Navigation,
    private val settingsDao: SettingsDao,
    private val sharedPrefs: SharedPrefs,
    private val transactionReminderLogic: TransactionReminderLogic,
    private val migrationsManager: MigrationsManager,
    private val legalRepo: LegalRepository,
) : ViewModel() {

    companion object {
        const val EXTRA_ADD_TRANSACTION_TYPE = "add_transaction_type_extra"

        const val USER_INACTIVITY_TIME_LIMIT = 60 // Time in seconds
    }

    private var appLockEnabled = false

    private val _appLocked = MutableStateFlow<Boolean?>(null)
    val appLocked = _appLocked.readOnly()

    private var started = false

    fun start(intent: Intent) {
        // The activity calls this again when it's recreated (theme or other configuration
        // change). The ViewModel survives that, so starting again would only navigate the user
        // away from the screen they were on, back to Home.
        if (started) return
        started = true
        viewModelScope.launch {
            TestIdlingResource.increment()

            ioThread {
                // Follow the system until the user picks a theme explicitly.
                val theme = settingsDao.findAll().firstOrNull()?.theme ?: Theme.AUTO
                sazContext.switchTheme(theme)

                sazContext.initStartDayOfMonthInMemory(sharedPrefs = sharedPrefs)
            }

            TestIdlingResource.decrement()
        }

        viewModelScope.launch {
            TestIdlingResource.increment()

            ioThread {
                appLockEnabled = sharedPrefs.getBoolean(SharedPrefs.APP_LOCK_ENABLED, false)
                // initial app locked state
                _appLocked.value = appLockEnabled

                if (isOnboardingCompleted()) {
                    navigateOnboardedUser(intent)
                } else {
                    nav.navigateTo(OnboardingScreen)
                }
                if (!legalRepo.isDisclaimerAccepted()) {
                    nav.navigateTo(DisclaimerScreen)
                }
            }

            TestIdlingResource.decrement()
        }

        viewModelScope.launch {
            migrationsManager.executeMigrations()
        }
    }

    private fun navigateOnboardedUser(intent: Intent) {
        if (!handleSpecialStart(intent, coldStart = true)) {
            nav.navigateTo(MainScreen)
        }
        transactionReminderLogic.scheduleReminder()
    }

    /** A notification or shortcut was tapped while the app was already running. */
    fun onNewIntent(intent: Intent) {
        handleSpecialStart(intent, coldStart = false)
    }

    private fun handleSpecialStart(intent: Intent, coldStart: Boolean): Boolean {
        val addTrnType = intent.addTransactionTypeExtra()
        val openPlanned =
            intent.getStringExtra(AppStarter.EXTRA_OPEN_SCREEN) == AppStarter.SCREEN_PLANNED_PAYMENTS

        return when {
            addTrnType != null -> {
                nav.navigateTo(
                    EditTransactionScreen(
                        initialTransactionId = null,
                        type = addTrnType
                    )
                )
                true
            }

            openPlanned -> {
                // Keep Home underneath so "back" from the list returns to the app, not the launcher.
                if (coldStart) nav.navigateTo(MainScreen)
                nav.navigateTo(PlannedPaymentsScreen)
                true
            }

            else -> false
        }
    }

    @Suppress("SwallowedException")
    private fun Intent.addTransactionTypeExtra(): TransactionType? = try {
        getSerializableExtra(EXTRA_ADD_TRANSACTION_TYPE) as? TransactionType
            ?: TransactionType.valueOf(getStringExtra(EXTRA_ADD_TRANSACTION_TYPE) ?: "")
    } catch (e: IllegalArgumentException) {
        null
    }

    @Suppress("EmptyFunctionBlock")
    fun handleBiometricAuthResult(
        onAuthSuccess: () -> Unit = {}
    ): BiometricPrompt.AuthenticationCallback {
        return object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                Timber.d(stringRes(R.string.authentication_succeeded))
                unlockApp()
                onAuthSuccess()
            }

            override fun onAuthenticationFailed() {
                Timber.d(stringRes(R.string.authentication_failed))
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            }
        }
    }

    private fun isOnboardingCompleted(): Boolean {
        return sharedPrefs.getBoolean(SharedPrefs.ONBOARDING_COMPLETED, false)
    }

    // App Lock & UserInactivity --------------------------------------------------------------------
    fun isAppLockEnabled(): Boolean {
        return appLockEnabled
    }

    fun isAppLocked(): Boolean {
        // by default we assume that the app is locked
        return appLocked.value ?: true
    }

    fun lockApp() {
        _appLocked.value = true
    }

    fun unlockApp() {
        _appLocked.value = false
    }

    private val userInactiveTime = AtomicLong(0)
    private var userInactiveJob: Job? = null

    @Suppress("MagicNumber")
    fun startUserInactiveTimeCounter() {
        if (userInactiveJob != null && userInactiveJob!!.isActive) return

        userInactiveJob = viewModelScope.launch(Dispatchers.IO) {
            while (userInactiveTime.get() < USER_INACTIVITY_TIME_LIMIT &&
                userInactiveJob != null && !userInactiveJob?.isCancelled!!
            ) {
                delay(1000)
                userInactiveTime.incrementAndGet()
            }

            if (!isAppLocked()) {
                lockApp()
            }

            cancel()
        }
    }

    fun checkUserInactiveTimeStatus() {
        if (userInactiveTime.get() < USER_INACTIVITY_TIME_LIMIT) {
            if (userInactiveJob != null && userInactiveJob?.isCancelled == false) {
                userInactiveJob?.cancel()
                resetUserInactiveTimer()
            }
        }
    }

    fun resetUserInactiveTimer() {
        userInactiveTime.set(0)
    }
}
