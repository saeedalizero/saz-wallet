package com.saz

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.runtime.Composable
import com.saz.balance.BalanceScreen
import com.saz.budgets.BudgetScreen
import com.saz.categories.CategoriesScreen
import com.saz.contributors.ContributorsScreenImpl
import com.saz.disclaimer.DisclaimerScreenImpl
import com.saz.exchangerates.ExchangeRatesScreen
import com.saz.features.FeaturesScreenImpl
import com.saz.importdata.csv.CSVScreen
import com.saz.importdata.csvimport.ImportCSVScreen
import com.saz.loans.loan.LoansScreen
import com.saz.loans.loandetails.LoanDetailsScreen
import com.saz.main.MainScreen
import com.saz.navigation.BalanceScreen
import com.saz.navigation.BudgetScreen
import com.saz.navigation.CSVScreen
import com.saz.navigation.CategoriesScreen
import com.saz.navigation.CloudSyncScreen
import com.saz.navigation.ContributorsScreen
import com.saz.navigation.DisclaimerScreen
import com.saz.navigation.EditPlannedScreen
import com.saz.navigation.EditTransactionScreen
import com.saz.navigation.ExchangeRatesScreen
import com.saz.navigation.FeaturesScreen
import com.saz.navigation.ImportScreen
import com.saz.navigation.LoanDetailsScreen
import com.saz.navigation.LoansScreen
import com.saz.navigation.MainScreen
import com.saz.navigation.OnboardingScreen
import com.saz.navigation.PieChartStatisticScreen
import com.saz.navigation.PlannedPaymentsScreen
import com.saz.navigation.ReleasesScreen
import com.saz.navigation.ReportScreen
import com.saz.navigation.Screen
import com.saz.navigation.SearchScreen
import com.saz.navigation.SettingsScreen
import com.saz.navigation.TransactionsScreen
import com.saz.onboarding.OnboardingScreen
import com.saz.piechart.PieChartStatisticScreen
import com.saz.planned.edit.EditPlannedScreen
import com.saz.planned.list.PlannedPaymentsScreen
import com.saz.releases.ReleasesScreenImpl
import com.saz.reports.ReportScreen
import com.saz.search.SearchScreen
import com.saz.settings.SettingsScreen
import com.saz.settings.cloudsync.CloudSyncScreen
import com.saz.transaction.EditTransactionScreen
import com.saz.transactions.TransactionsScreen

@ExperimentalFoundationApi
@ExperimentalAnimationApi
@Composable
@Suppress("CyclomaticComplexMethod", "FunctionNaming")
fun BoxWithConstraintsScope.SazNavGraph(screen: Screen?) {
    when (screen) {
        null -> {
            // show nothing
        }

        is MainScreen -> MainScreen(screen = screen)
        is OnboardingScreen -> OnboardingScreen(screen = screen)
        is ExchangeRatesScreen -> ExchangeRatesScreen()
        is EditTransactionScreen -> EditTransactionScreen(screen = screen)
        is TransactionsScreen -> TransactionsScreen(screen = screen)
        is PieChartStatisticScreen -> PieChartStatisticScreen(screen = screen)
        is CategoriesScreen -> CategoriesScreen(screen = screen)
        is SettingsScreen -> SettingsScreen()
        is CloudSyncScreen -> CloudSyncScreen(screen = screen)
        is PlannedPaymentsScreen -> PlannedPaymentsScreen(screen = screen)
        is EditPlannedScreen -> EditPlannedScreen(screen = screen)
        is BalanceScreen -> BalanceScreen(screen = screen)
        is ImportScreen -> ImportCSVScreen(screen = screen)
        is ReportScreen -> ReportScreen(screen = screen)
        is BudgetScreen -> BudgetScreen(screen = screen)
        is LoansScreen -> LoansScreen(screen = screen)
        is LoanDetailsScreen -> LoanDetailsScreen(screen = screen)
        is SearchScreen -> SearchScreen(screen = screen)
        is CSVScreen -> CSVScreen(screen = screen)
        FeaturesScreen -> FeaturesScreenImpl()
        ContributorsScreen -> ContributorsScreenImpl()
        ReleasesScreen -> ReleasesScreenImpl()
        DisclaimerScreen -> DisclaimerScreenImpl()
    }
}
