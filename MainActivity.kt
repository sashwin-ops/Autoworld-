package com.autoworld.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val Ink = Color(0xFF101216)
private val Panel = Color(0xFF20242B)
private val Gold = Color(0xFFE3B85C)
private val Muted = Color(0xFFADB3BD)

 data class Car(
    val id: Long,
    val name: String,
    val brand: String,
    val category: String,
    val priceInr: Long,
    val fuel: String,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AutoWorldApp() }
    }
}

@Composable
fun AutoWorldApp() {
    var cars by remember {
        mutableStateOf(listOf(
            Car(1, "Punch", "Tata", "Budget", 600000, "Petrol / CNG", "Compact SUV for city and family use"),
            Car(2, "Nexon", "Tata", "Premium", 800000, "Petrol / Diesel / EV", "Feature-rich compact SUV"),
            Car(3, "Creta", "Hyundai", "Premium", 1100000, "Petrol / Diesel", "Popular mid-size SUV"),
            Car(4, "C-Class", "Mercedes-Benz", "Luxury", 6100000, "Petrol / Diesel", "Premium luxury sedan"),
            Car(5, "Fortuner", "Toyota", "Luxury", 3300000, "Diesel / Petrol", "Full-size SUV")
        ))
    }
    var isAdmin by remember { mutableStateOf(false) }
    var currency by remember { mutableStateOf("INR") }
    var category by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    var selectedCar by remember { mutableStateOf<Car?>(null) }
    var showAdd by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, onPrimary = Ink, background = Ink, surface = Panel,
        onBackground = Color.White, onSurface = Color.White, secondary = Gold
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            if (isAdmin) {
                AdminScreen(cars, onBack = { isAdmin = false }, onAdd = { showAdd = true }, onDelete = { id -> cars = cars.filterNot { it.id == id } })
            } else {
                CustomerScreen(
                    cars = cars, currency = currency, onCurrency = { currency = it },
                    category = category, onCategory = { category = it }, search = search,
                    onSearch = { search = it }, onAdmin = { isAdmin = true },
                    onSelect = { selectedCar = it }
                )
            }
            if (showAdd) {
                AddCarDialog(onDismiss = { showAdd = false }, onSave = { car ->
                    cars = cars + car.copy(id = (cars.maxOfOrNull { it.id } ?: 0L) + 1L)
                    showAdd = false
                })
            }
            selectedCar?.let { car -> CarDetailsDialog(car, currency) { selectedCar = null } }
        }
    }
}

@Composable
fun CustomerScreen(
    cars: List<Car>, currency: String, onCurrency: (String) -> Unit,
    category: String, onCategory: (String) -> Unit, search: String,
    onSearch: (String) -> Unit, onAdmin: () -> Unit, onSelect: (Car) -> Unit
) {
    val visible = cars.filter {
        (category == "All" || it.category == category) &&
            ("${it.brand} ${it.name}".contains(search, ignoreCase = true))
    }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("AUTOWORLD", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("EXPLORE. COMPARE. DRIVE.", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                }
                IconButton(onClick = onAdmin) { Icon(Icons.Default.AdminPanelSettings, "Owner admin", tint = Gold) }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(20.dp)) {
                Text("FIND YOUR DREAM CAR", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Text("The right car.\nThe right price.", fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Discover Indian launches, family favourites and luxury machines.", color = Muted, fontSize = 13.sp)
            }
        }
        item {
            Text("DISPLAY CURRENCY", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf("INR", "USD", "Both").forEachIndexed { index, value ->
                    SegmentedButton(selected = currency == value, onClick = { onCurrency(value) }, shape = SegmentedButtonDefaults.itemShape(index, 3)) { Text(when(value) { "INR" -> "₹ INR"; "USD" -> "$ USD"; else -> "Both" }) }
                }
            }
        }
        item {
            OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search brand or model") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Budget", "Premium", "Luxury").forEach { label ->
                    FilterChip(selected = category == label, onClick = { onCategory(label) }, label = { Text(label) })
                }
            }
        }
        item { Text("FEATURED CARS  ·  ${visible.size}", color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        items(visible, key = { it.id }) { car -> CarCard(car, currency, onClick = { onSelect(car) }) }
        item { Text("Prices shown are indicative ex-showroom starting prices. Confirm with the authorised dealer.", color = Muted, fontSize = 10.sp) }
    }
}

