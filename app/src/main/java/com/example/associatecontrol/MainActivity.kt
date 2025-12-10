package com.example.associatecontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AssociateControlApp()
            }
        }
    }
}

data class AssociateAllocation(
    val name: String,
    val quantity: Int,
    val unitPrice: Double
)

@Composable
fun AssociateControlApp(totalBudget: Double = 150.0) {
    val allocations = remember {
        mutableStateListOf(
            AssociateAllocation("Ana", 1, 15.0),
            AssociateAllocation("Bruno", 2, 20.0),
            AssociateAllocation("Clara", 0, 10.0)
        )
    }
    val priceInputs = remember { mutableStateMapOf<String, String>() }
    allocations.forEach { allocation ->
        if (!priceInputs.containsKey(allocation.name)) {
            priceInputs[allocation.name] = String.format(Locale.US, "%.2f", allocation.unitPrice)
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val currentTotal = allocations.sumOf { it.quantity * it.unitPrice }
    val remaining = (totalBudget - currentTotal).coerceAtLeast(0.0)

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            BudgetSummary(
                totalBudget = totalBudget,
                currentTotal = currentTotal,
                remaining = remaining
            )

            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(allocations, key = { _, allocation -> allocation.name }) { index, allocation ->
                    AssociateCard(
                        allocation = allocation,
                        priceInput = priceInputs[allocation.name].orEmpty(),
                        onIncrement = {
                            val projectedTotal = allocations.sumOf { it.quantity * it.unitPrice } + allocation.unitPrice
                            if (projectedTotal <= totalBudget) {
                                allocations[index] = allocation.copy(quantity = allocation.quantity + 1)
                                errorMessage = null
                            } else {
                                errorMessage = "${errorMessageText(totalBudget)}"
                            }
                        },
                        onDecrement = {
                            val newQuantity = (allocation.quantity - 1).coerceAtLeast(0)
                            allocations[index] = allocation.copy(quantity = newQuantity)
                            errorMessage = null
                        },
                        onPriceChange = { newValue ->
                            priceInputs[allocation.name] = newValue
                            val parsed = newValue.replace(',', '.').toDoubleOrNull()
                            if (parsed != null) {
                                val baseTotal = allocations.sumOf { it.quantity * it.unitPrice }
                                val projectedTotal = baseTotal - (allocation.quantity * allocation.unitPrice) + (allocation.quantity * parsed)
                                if (projectedTotal <= totalBudget) {
                                    allocations[index] = allocation.copy(unitPrice = parsed)
                                    errorMessage = null
                                } else {
                                    errorMessage = "${errorMessageText(totalBudget)}"
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BudgetSummary(totalBudget: Double, currentTotal: Double, remaining: Double) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResourceSafe(R.string.budget_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "R$ %.2f".format(totalBudget),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                BudgetItem(
                    label = stringResourceSafe(R.string.spent_label),
                    value = currentTotal,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                BudgetItem(
                    label = stringResourceSafe(R.string.remaining_label),
                    value = remaining,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun RowScope.BudgetItem(label: String, value: Double, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f)
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = color)
        Text(
            text = "R$ %.2f".format(value),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = color
        )
    }
}

@Composable
fun AssociateCard(
    allocation: AssociateAllocation,
    priceInput: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onPriceChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = allocation.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Qtd: ${allocation.quantity}", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onDecrement, enabled = allocation.quantity > 0) {
                    Text(text = "-")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onIncrement) {
                    Text(text = "+")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextField(
                value = priceInput,
                onValueChange = onPriceChange,
                label = { Text(text = "Valor unitário") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = TextFieldDefaults.textFieldColors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Subtotal: R$ %.2f".format(allocation.quantity * allocation.unitPrice),
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun stringResourceSafe(id: Int): String {
    return try {
        androidx.compose.ui.res.stringResource(id)
    } catch (_: Exception) {
        ""
    }
}

private fun errorMessageText(totalBudget: Double) = "O valor total não pode ultrapassar ${"R$ %.2f".format(totalBudget)}."

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    MaterialTheme {
        AssociateControlApp()
    }
}
