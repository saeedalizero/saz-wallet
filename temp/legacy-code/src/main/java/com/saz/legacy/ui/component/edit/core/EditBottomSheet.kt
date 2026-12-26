package com.saz.wallet.ui.edit.core

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saz.base.model.TransactionType
import com.saz.design.l0_system.UI
import com.saz.design.l0_system.style
import com.saz.legacy.SazWalletPreview
import com.saz.legacy.datamodel.Account
import com.saz.legacy.sazWalletCtx
import com.saz.legacy.utils.addKeyboardListener
import com.saz.legacy.utils.clickableNoIndication
import com.saz.legacy.utils.consumeClicks
import com.saz.legacy.utils.densityScope
import com.saz.legacy.utils.format
import com.saz.legacy.utils.hideKeyboard
import com.saz.legacy.utils.keyboardOnlyWindowInsets
import com.saz.legacy.utils.lerp
import com.saz.legacy.utils.navigationBarInsets
import com.saz.legacy.utils.onScreenStart
import com.saz.legacy.utils.rememberInteractionSource
import com.saz.legacy.utils.rememberSwipeListenerState
import com.saz.legacy.utils.springBounce
import com.saz.legacy.utils.verticalSwipeListener
import com.saz.ui.R
import com.saz.ui.component.expressivePress
import com.saz.wallet.domain.data.SazCurrency
import com.saz.wallet.ui.theme.Gradient
import com.saz.wallet.ui.theme.Green
import com.saz.wallet.ui.theme.GreenDark
import com.saz.wallet.ui.theme.GreenLight
import com.saz.wallet.ui.theme.Saz
import com.saz.wallet.ui.theme.SazDark
import com.saz.wallet.ui.theme.components.ActionsRow
import com.saz.wallet.ui.theme.components.BalanceRow
import com.saz.wallet.ui.theme.components.CircleButton
import com.saz.wallet.ui.theme.components.SazButton
import com.saz.wallet.ui.theme.components.SazIcon
import com.saz.wallet.ui.theme.findContrastTextColor
import com.saz.wallet.ui.theme.modal.DURATION_MODAL_ANIM
import com.saz.wallet.ui.theme.modal.ModalSave
import com.saz.wallet.ui.theme.modal.ModalSet
import com.saz.wallet.ui.theme.modal.edit.AmountModal
import com.saz.wallet.ui.theme.modal.edit.CalculatorModal
import com.saz.wallet.ui.theme.toComposeColor
import kotlinx.collections.immutable.toImmutableList
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

@Deprecated("Old design system. Use `:saz-design` and Material3")
const val SWIPE_UP_EXPANDED_THRESHOLD = 200

private enum class AccountPickerTarget { Source, Destination }