@Composable
fun CarCard(car: Car, currency: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(car.brand.uppercase(), color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(car.name, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("${car.category} · ${car.fuel}", color = Muted, fontSize = 12.sp)
            }
            Surface(color = Color(0xFF34302A), shape = RoundedCornerShape(30.dp)) { Text(car.category, color = Gold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
        }
        Spacer(Modifier.height(12.dp))
        Text(car.description, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                if (currency != "USD") Text(formatInr(car.priceInr), color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                if (currency != "INR") Text("${formatUsd(car.priceInr)} approx.", color = if (currency == "USD") Gold else Muted, fontSize = if (currency == "USD") 19.sp else 12.sp, fontWeight = FontWeight.Bold)
                Text("Indicative ex-showroom", color = Muted, fontSize = 9.sp)
            }
            Text("VIEW DETAILS  →", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CarDetailsDialog(car: Car, currency: String, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("${car.brand} ${car.name}") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(car.description)
            Text("Category: ${car.category}")
            Text("Fuel: ${car.fuel}")
            if (currency != "USD") Text("Price: ${formatInr(car.priceInr)}")
            if (currency != "INR") Text("USD: ${formatUsd(car.priceInr)} approx.")
            Text("Specifications, variants, safety ratings and dealer on-road prices will be added to the connected catalogue.", color = Muted, fontSize = 12.sp)
        } }, confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } })
}

@Composable
fun AdminScreen(cars: List<Car>, onBack: () -> Unit, onAdd: () -> Unit, onDelete: (Long) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
            Column {
                Text("OWNER DASHBOARD", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Local prototype · owner controls", color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Manage showroom inventory", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Add cars or remove sample entries. Production owner login and cloud sync must be configured before publishing.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("ADD A CAR") }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cars, key = { it.id }) { car ->
                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${car.brand} ${car.name}", fontWeight = FontWeight.Bold)
                        Text("${formatInr(car.priceInr)} · ${car.category}", color = Muted, fontSize = 12.sp)
                    }
                    IconButton(onClick = { onDelete(car.id) }) { Icon(Icons.Default.DeleteOutline, "Delete", tint = Color(0xFFFF7777)) }
                }
            }
        }
    }
}

@Composable
fun AddCarDialog(onDismiss: () -> Unit, onSave: (Car) -> Unit) {
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Budget") }
    var fuel by remember { mutableStateOf("Petrol") }
    val valid = brand.isNotBlank() && model.isNotBlank() && (price.toLongOrNull() ?: 0L) > 0L
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Add a car") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(brand, { brand = it }, label = { Text("Brand") }, singleLine = true)
            OutlinedTextField(model, { model = it }, label = { Text("Model") }, singleLine = true)
            OutlinedTextField(price, { price = it.filter(Char::isDigit) }, label = { Text("Starting price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            Text("Category", color = Muted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { listOf("Budget", "Premium", "Luxury").forEach { FilterChip(selected = category == it, onClick = { category = it }, label = { Text(it) }) } }
            OutlinedTextField(fuel, { fuel = it }, label = { Text("Fuel / powertrain") }, singleLine = true)
        } }, confirmButton = { TextButton(enabled = valid, onClick = { onSave(Car(0, model.trim(), brand.trim(), category, price.toLong(), fuel.trim(), "Added by AutoWorld owner")) }) { Text("Save") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

private fun formatInr(amount: Long): String = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(amount).replace("INR", "₹")
private fun formatUsd(amountInr: Long): String = NumberFormat.getCurrencyInstance(Locale.US).format(amountInr / 84.0)
