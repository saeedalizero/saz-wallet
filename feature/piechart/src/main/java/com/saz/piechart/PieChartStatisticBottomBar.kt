package com.saz.piechart

import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.saz.base.model.TransactionType
import com.saz.design.system.income
import com.saz.design.system.onIncome
import com.saz.ui.R
import com.saz.ui.component.SazBottomActionBar
import com.saz.ui.component.expressivePress

@Composable
fun BoxWithConstraintsScope.PieChartStatisticBottomBar(
    type: TransactionType,
    onClose: () -> Unit,
    onAdd: (TransactionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    SazBottomActionBar(
        onNavigateBack = onClose,
        modifier = modifier,
        navigationIcon = Icons.Rounded.Close,
        navigationContentDescription = stringResource(R.string.close),
    ) {
        val isIncome = type == TransactionType.INCOME
        Button(
            shapes = ButtonDefaults.shapes(),
            onClick = { onAdd(type) },
            modifier = Modifier.weight(1f).expressivePress(),
            colors = if (isIncome) {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.income,
                    contentColor = MaterialTheme.colorScheme.onIncome,
                )
            } else {
                ButtonDefaults.buttonColors()
            },
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (isIncome) R.string.add_income else R.string.add_expense
                )
            )
        }
    }
}

@Preview
@Composable
private fun PreviewBottomBar() {
    com.saz.legacy.SazWalletPreview {
        PieChartStatisticBottomBar(
            type = TransactionType.INCOME,
            onAdd = {},
            onClose = {}
        )
    }
}