@Suppress("LongMethod", "LongParameterList", "UnusedParameter", "ParameterNaming", "CyclomaticComplexMethod")
@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun BoxWithConstraintsScope.EditBottomSheet(
    initialTransactionId: UUID?,
    type: TransactionType,
    accounts: List<Account>,
    selectedAccount: Account?,
    toAccount: Account?,
    amount: Double,
    currency: String,
    accountBaseCurrency: String,
    amountModalShown: Boolean,
    setAmountModalShown: (Boolean) -> Unit,
    ActionButton: @Composable () -> Unit,
    onAmountChanged: (Double) -> Unit,
    onSelectedAccountChanged: (Account) -> Unit,
    onToAccountChanged: (Account) -> Unit,
    onAddNewAccount: () -> Unit,
    modifier: Modifier = Modifier, // Modifier comes after other parameters
    convertedAmount: Double? = null,
    convertedAmountCurrencyCode: String? = null,
    onSetTransactionType: (TransactionType) -> Unit = {},
    contentScrollState: ScrollState? = null,
    HeaderContent: @Composable ColumnScope.() -> Unit = {},
    DetailsBeforeAccount: @Composable ColumnScope.() -> Unit = {},
    DetailsAfterAccount: @Composable ColumnScope.() -> Unit = {},
) {
    val sheetScrollState = contentScrollState ?: rememberScrollState()
    var accountPickerTarget by remember { mutableStateOf<AccountPickerTarget?>(null) }
    var calculatorModalShown by remember { mutableStateOf(false) }
    val calculatorModalId = remember { UUID.randomUUID() }
    val rootView = LocalView.current
    var keyboardShown by remember { mutableStateOf(false) }

    onScreenStart {
        rootView.addKeyboardListener {
            keyboardShown = it
        }
    }

    val keyboardShownInsetDp by animateDpAsState(
        targetValue = densityScope {
            if (keyboardShown) keyboardOnlyWindowInsets().bottom.toDp() else 0.dp
        },
        animationSpec = tween(DURATION_MODAL_ANIM)
    )
    val navBarPadding by animateDpAsState(
        targetValue = densityScope {
            if (keyboardShown) 0.dp else navigationBarInsets().bottom.toDp()
        },
        animationSpec = tween(DURATION_MODAL_ANIM)
    )

    var bottomBarHeight by remember { mutableIntStateOf(0) }

    var internalExpanded by remember { mutableStateOf(true) }
    val expanded = internalExpanded && !keyboardShown

    val percentExpanded by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = springBounce()
    )
    val percentCollapsed = 1f - percentExpanded

    val showConvertedAmountText by remember(convertedAmount) {
        if (type == TransactionType.TRANSFER && convertedAmount != null && convertedAmountCurrencyCode != null) {
            mutableStateOf(
                "${
                    convertedAmount.format(
                        SazCurrency.getDecimalPlaces(
                            convertedAmountCurrencyCode
                        )
                    )
                } $convertedAmountCurrencyCode"
            )
        } else {
            mutableStateOf(null)
        }
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .verticalScroll(sheetScrollState)
            .statusBarsPadding()
            .padding(top = 24.dp)
