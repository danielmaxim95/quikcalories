package com.maxddev.quikcalories

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maxddev.quikcalories.data.AppDatabase
import com.maxddev.quikcalories.ui.ActivitiesViewModel
import com.maxddev.quikcalories.ui.ActivitiesViewModelFactory
import com.maxddev.quikcalories.ui.FoodViewModel
import com.maxddev.quikcalories.ui.FoodViewModelFactory
import com.maxddev.quikcalories.ui.WeightViewModel
import com.maxddev.quikcalories.ui.WeightViewModelFactory
import com.maxddev.quikcalories.ui.theme.QuikcaloriesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuikcaloriesTheme {
                QuikcaloriesApp()
            }
        }
    }
}

@Composable
fun QuikcaloriesApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.FOOD) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            when (currentDestination) {
                AppDestinations.FOOD -> FoodScreen(modifier = Modifier.padding(innerPadding))
                AppDestinations.ACTIVITIES -> ActivitiesScreen(modifier = Modifier.padding(innerPadding))
                AppDestinations.WEIGH -> WeightScreen(modifier = Modifier.padding(innerPadding))
                AppDestinations.SETTINGS -> SettingsScreen(modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    FOOD("Food", Icons.Default.Home),
    ACTIVITIES("Activities", Icons.Default.Favorite),
    WEIGH("Weigh", Icons.Default.Star),
    SETTINGS("Settings", Icons.Default.Settings),
}

@Composable
fun FoodScreen(
    modifier: Modifier = Modifier,
    foodViewModel: FoodViewModel = viewModel(factory = FoodViewModelFactory(AppDatabase.getDatabase(LocalContext.current).foodEntryDao()))
) {
    var newMealCalories by remember { mutableIntStateOf(400) }
    val dailySummary by foodViewModel.dailySummary.collectAsState()
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("quikcalories_settings", Context.MODE_PRIVATE) }
    val calorieLimit = sharedPreferences.getInt("calorie_limit", 2000)

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Button(
                onClick = { newMealCalories = (newMealCalories - 50).coerceAtLeast(0) },
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Remove 50 calories")
            }
            TextField(
                value = newMealCalories.toString(),
                onValueChange = {
                    newMealCalories = it.toIntOrNull() ?: 0
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .weight(1f)
            )
            Button(
                onClick = { newMealCalories += 50 },
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add 50 calories")
            }
        }
        Button(
            onClick = { foodViewModel.addMeal(newMealCalories) },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Add Meal")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(dailySummary) { daily ->
                val color = if (daily.netCalories > calorieLimit) Color.Red else Color.Unspecified
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = daily.date, color = color)
                    Text(text = "${daily.foodCalories} kcal", color = color)
                }
            }
        }
    }
}

@Composable
fun ActivitiesScreen(
    modifier: Modifier = Modifier,
    activitiesViewModel: ActivitiesViewModel = viewModel(factory = ActivitiesViewModelFactory(AppDatabase.getDatabase(LocalContext.current).activityEntryDao()))
) {
    var newActivityCalories by remember { mutableIntStateOf(400) }
    val weeklyCalories by activitiesViewModel.weeklyCalories.collectAsState()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Button(
                onClick = { newActivityCalories = (newActivityCalories - 50).coerceAtLeast(0) },
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Remove 50 calories")
            }
            TextField(
                value = newActivityCalories.toString(),
                onValueChange = {
                    newActivityCalories = it.toIntOrNull() ?: 0
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .weight(1f)
            )
            Button(
                onClick = { newActivityCalories += 50 },
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add 50 calories")
            }
        }
        Button(
            onClick = { activitiesViewModel.addActivity(newActivityCalories) },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Add Activity")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(weeklyCalories) { weekly ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = weekly.date)
                    Text(text = "${weekly.value} kcal")
                }
            }
        }
    }
}

@Composable
fun WeightScreen(
    modifier: Modifier = Modifier,
    weightViewModel: WeightViewModel = viewModel(factory = WeightViewModelFactory(AppDatabase.getDatabase(LocalContext.current).weightEntryDao()))
) {
    var newWeight by remember { mutableFloatStateOf(70.0F) }
    val weights by weightViewModel.weights.collectAsState()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Button(
                onClick = { newWeight = (newWeight - 0.1F).coerceAtLeast(0F) },
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Remove 100 grams")
            }
            TextField(
                value = newWeight.toString(),
                onValueChange = {
                    newWeight = it.toFloatOrNull() ?: 0F
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .weight(1f)
            )
            Button(
                onClick = { newWeight += 0.1F },
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add 100 grams")
            }
        }
        Button(
            onClick = { weightViewModel.addWeight(newWeight) },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Add Weigh")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(weights) { weight ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = weight.date)
                    Text(text = "${weight.value}")
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("quikcalories_settings", Context.MODE_PRIVATE) }
    var calorieLimit by rememberSaveable { mutableIntStateOf(sharedPreferences.getInt("calorie_limit", 2000)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Daily Calorie Limit", style = MaterialTheme.typography.titleLarge)
        Text(
            "When the total calories for a day exceed this limit, the entry will be highlighted in red on the Food screen.",
            style = MaterialTheme.typography.bodyMedium
        )
        TextField(
            value = calorieLimit.toString(),
            onValueChange = {
                val newLimit = it.toIntOrNull() ?: 0
                calorieLimit = newLimit
                sharedPreferences.edit { putInt("calorie_limit", newLimit) }
            },
            label = { Text("Calorie Limit") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun QuikcaloriesAppPreview() {
    QuikcaloriesTheme {
        QuikcaloriesApp()
    }
}
