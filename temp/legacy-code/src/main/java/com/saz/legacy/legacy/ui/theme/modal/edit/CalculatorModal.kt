package com.saz.wallet.ui.theme.modal.edit

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.notkamui.keval.Keval
import com.saz.legacy.SazWalletPreview
import com.saz.legacy.utils.amountToDoubleOrNull
import com.saz.legacy.utils.format
import com.saz.legacy.utils.formatInputAmount
import com.saz.legacy.utils.localDecimalSeparator
import com.saz.legacy.utils.normalizeExpression
import com.saz.ui.R
import com.saz.ui.component.expressivePress
import com.saz.wallet.ui.theme.modal.ModalSet
import com.saz.wallet.ui.theme.modal.SazModal
import java.util.UUID

@SuppressLint("ComposeModifierMissing")
@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun BoxWithConstraintsScope.CalculatorModal(
    initialAmount: Double?,
    visible: Boolean,
    currency: String,
    dismiss: () -> Unit,
    id: UUID = UUID.randomUUID(),
    onCalculation: (Double) -> Unit
) {
    var expression by remember(id, initialAmount) {
        mutableStateOf(initialAmount?.format(currency) ?: "")
    }
    val result = remember(expression) { calculate(expression) }
    val resultText = result?.let { value ->
        val formatted = value.format(currency)
        if (currency.isNotEmpty()) "$currency $formatted" else formatted
    }.orEmpty()

    SazModal(
        id = id,
        visible = visible,
        dismiss = dismiss,
        PrimaryAction = {
            ModalSet(
                modifier = Modifier.testTag("calc_set"),
                label = stringResource(R.string.use_amount, resultText),
                enabled = result != null,
            ) {
                result?.let {
                    onCalculation(it)
                    dismiss()
                }
            }
        }
    ) {
        Spacer(Modifier.height(20.dp))

        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            text = stringResource(R.string.calculator),
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = expression.ifBlank { "0" },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = resultText.ifBlank { "—" },
                style = MaterialTheme.typography.displaySmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CalculatorRow {
                CalculatorKey(
                    text = "AC",
                    tag = "key_C",
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    onClick = { expression = "" },
                )
                CalculatorKey(
                    text = "⌫",
                    tag = "key_backspace",
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = {
                        if (expression.isNotEmpty()) expression = expression.dropLast(1)
                    },
                )
                CalculatorKey(
                    text = "%",
                    tag = "key_%",
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = { expression += "%" },
                )
                CalculatorKey(
                    text = "÷",
                    tag = "key_/",
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { expression = handleOperator(expression, "÷") },
                )
            }
            CalculatorRow {
                listOf("7", "8", "9").forEach { digit ->
                    CalculatorKey(
                        text = digit,
                        tag = "calc_key_$digit",
                        onClick = { appendDigit(expression, digit, currency) { expression = it } },
                    )
                }
                CalculatorKey(
                    text = "×",
                    tag = "key_*",
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { expression = handleOperator(expression, "×") },
                )
            }
            CalculatorRow {
                listOf("4", "5", "6").forEach { digit ->
                    CalculatorKey(
                        text = digit,
                        tag = "calc_key_$digit",
                        onClick = { appendDigit(expression, digit, currency) { expression = it } },
                    )
                }
                CalculatorKey(
                    text = "−",
                    tag = "key_-",
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { expression = handleOperator(expression, "−") },
                )
            }
            CalculatorRow {
                listOf("1", "2", "3").forEach { digit ->
                    CalculatorKey(
                        text = digit,
                        tag = "calc_key_$digit",
                        onClick = { appendDigit(expression, digit, currency) { expression = it } },
                    )
                }
                CalculatorKey(
                    text = "+",
                    tag = "key_+",
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { expression = handleOperator(expression, "+") },
                )
            }
            CalculatorRow {
                CalculatorKey(
                    text = "0",
                    tag = "calc_key_0",
                    modifier = Modifier.weight(1f),
                    onClick = { appendDigit(expression, "0", currency) { expression = it } },
                )
                CalculatorKey(
                    text = localDecimalSeparator(),
                    tag = "calc_key_decimal_separator",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        expression = formatExpression(
                            expression = expression + localDecimalSeparator(),
                            currency = currency,
                        )
                    },
                )
                CalculatorKey(
                    text = "=",
                    tag = "key_=",
                    modifier = Modifier.weight(2f),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = {
                        result?.let { expression = it.format(currency) }
                    },
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CalculatorRow(content: @Composable Row.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content(this)
    }
}

@Composable
private fun CalculatorKey(
    text: String,
    tag: String,
    modifier: Modifier = Modifier.weight(1f),
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(color)
            .expressivePress()
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLargeEmphasized,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
        )
    }
}

private fun appendDigit(
    expression: String,
    digit: String,
    currency: String,
    onUpdate: (String) -> Unit,
) {
    onUpdate(
        formatExpression(
            expression = expression + digit,
            currency = currency,
        )
    )
}

private fun handleOperator(expression: String, operator: String): String =
    if (expression.isNotEmpty() && expression.last().isOperator()) {
        expression.dropLast(1) + operator
    } else {
        expression + operator
    }

fun Char.isOperator(): Boolean = when (this) {
    '+', '−', '×', '÷' -> true
    else -> false
}

private fun formatExpression(expression: String, currency: String): String {
    var formattedExpression = expression
    expression
        .split("(", ")", "÷", "×", "−", "+", "%")
        .filter(String::isNotBlank)
        .forEach { part ->
            if (part.amountToDoubleOrNull() != null) {
                val formattedPart = formatInputAmount(
                    currency = currency,
                    amount = part,
                    newSymbol = "",
                )
                if (formattedPart != null) {
                    formattedExpression = formattedExpression.replace(part, formattedPart)
                }
            }
        }
    return formattedExpression
}

private fun calculate(expression: String): Double? = runCatching {
    val normalized = expression
        .replace('÷', '/')
        .replace('×', '*')
        .replace('−', '-')
        .normalizeExpression()
    val withPercentages = Regex("""(\d+(?:\.\d+)?)%""")
        .replace(normalized) { match -> "(${match.groupValues[1]}/100)" }
    val safeExpression = if (withPercentages.startsWith("-")) "0$withPercentages" else withPercentages
    Keval.eval(safeExpression)
}.getOrNull()

@Preview
@Composable
private fun Preview() {
    SazWalletPreview {
        BoxWithConstraintsScopePreview {
            CalculatorModal(
                visible = true,
                initialAmount = 2500.0,
                currency = "PKR",
                dismiss = {},
                onCalculation = {},
            )
        }
    }
}

@Composable
private fun BoxWithConstraintsScopePreview(content: @Composable BoxWithConstraintsScope.() -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(content = content)
}