//            .drawColoredShadow(
//                color = UI.colors.mediumInverse,
//                alpha = if (UI.colors.isLight) 0.3f else 0.2f,
//                borderRadius = 24.dp,
//                shadowRadius = 24.dp
//            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = UI.shapes.r2Top
            )
            .background(UI.colors.pure, UI.shapes.r2Top)
            .verticalSwipeListener(
                sensitivity = SWIPE_UP_EXPANDED_THRESHOLD,
                state = rememberSwipeListenerState(),
                onSwipeUp = {
                    hideKeyboard(rootView)
                    internalExpanded = true
                },
                onSwipeDown = {
                    internalExpanded = false
                }
            )
            .consumeClicks(rememberInteractionSource())
    ) {
        // Accounts label
        val label = when (type) {
            TransactionType.INCOME -> stringResource(R.string.add_money_to)
            TransactionType.EXPENSE -> stringResource(R.string.pay_with)
            TransactionType.TRANSFER -> stringResource(R.string.from)
        }

        SheetHeader(
            percentExpanded = percentExpanded,
            label = label,
            type = type,
            showAddHeading = initialTransactionId == null,
            onSetTransactionType = onSetTransactionType,
            selectedAccount = selectedAccount,
            toAccount = toAccount,
            baseCurrency = accountBaseCurrency,
            onChooseSource = { accountPickerTarget = AccountPickerTarget.Source },
            onChooseDestination = { accountPickerTarget = AccountPickerTarget.Destination }
        )

        HeaderContent()

        val spacerAboveAmount = lerp(28, 16, percentCollapsed)
        Spacer(Modifier.height(spacerAboveAmount.dp))

        if (type == TransactionType.TRANSFER && percentExpanded < 1f) {
            TransferRowMini(
                percentCollapsed = percentCollapsed,
                fromAccount = selectedAccount,
                toAccount = toAccount,
                onSetExpanded = {
                    internalExpanded = true
                }
            )
        }

        Amount(
            type = type,
            amount = amount,
            currency = currency,
            label = label,
            account = selectedAccount,
            showConvertedAmountText = showConvertedAmountText,
            percentExpanded = percentExpanded,
            onShowAmountModal = {
                setAmountModalShown(true)
            },
            onShowCalculatorModal = {
                calculatorModalShown = true
            },
            onAccountMiniClick = {
                hideKeyboard(rootView)
                internalExpanded = true
            },
        )

        DetailsBeforeAccount()

        if (type != TransactionType.TRANSFER) {
            Spacer(Modifier.height(16.dp))
            Text(
                modifier = Modifier.padding(start = 24.dp),
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            AccountSelector(
                account = selectedAccount,
                baseCurrency = accountBaseCurrency,
                onClick = { accountPickerTarget = AccountPickerTarget.Source },
                modifier = Modifier.padding(horizontal = 24.dp).testTag("from_account"),
            )
        }

        DetailsAfterAccount()

        val lastSpacer = lerp(20f, 8f, percentCollapsed)
        if (lastSpacer > 0) {
            Spacer(Modifier.height(lastSpacer.dp))
        }
//
        // system stuff + keyboard padding
        Spacer(Modifier.height(densityScope { bottomBarHeight.toDp() }))
        Spacer(Modifier.height(keyboardShownInsetDp))
    }

    BottomBar(
        keyboardShown = keyboardShown,
        expanded = expanded,
        internalExpanded = internalExpanded,
        setInternalExpanded = {
            internalExpanded = it
        },
        setBottomBarHeight = {
            bottomBarHeight = it
        },

        keyboardShownInsetDp = keyboardShownInsetDp,
        navBarPadding = navBarPadding,

        ActionButton = ActionButton
    )

    val amountModalId = remember(initialTransactionId, amount) {
        UUID.randomUUID()
    }
    AmountModal(
        id = amountModalId,
        visible = amountModalShown,
        currency = currency,
        initialAmount = amount.takeIf { it > 0 },
        Header = {
            Spacer(Modifier.height(24.dp))

            Text(
                modifier = Modifier.padding(start = 32.dp),
                text = stringResource(R.string.account),
                style = UI.typo.b1.style(
                    color = UI.colors.pureInverse,
                    fontWeight = FontWeight.ExtraBold
                )
            )

            Spacer(Modifier.height(16.dp))

            AccountSelector(
                account = selectedAccount,
                baseCurrency = accountBaseCurrency,
                onClick = { accountPickerTarget = AccountPickerTarget.Source },
                modifier = Modifier.padding(horizontal = 24.dp)
                    .testTag("amount_modal_account"),
            )
        },
        amountSpacerTop = 32.dp,
        dismiss = {
            setAmountModalShown(false)
        }
    ) {
        onAmountChanged(it)
    }

    CalculatorModal(
        id = calculatorModalId,
        visible = calculatorModalShown,
        initialAmount = amount.takeIf { it > 0 },
        currency = currency,
        dismiss = { calculatorModalShown = false },
        onCalculation = onAmountChanged,
    )

    accountPickerTarget?.let { target ->
        AccountPickerSheet(
            title = stringResource(
                when {
                    target == AccountPickerTarget.Destination -> R.string.choose_to_account
                    type == TransactionType.TRANSFER -> R.string.choose_from_account
                    else -> R.string.choose_account
                }
            ),
            accounts = accounts.toImmutableList(),
            selectedAccount = if (target == AccountPickerTarget.Source) selectedAccount else toAccount,
            baseCurrency = accountBaseCurrency,
            onSelect = if (target == AccountPickerTarget.Source) {
                onSelectedAccountChanged
            } else {
                onToAccountChanged
            },
            onAddAccount = onAddNewAccount,
            onDismiss = { accountPickerTarget = null },
        )
    }
}

@Composable
private fun BottomBar(
    keyboardShown: Boolean,
    keyboardShownInsetDp: Dp,
    setBottomBarHeight: (Int) -> Unit,
    expanded: Boolean,
    internalExpanded: Boolean,
    setInternalExpanded: (Boolean) -> Unit,
    navBarPadding: Dp,
    ActionButton: @Composable () -> Unit
) {
    val sazContext = sazWalletCtx()

    ActionsRow(
        modifier = Modifier
            .onSizeChanged {
                setBottomBarHeight(it.height)
            }
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)

                val systemOffsetBottom = keyboardShownInsetDp.toPx()
                val visibleHeight = placeable.height * 1f
                val y = sazContext.screenHeight - visibleHeight - systemOffsetBottom

                layout(placeable.width, placeable.height) {
                    placeable.place(
                        0,
                        y.roundToInt()
                    )
                }
            }
