package com.saz.data.di

import android.content.Context
import com.saz.data.db.DbTransactionRunner
import com.saz.data.db.RoomDbTransactionRunner
import com.saz.data.db.SazRoomDatabase
import com.saz.data.db.dao.read.AccountDao
import com.saz.data.db.dao.read.BudgetDao
import com.saz.data.db.dao.read.CategoryDao
import com.saz.data.db.dao.read.ExchangeRatesDao
import com.saz.data.db.dao.read.LoanDao
import com.saz.data.db.dao.read.LoanRecordDao
import com.saz.data.db.dao.read.PlannedPaymentRuleDao
import com.saz.data.db.dao.read.SettingsDao
import com.saz.data.db.dao.read.TagAssociationDao
import com.saz.data.db.dao.read.TagDao
import com.saz.data.db.dao.read.TransactionDao
import com.saz.data.db.dao.read.UserDao
import com.saz.data.db.dao.write.WriteAccountDao
import com.saz.data.db.dao.write.WriteBudgetDao
import com.saz.data.db.dao.write.WriteCategoryDao
import com.saz.data.db.dao.write.WriteExchangeRatesDao
import com.saz.data.db.dao.write.WriteLoanDao
import com.saz.data.db.dao.write.WriteLoanRecordDao
import com.saz.data.db.dao.write.WritePlannedPaymentRuleDao
import com.saz.data.db.dao.write.WriteSettingsDao
import com.saz.data.db.dao.write.WriteTagAssociationDao
import com.saz.data.db.dao.write.WriteTagDao
import com.saz.data.db.dao.write.WriteTransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RoomDbModule {

    @Provides
    @Singleton
    fun provideSazRoomDatabase(
        @ApplicationContext appContext: Context,
    ): SazRoomDatabase {
        return SazRoomDatabase.create(
            applicationContext = appContext,
        )
    }

    @Provides
    fun provideDbTransactionRunner(db: SazRoomDatabase): DbTransactionRunner {
        return RoomDbTransactionRunner(db)
    }

    @Provides
    fun provideUserDao(db: SazRoomDatabase): UserDao {
        return db.userDao
    }

    @Provides
    fun provideAccountDao(db: SazRoomDatabase): AccountDao {
        return db.accountDao
    }

    @Provides
    fun provideTransactionDao(db: SazRoomDatabase): TransactionDao {
        return db.transactionDao
    }

    @Provides
    fun provideCategoryDao(db: SazRoomDatabase): CategoryDao {
        return db.categoryDao
    }

    @Provides
    fun provideBudgetDao(db: SazRoomDatabase): BudgetDao {
        return db.budgetDao
    }

    @Provides
    fun provideSettingsDao(db: SazRoomDatabase): SettingsDao {
        return db.settingsDao
    }

    @Provides
    fun provideLoanDao(db: SazRoomDatabase): LoanDao {
        return db.loanDao
    }

    @Provides
    fun provideLoanRecordDao(db: SazRoomDatabase): LoanRecordDao {
        return db.loanRecordDao
    }

    @Provides
    fun providePlannedPaymentRuleDao(db: SazRoomDatabase): PlannedPaymentRuleDao {
        return db.plannedPaymentRuleDao
    }

    @Provides
    fun provideTagDao(db: SazRoomDatabase): TagDao {
        return db.tagDao
    }

    @Provides
    fun provideTagAssociationDao(db: SazRoomDatabase): TagAssociationDao {
        return db.tagAssociationDao
    }

    @Provides
    fun provideExchangeRatesDao(
        roomDatabase: SazRoomDatabase
    ): ExchangeRatesDao {
        return roomDatabase.exchangeRatesDao
    }

    @Provides
    fun provideWriteAccountDao(db: SazRoomDatabase): WriteAccountDao {
        return db.writeAccountDao
    }

    @Provides
    fun provideWriteTransactionDao(db: SazRoomDatabase): WriteTransactionDao {
        return db.writeTransactionDao
    }

    @Provides
    fun provideWriteCategoryDao(db: SazRoomDatabase): WriteCategoryDao {
        return db.writeCategoryDao
    }

    @Provides
    fun provideWriteBudgetDao(db: SazRoomDatabase): WriteBudgetDao {
        return db.writeBudgetDao
    }

    @Provides
    fun provideWriteSettingsDao(db: SazRoomDatabase): WriteSettingsDao {
        return db.writeSettingsDao
    }

    @Provides
    fun provideWriteLoanDao(db: SazRoomDatabase): WriteLoanDao {
        return db.writeLoanDao
    }

    @Provides
    fun provideWriteLoanRecordDao(db: SazRoomDatabase): WriteLoanRecordDao {
        return db.writeLoanRecordDao
    }

    @Provides
    fun provideWritePlannedPaymentRuleDao(db: SazRoomDatabase): WritePlannedPaymentRuleDao {
        return db.writePlannedPaymentRuleDao
    }

    @Provides
    fun provideWriteExchangeRatesDao(db: SazRoomDatabase): WriteExchangeRatesDao {
        return db.writeExchangeRatesDao
    }

    @Provides
    fun provideWriteTagDao(db: SazRoomDatabase): WriteTagDao {
        return db.writeTagDao
    }

    @Provides
    fun provideWriteTagAssociationDao(db: SazRoomDatabase): WriteTagAssociationDao {
        return db.writeTagAssociationDao
    }
}
