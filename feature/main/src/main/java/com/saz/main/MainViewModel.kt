package com.saz.main

import androidx.compose.ui.unit.Dp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saz.base.legacy.SharedPrefs
import com.saz.data.repository.CurrencyRepository
import com.saz.domain.usecase.exchange.SyncExchangeRatesUseCase
import com.saz.frp.test.TestIdlingResource
import com.saz.legacy.SazWalletCtx
import com.saz.legacy.data.model.MainTab
import com.saz.legacy.domain.deprecated.logic.AccountCreator
import com.saz.legacy.utils.asLiveData
import com.saz.legacy.utils.ioThread
import com.saz.navigation.MainScreen
import com.saz.navigation.Navigation
import com.saz.ui.snackbar.SazSnackbarController
import com.saz.wallet.domain.deprecated.logic.model.CreateAccountData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.saz.legacy.datamodel.Account as LegacyAccount

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sazContext: SazWalletCtx,
    private val nav: Navigation,
    private val syncExchangeRatesUseCase: SyncExchangeRatesUseCase,
    private val accountCreator: AccountCreator,
    private val sharedPrefs: SharedPrefs,
    private val currencyRepository: CurrencyRepository,
    private val snackbarController: SazSnackbarController,
) : ViewModel() {

    /** Keeps app-wide snackbars above the floating bottom bar while Home is visible. */
    fun setSnackbarBottomOffset(offset: Dp) {
        snackbarController.bottomOffset = offset
    }

    private val _currency = MutableLiveData<String>()
    val currency = _currency.asLiveData()

    fun start(screen: MainScreen) {
        nav.onBackPressed[screen] = {
            if (sazContext.mainTab == MainTab.ACCOUNTS) {
                sazContext.selectMainTab(MainTab.HOME)
                true
            } else {
                // Exiting (the backstack will close the app)
                false
            }
        }

        viewModelScope.launch {
            TestIdlingResource.increment()

            val baseCurrency = currencyRepository.getBaseCurrency()
            _currency.value = baseCurrency.code

            sazContext.dataBackupCompleted =
                sharedPrefs.getBoolean(SharedPrefs.DATA_BACKUP_COMPLETED, false)

            ioThread {
                // Sync exchange rates
                syncExchangeRatesUseCase.sync(baseCurrency)
            }

            TestIdlingResource.decrement()
        }
    }

    fun selectTab(tab: MainTab) {
        sazContext.selectMainTab(tab)
    }

    fun createAccount(data: CreateAccountData) {
        viewModelScope.launch {
            TestIdlingResource.increment()

            accountCreator.createAccount(data) {}

            TestIdlingResource.decrement()
        }
    }

    fun editAccount(account: LegacyAccount, newBalance: Double) {
        viewModelScope.launch {
            TestIdlingResource.increment()

            accountCreator.editAccount(account, newBalance) {}

            TestIdlingResource.decrement()
        }
    }
}