//            .gradientCutBackground()
            .padding(bottom = 12.dp)
            .padding(bottom = navBarPadding),
        lineColor = Color.Transparent
    ) {
        Spacer(Modifier.width(24.dp))

        val expandRotation by animateFloatAsState(
            targetValue = if (expanded) 0f else -180f,
            animationSpec = springBounce()
        )

        val rootView = LocalView.current
        CircleButton(
            modifier = Modifier.rotate(expandRotation),
            icon = R.drawable.ic_expand_more,
            contentDescription = stringResource(if (expanded) R.string.collapse else R.string.expand),
        ) {
            setInternalExpanded(!internalExpanded || keyboardShown)
            hideKeyboard(rootView)
        }

        Spacer(Modifier.weight(1f))

        ActionButton()

        Spacer(Modifier.width(24.dp))
    }
}

@Composable
@Suppress("ParameterNaming", "MultipleEmitters")
private fun TransferRowMini(
    percentCollapsed: Float,
    fromAccount: Account?,
    toAccount: Account?,
    onSetExpanded: () -> Unit
) {
    Row(
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)

                val height = placeable.height * (percentCollapsed)

                layout(placeable.width, height.roundToInt()) {
                    placeable.placeRelative(
                        x = 0,
                        y = 0
                    )
                }
            }
            .alpha(percentCollapsed)
            .clickableNoIndication(rememberInteractionSource()) {
                onSetExpanded()
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(24.dp))

        val fromColor = fromAccount?.color?.toComposeColor() ?: Saz
        val fromContrastColor = findContrastTextColor(fromColor)
        SazButton(
            text = fromAccount?.name ?: "Null",
            iconStart = R.drawable.ic_accounts,
            backgroundGradient = Gradient.solid(fromColor),
            iconTint = fromContrastColor,
            textStyle = UI.typo.b2.style(
                color = fromContrastColor,
                fontWeight = FontWeight.ExtraBold
            ),
            padding = 10.dp,
        ) {
            onSetExpanded()
        }

        SazIcon(
            icon = R.drawable.ic_arrow_right,
            tint = UI.colors.pureInverse
        )

        val toColor = toAccount?.color?.toComposeColor() ?: Saz
        val toContrastColor = findContrastTextColor(toColor)
        SazButton(
            text = toAccount?.name ?: "Null",
            iconStart = R.drawable.ic_accounts,
            backgroundGradient = Gradient.solid(toColor),
            iconTint = toContrastColor,
            textStyle = UI.typo.b2.style(
                color = toContrastColor,
                fontWeight = FontWeight.ExtraBold
            ),
            padding = 10.dp,
        ) {
            onSetExpanded()
        }
    }

    val transferMiniBottomSpacer = 20 * percentCollapsed
    if (transferMiniBottomSpacer > 0f) {
        Spacer(modifier = Modifier.height(transferMiniBottomSpacer.dp))
    }
}

