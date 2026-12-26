package com.saz.legacy.domain.deprecated.logic

import androidx.compose.ui.graphics.toArgb
import arrow.core.raise.either
import com.saz.data.db.dao.read.AccountDao
import com.saz.data.model.Account
import com.saz.data.model.AccountId
import com.saz.data.model.primitive.AssetCode
import com.saz.data.model.primitive.ColorInt
import com.saz.data.model.primitive.IconAsset
import com.saz.data.model.primitive.NotBlankTrimmedString
import com.saz.data.repository.AccountRepository
import com.saz.data.repository.CurrencyRepository
import com.saz.legacy.utils.ioThread
import com.saz.wallet.domain.deprecated.logic.WalletAccountLogic
import com.saz.wallet.domain.deprecated.logic.model.CreateAccountData
import com.saz.wallet.domain.pure.util.nextOrderNum
import java.util.UUID
import javax.inject.Inject
import com.saz.legacy.datamodel.Account as LegacyAccount

class AccountCreator @Inject constructor(
    private val accountLogic: WalletAccountLogic,
    private val accountDao: AccountDao,
    private val accountRepository: AccountRepository,
    private val currencyRepository: CurrencyRepository,
) {

    suspend fun createAccount(
        data: CreateAccountData,
        onRefreshUI: suspend () -> Unit
    ) {
        ioThread {
            val account = either {
                Account(
                    id = AccountId(value = UUID.randomUUID()),
                    name = NotBlankTrimmedString.from(data.name).bind(),
                    asset = AssetCode.from(data.currency).bind(),
                    color = ColorInt(data.color.toArgb()),
                    icon = data.icon?.let(IconAsset::from)?.getOrNull(),
                    includeInBalance = data.includeBalance,
                    orderNum = accountDao.findMaxOrderNum().nextOrderNum(),
                    creditLimit = data.creditLimit,
                )
            }.getOrNull() ?: return@ioThread
            accountRepository.save(account)

            val legacyAccount = LegacyAccount(
                name = data.name,
                currency = data.currency,
                color = data.color.toArgb(),
                icon = data.icon,
                includeInBalance = data.includeBalance,
                creditLimit = data.creditLimit,
                orderNum = accountDao.findMaxOrderNum().nextOrderNum(),
                isSynced = false,
                id = account.id.value
            )
            accountLogic.adjustBalance(
                account = legacyAccount,
                actualBalance = 0.0,
                newBalance = data.balance
            )
        }

        onRefreshUI()
    }

    suspend fun editAccount(
        legacyAccount: LegacyAccount,
        newBalance: Double,
        onRefreshUI: suspend () -> Unit
    ) {
        val updatedLegacyAccount = legacyAccount.copy(
            isSynced = false
        )
        ioThread {
            val edited = legacyAccount.toDomainAccount(currencyRepository).getOrNull()
                ?: return@ioThread
            val original = accountRepository.findById(edited.id)
            val account = if (original?.creditCardGroupId != null) {
                edited.copy(
                    asset = original.asset,
                    creditCardGroupId = original.creditCardGroupId,
                    creditLimitShared = original.creditLimitShared,
                    creditExchangeRate = original.creditExchangeRate,
                )
            } else {
                edited
            }
            val group = account.creditCardGroupId
            if (group != null) {
                val members = accountRepository.findAll().filter { it.creditCardGroupId == group }
                val primaryName = if (account.id == group) {
                    account.name.value
                } else {
                    account.name.value.removeSuffix(" · ${account.asset.code}")
                }
                accountRepository.saveMany(
                    members.map { member ->
                        (if (member.id == account.id) account else member).copy(
                            name = NotBlankTrimmedString.unsafe(
                                if (member.id == group) primaryName else "$primaryName · ${member.asset.code}"
                            ),
                            color = account.color,
                            icon = account.icon,
                        )
                    }
                )
            } else {
                accountRepository.save(account)
            }

            accountLogic.adjustBalance(
                account = updatedLegacyAccount,
                actualBalance = accountLogic.calculateAccountBalance(updatedLegacyAccount),
                newBalance = newBalance
            )
        }

        onRefreshUI()
    }
}
