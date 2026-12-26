package com.saz.legacy

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.saz.base.legacy.SharedPrefs
import com.saz.data.DataObserver
import com.saz.data.DataWriteEvent
import com.saz.data.db.dao.read.UserDao
import com.saz.data.db.dao.write.WriteBudgetDao
import com.saz.data.db.dao.write.WriteLoanDao
import com.saz.data.db.dao.write.WriteLoanRecordDao
import com.saz.data.db.dao.write.WritePlannedPaymentRuleDao
import com.saz.data.db.dao.write.WriteSettingsDao
import com.saz.data.repository.AccountRepository
import com.saz.data.repository.CategoryRepository
import com.saz.data.repository.ExchangeRatesRepository
import com.saz.data.repository.TagRepository
import com.saz.data.repository.TransactionRepository
import com.saz.legacy.utils.ioThread
import com.saz.navigation.Navigation
import com.saz.navigation.OnboardingScreen
import javax.inject.Inject

@Deprecated("Migrate to an UseCase in the domain layer.")
class LogoutLogic @Inject constructor(
    private val sharedPrefs: SharedPrefs,
    private val navigation: Navigation,
    private val dataObserver: DataObserver,
    private val dataStore: DataStore<Preferences>,
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val tagRepository: TagRepository,
    private val userDao: UserDao,
    private val writeSettingsDao: WriteSettingsDao,
    private val writePlannedPaymentRuleDao: WritePlannedPaymentRuleDao,
    private val writeBudgetDao: WriteBudgetDao,
    private val writeLoanDao: WriteLoanDao,
    private val writeLoanRecordDao: WriteLoanRecordDao,
    private val exchangeRatesRepository: ExchangeRatesRepository
) {
    suspend fun logout() {
        ioThread {
            deleteAllData()
            dataStore.edit {
                it.clear()
            }
            sharedPrefs.removeAll()
        }

        dataObserver.post(DataWriteEvent.AllDataChange)
        navigation.resetBackStack()
        navigation.navigateTo(OnboardingScreen)
    }

    private suspend fun deleteAllData() {
        accountRepository.deleteAll()
        transactionRepository.deleteAll()
        categoryRepository.deleteAll()
        tagRepository.deleteAll()
        writeSettingsDao.deleteAll()
        writePlannedPaymentRuleDao.deleteAll()
        userDao.deleteAll()
        writeBudgetDao.deleteAll()
        writeLoanDao.deleteAll()
        writeLoanRecordDao.deleteAll()
        exchangeRatesRepository.deleteAll()
    }
}