@Composable
@Suppress("ParameterNaming")
private fun SheetHeader(
    percentExpanded: Float,
    label: String,
    type: TransactionType,
    showAddHeading: Boolean,
    onSetTransactionType: (TransactionType) -> Unit,
    selectedAccount: Account?,
    toAccount: Account?,
    baseCurrency: String,
    onChooseSource: () -> Unit,
    onChooseDestination: () -> Unit,
) {
    if (percentExpanded > 0.01f) {
        Column(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)

//                    val x = lerp(0, sazContext.screenWidth, (1f - percentExpanded))
                    val height = placeable.height * percentExpanded

                    layout(placeable.width, height.roundToInt()) {
                        placeable.placeRelative(
                            x = 0,
                            y = -(height * (1f - percentExpanded)).roundToInt(),
                        )
                    }
                }
                .alpha(percentExpanded)
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                modifier = Modifier.padding(horizontal = 24.dp),
                text = stringResource(if (showAddHeading) R.string.add_transaction else R.string.edit),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(3.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp),
            ) {
                TransactionTypeChoice(
                    type = TransactionType.INCOME,
                    selected = type == TransactionType.INCOME,
                    onClick = { onSetTransactionType(TransactionType.INCOME) },
                    shape = RoundedCornerShape(topStart = 21.dp, bottomStart = 21.dp, topEnd = 4.dp, bottomEnd = 4.dp),
                    modifier = Modifier.weight(1f),
                )
                TransactionTypeChoice(
                    type = TransactionType.EXPENSE,
                    selected = type == TransactionType.EXPENSE,
                    onClick = { onSetTransactionType(TransactionType.EXPENSE) },
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.weight(1f),
                )
                TransactionTypeChoice(
                    type = TransactionType.TRANSFER,
                    selected = type == TransactionType.TRANSFER,
                    onClick = { onSetTransactionType(TransactionType.TRANSFER) },
                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 21.dp, bottomEnd = 21.dp),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(20.dp))

            if (type == TransactionType.TRANSFER) {
                Text(
                    modifier = Modifier.padding(start = 32.dp),
                    text = label,
                    style = UI.typo.b1.style(
                        color = UI.colors.pureInverse,
                        fontWeight = FontWeight.ExtraBold
                    )
                )

                Spacer(Modifier.height(8.dp))

                AccountSelector(
                    account = selectedAccount,
                    baseCurrency = baseCurrency,
                    onClick = onChooseSource,
                    modifier = Modifier.padding(horizontal = 24.dp).testTag("from_account"),
                )
                Spacer(Modifier.height(24.dp))

                Text(
                    modifier = Modifier.padding(start = 32.dp),
                    text = stringResource(R.string.to),
                    style = UI.typo.b1.style(
                        color = UI.colors.pureInverse,
                        fontWeight = FontWeight.ExtraBold
                    )
                )

                Spacer(Modifier.height(8.dp))

                AccountSelector(
                    account = toAccount,
                    baseCurrency = baseCurrency,
                    onClick = onChooseDestination,
                    modifier = Modifier.padding(horizontal = 24.dp).testTag("to_account"),
                )
            }
        }
    }
}


