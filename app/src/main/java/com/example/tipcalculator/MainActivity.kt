package com.example.tipcalculator

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.common.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { App() } }
    }
}

@Preview(name = "Light", showSystemUi = true)
@Preview(name = "Dark", showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AppPreview() = AppTheme { App() }

@Composable
fun App() {
    var bill by rememberSaveable { mutableStateOf("") }
    var percent by rememberSaveable { mutableStateOf("") }
    var roundUp by rememberSaveable { mutableStateOf(false) }
    val tip = calculateTip(bill.toNumber(), percent.toNumber(), roundUp)

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(32.dp),
        Arrangement.spacedBy(16.dp)
    ) {
        Text("Calculate Tip", style = MaterialTheme.typography.headlineSmall)
        NumberField("Bill Amount", R.drawable.money, bill, ImeAction.Next) { bill = it }
        NumberField("Tip Percentage", R.drawable.percent, percent, ImeAction.Done) { percent = it }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Round up tip?", Modifier.weight(1f))
            Switch(checked = roundUp, onCheckedChange = { roundUp = it })
        }
        Text("Tip Amount: $tip", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun NumberField(label: String, @DrawableRes icon: Int, value: String, action: ImeAction, onChange: (String) -> Unit) {
    TextField(
        leadingIcon = { Icon(painterResource(icon), null, Modifier.size(24.dp)) },
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = action),
        modifier = Modifier.fillMaxWidth()
    )
}

private fun String.toNumber() = replace(',', '.').toDoubleOrNull() ?: 0.0

private fun calculateTip(amount: Double, percent: Double, roundUp: Boolean): String {
    var tip = amount * percent / 100
    if (roundUp) tip = kotlin.math.ceil(tip)
    return java.text.NumberFormat.getCurrencyInstance().format(tip)
}
