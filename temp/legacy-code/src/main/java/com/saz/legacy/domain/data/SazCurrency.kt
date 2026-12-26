package com.saz.wallet.domain.data

import androidx.compose.runtime.Immutable
import com.saz.legacy.utils.getDefaultFIATCurrency
import java.util.Currency

@Immutable
data class SazCurrency(
    val code: String,
    val name: String,
    val isCrypto: Boolean
) {
    companion object {
        private const val CRYPTO_DECIMAL = 18
        private const val FIAT_DECIMAL = 2

        private val CRYPTO = setOf(
            SazCurrency(
                code = "BTC",
                name = "Bitcoin",
                isCrypto = true
            ),
            SazCurrency(
                code = "ETH",
                name = "Ethereum",
                isCrypto = true
            ),
            SazCurrency(
                code = "USDT",
                name = "Tether USD",
                isCrypto = true
            ),
            SazCurrency(
                code = "BNB",
                name = "Binance Coin",
                isCrypto = true
            ),
            SazCurrency(
                code = "ADA",
                name = "Cardano",
                isCrypto = true
            ),
            SazCurrency(
                code = "XRP",
                name = "Ripple",
                isCrypto = true
            ),
            SazCurrency(
                code = "DOGE",
                name = "Dogecoin",
                isCrypto = true
            ),
            SazCurrency(
                code = "USDC",
                name = "USD Coin",
                isCrypto = true
            ),
            SazCurrency(
                code = "DOT",
                name = "Polkadot",
                isCrypto = true
            ),
            SazCurrency(
                code = "UNI",
                name = "Uniswap",
                isCrypto = true
            ),
            SazCurrency(
                code = "BUSD",
                name = "Binance USD",
                isCrypto = true
            ),
            SazCurrency(
                code = "BCH",
                name = "Bitcoin Cash",
                isCrypto = true
            ),
            SazCurrency(
                code = "SOL",
                name = "Solana",
                isCrypto = true
            ),
            SazCurrency(
                code = "LTC",
                name = "Litecoin",
                isCrypto = true
            ),
            SazCurrency(
                code = "LINK",
                name = "ChainLink Token",
                isCrypto = true
            ),
            SazCurrency(
                code = "SHIB",
                name = "Shiba Inu coin",
                isCrypto = true
            ),
            SazCurrency(
                code = "LUNA",
                name = "Terra",
                isCrypto = true
            ),
            SazCurrency(
                code = "AVAX",
                name = "Avalanche",
                isCrypto = true
            ),
            SazCurrency(
                code = "MATIC",
                name = "Polygon",
                isCrypto = true
            ),
            SazCurrency(
                code = "CRO",
                name = "Cronos",
                isCrypto = true
            ),
            SazCurrency(
                code = "WBTC",
                name = "Wrapped Bitcoin",
                isCrypto = true
            ),
            SazCurrency(
                code = "ALGO",
                name = "Algorand",
                isCrypto = true
            ),
            SazCurrency(
                code = "XLM",
                name = "Stellar",
                isCrypto = true
            ),
            SazCurrency(
                code = "MANA",
                name = "Decentraland",
                isCrypto = true
            ),
            SazCurrency(
                code = "AXS",
                name = "Axie Infinity",
                isCrypto = true
            ),
            SazCurrency(
                code = "DAI",
                name = "Dai",
                isCrypto = true
            ),
            SazCurrency(
                code = "ICP",
                name = "Internet Computer",
                isCrypto = true
            ),
            SazCurrency(
                code = "ATOM",
                name = "Cosmos",
                isCrypto = true
            ),
            SazCurrency(
                code = "FIL",
                name = "Filecoin",
                isCrypto = true
            ),
            SazCurrency(
                code = "ETC",
                name = "Ethereum Classic",
                isCrypto = true
            ),
            SazCurrency(
                code = "DASH",
                name = "Dash",
                isCrypto = true
            ),
            SazCurrency(
                code = "TRX",
                name = "Tron",
                isCrypto = true
            ),
            SazCurrency(
                code = "TON",
                name = "Tonchain",
                isCrypto = true
            ),
        )

        fun getAvailable(): List<SazCurrency> {
            return Currency.getAvailableCurrencies()
                .map {
                    SazCurrency(
                        code = it.currencyCode,
                        name = it.displayName,
                        isCrypto = false
                    )
                }
                .plus(CRYPTO)
        }

        fun fromCode(code: String): SazCurrency? {
            if (code.isBlank()) return null

            val crypto = CRYPTO.find { it.code == code }
            if (crypto != null) {
                return crypto
            }

            return try {
                val fiat = Currency.getInstance(code)
                SazCurrency(
                    fiatCurrency = fiat
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun getDefault(): SazCurrency = SazCurrency(
            fiatCurrency = getDefaultFIATCurrency()
        )

        fun getDecimalPlaces(assetCode: String): Int =
            if (fromCode(assetCode) in CRYPTO) CRYPTO_DECIMAL else FIAT_DECIMAL
    }

    constructor(fiatCurrency: Currency) : this(
        code = fiatCurrency.currencyCode,
        name = fiatCurrency.displayName,
        isCrypto = false
    )
}