@Composable
private fun TransactionTypeChoice(
    type: TransactionType,
    selected: Boolean,
    onClick: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val label = when (type) {
        TransactionType.INCOME -> stringResource(R.string.income)
        TransactionType.EXPENSE -> stringResource(R.string.expense)
        TransactionType.TRANSFER -> stringResource(R.string.transfer)
    }
    val icon = when (type) {
        TransactionType.INCOME -> R.drawable.ic_income
        TransactionType.EXPENSE -> R.drawable.ic_expense
        TransactionType.TRANSFER -> R.drawable.ic_transfer
    }
    val selectedContainer = when (type) {
        TransactionType.INCOME -> MaterialTheme.colorScheme.tertiaryContainer
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.errorContainer
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.primaryContainer
    }
    val selectedContent = when (type) {
        TransactionType.INCOME -> MaterialTheme.colorScheme.onTertiaryContainer
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.onErrorContainer
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val contentColor = if (selected) selectedContent else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier.expressivePress(),
        onClick = onClick,
        shape = shape,
        color = if (selected) selectedContainer else Color.Transparent,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SazIcon(
                icon = icon,
                tint = contentColor,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun Amount(
    type: TransactionType,
    amount: Double,
    currency: String,
    percentExpanded: Float,
    label: String,
    account: Account?,
    onShowAmountModal: () -> Unit,
    onShowCalculatorModal: () -> Unit,
    showConvertedAmountText: String? = null,
    onAccountMiniClick: () -> Unit

) {
    val percentCollapsed = 1f - percentExpanded
    val balanceFontSize = lerp(40, 30, percentCollapsed)
    val currencyFontSize = lerp(30, 18, percentCollapsed)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .expressivePress()
                .clickableNoIndication(rememberInteractionSource()) {
                    onShowAmountModal()
                }
                .testTag("edit_amount_balance_row"),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.amount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    BalanceRow(
                        currency = currency,
                        balance = amount,
                        spacerCurrency = 8.dp,
                        balanceFontSize = balanceFontSize.sp,
                        currencyFontSize = currencyFontSize.sp,
                        currencyUpfront = false,
                    )
                    if (showConvertedAmountText != null) {
                        Text(
                            text = showConvertedAmountText,
                            style = UI.typo.nB2.style(
                                color = UI.colors.pureInverse,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .expressivePress()
                        .clickableNoIndication(rememberInteractionSource()) {
                            onShowCalculatorModal()
                        }
                        .testTag("amount_calculator_button"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    androidx.compose.foundation.layout.Box(
                        contentAlignment = Alignment.Center,
                    ) {
                        SazIcon(
                            icon = R.drawable.ic_custom_calculator_m,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            contentDescription = stringResource(R.string.calculator),
                        )
                    }
                }
            }
        }

        if (percentExpanded < 1f && type != TransactionType.TRANSFER) {
            Spacer(Modifier.width(8.dp))
            LabelAccountMini(
                percentExpanded = percentExpanded,
                label = label,
                account = account,
                onClick = onAccountMiniClick,
            )
        }
    }
}

@Composable
private fun LabelAccountMini(
    percentExpanded: Float,
    label: String,
    account: Account?,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)

                val width = placeable.width * (1f - percentExpanded)

                layout(width.roundToInt(), placeable.height) {
                    placeable.placeRelative(
                        x = 0,
                        y = 0
                    )
                }
            }
            .alpha(1f - percentExpanded)
            .clickableNoIndication(
                interactionSource = rememberInteractionSource(),
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = UI.typo.nC.style(
                color = UI.colors.mediumInverse,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = account?.name?.uppercase(Locale.getDefault()) ?: "",
            style = UI.typo.nB2.style(
                color = UI.colors.pureInverse,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
}

@Preview
@Composable
private fun Preview() {
    SazWalletPreview {
        val acc1 = Account("Cash", color = Green.toArgb())

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
        ) {
            EditBottomSheet(
                amountModalShown = false,
                setAmountModalShown = {},
                initialTransactionId = null,
                type = TransactionType.INCOME,
                ActionButton = {
                    ModalSet {
                    }
                },
                accounts = listOf(
                    acc1,
                    Account("DSK", color = GreenDark.toArgb()),
                    Account("phyre", color = GreenLight.toArgb()),
                    Account("Revolut", color = SazDark.toArgb()),
                ),
                selectedAccount = acc1,
                toAccount = null,
                amount = 12350.0,
                currency = "BGN",
                accountBaseCurrency = "BGN",
                onAmountChanged = {},
                onSelectedAccountChanged = {},
                onToAccountChanged = {},
                onAddNewAccount = {}
            )
        }
    }
}

@Preview
@Composable
private fun Preview_Transfer() {
    SazWalletPreview {
        val acc1 = Account("Cash", color = Green.toArgb())
        val acc2 = Account("DSK", color = GreenDark.toArgb())

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
        ) {
            EditBottomSheet(
                amountModalShown = false,
                setAmountModalShown = {},
                initialTransactionId = UUID.randomUUID(),
                ActionButton = {
                    ModalSave {
                    }
                },
                type = TransactionType.TRANSFER,
                accounts = listOf(
                    acc1,
                    acc2,
                    Account("phyre", color = GreenLight.toArgb(), icon = "cash"),
                    Account("Revolut", color = SazDark.toArgb()),
                ),
                selectedAccount = acc1,
                toAccount = acc2,
                amount = 12350.0,
                currency = "BGN",
                accountBaseCurrency = "BGN",
                onAmountChanged = {},
                onSelectedAccountChanged = {},
                onToAccountChanged = {},
                onAddNewAccount = {}
            )
        }
    }
}
