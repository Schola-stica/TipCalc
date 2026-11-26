package com.example.tipcalc
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.roundToInt


private const val MATRIC_N = 8

private const val DEFAULT_PEOPLE = 2 + (MATRIC_N % 8)
private const val ROUND_STEP_CENTS = 5 * (1 + (MATRIC_N % 4))
private const val DEFAULT_TIP_PERCENT = 5 + (MATRIC_N % 16)


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TipCalcScreen()
                }
            }
        }
    }
}


private fun roundUpToStep(value: Double,  stepCents:Int): Double {
    val cents = value * 100
    val units = ceil(cents / stepCents - 1e-9)
    return units * stepCents / 100.0
}

private fun money(amount: Double): String = "\$" + "%.2f".format(amount)

@Composable
fun TipCalcScreen() {

    var billText by rememberSaveable { mutableStateOf("") }
    var tipPercent by rememberSaveable { mutableFloatStateOf(DEFAULT_TIP_PERCENT / 100f) }
    var people by rememberSaveable { mutableIntStateOf(DEFAULT_PEOPLE) }


    val bill = billText.toDoubleOrNull() ?: 0.0
    val tip = bill * tipPercent
    val total = bill + tip
    val safePeople = people.coerceAtLeast(1)                 // guard against divide-by-zero
    val perPerson = roundUpToStep(total / safePeople, ROUND_STEP_CENTS)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Tip Calculator", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = billText,
            onValueChange = { billText = it },
            label = { Text("Bill amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Tip: ${(tipPercent * 100).roundToInt()}%")
        Slider(
            value = tipPercent,
            onValueChange = { tipPercent = it },
            valueRange = 0f..0.30f,
            steps = 5
        )


        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("People:", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { if (people > 1) people-- }) { Text("−") }
            Text("$safePeople", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { people++ }) { Text("+") }
        }


        Button(onClick = {
            billText = ""
            tipPercent = DEFAULT_TIP_PERCENT / 100f
        }) { Text("Clear") }

        Spacer(Modifier.weight(1f))
        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tip: ${money(tip)}", style = MaterialTheme.typography.titleLarge)
                Text("Total: ${money(total)}", style = MaterialTheme.typography.titleLarge)
                Text("Per person: ${money(perPerson)}", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TipCalcPreview() {
    MaterialTheme { TipCalcScreen() }
}