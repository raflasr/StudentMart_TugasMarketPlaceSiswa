package com.example.studentmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List

data class Product(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val price: String,
    val description: String,
    val category: String = "General"
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            StudentMartTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun StudentMartTheme(content: @Composable () -> Unit) {

    MaterialTheme(

        colorScheme = lightColorScheme(

            primary = Color(0xFFE91E63),
            onPrimary = Color.White,

            primaryContainer = Color(0xFFFCE4EC),
            onPrimaryContainer = Color(0xFF880E4F),

            secondary = Color(0xFFF06292),
            onSecondary = Color.White,

            secondaryContainer = Color(0xFFF8BBD0),

            tertiary = Color(0xFFFF80AB),

            background = Color(0xFFFFF5F8),

            surface = Color.White,

            surfaceVariant = Color(0xFFFCE4EC),

            onBackground = Color(0xFF2C2C2C),
            onSurface = Color(0xFF2C2C2C),

            onSurfaceVariant = Color(0xFF757575),

            outline = Color(0xFFE0AFC2),

            error = Color(0xFFD32F2F),
            onError = Color.White
        ),

        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {

    var currentScreen by remember {
        mutableStateOf("home")
    }

    val productList = remember {
        mutableStateListOf<Product>()
    }

    val snackbarHost = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {

        if (productList.isEmpty()) {

            productList.add(
                Product(
                    name = "Pink Hoodie",
                    price = "120000",
                    description = "Cute oversized hoodie aesthetic style.",
                    category = "Fashion"
                )
            )

            productList.add(
                Product(
                    name = "Strawberry Cake",
                    price = "30000",
                    description = "Sweet soft cake with strawberry cream.",
                    category = "Food"
                )
            )

            productList.add(
                Product(
                    name = "Logo Design",
                    price = "50000",
                    description = "Modern logo design service.",
                    category = "Service"
                )
            )
        }
    }

    Scaffold(

        snackbarHost = {

            SnackbarHost(snackbarHost) { data ->

                Snackbar(
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(data.visuals.message)
                    }
                }
            }
        },

        topBar = {

            when (currentScreen) {

                "home" -> HomeTopBar()

                "add" -> AddTopBar {
                    currentScreen = "home"
                }

                "profile" -> ProfileTopBar()
            }
        },

        bottomBar = {

            NavigationBar {

                NavigationBarItem(

                    selected = currentScreen == "home",

                    onClick = {
                        currentScreen = "home"
                    },

                    icon = {

                        Icon(
                            if (currentScreen == "home")
                                Icons.Default.Home
                            else
                                Icons.Outlined.Home,

                            contentDescription = null
                        )
                    },

                    label = {
                        Text("Home")
                    }
                )

                NavigationBarItem(

                    selected = currentScreen == "profile",

                    onClick = {
                        currentScreen = "profile"
                    },

                    icon = {

                        Icon(
                            if (currentScreen == "profile")
                                Icons.Default.Person
                            else
                                Icons.Outlined.Person,

                            contentDescription = null
                        )
                    },

                    label = {
                        Text("Profile")
                    }
                )
            }
        },

        floatingActionButton = {

            if (currentScreen == "home") {

                ExtendedFloatingActionButton(

                    onClick = {
                        currentScreen = "add"
                    },

                    containerColor = MaterialTheme.colorScheme.primary

                ) {

                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Add Product")
                }
            }
        },

        containerColor = MaterialTheme.colorScheme.background

    ) { innerPadding ->

        Box(
            modifier = Modifier.padding(innerPadding)
        ) {

            AnimatedContent(

                targetState = currentScreen,

                transitionSpec = {
                    fadeIn(tween(250)) togetherWith fadeOut(tween(250))
                },

                label = "screen"

            ) { screen ->

                when (screen) {

                    "home" -> {

                        HomeScreen(

                            products = productList,

                            onDeleteProduct = { product ->

                                productList.remove(product)

                                scope.launch {
                                    snackbarHost.showSnackbar("Product deleted")
                                }
                            }
                        )
                    }

                    "add" -> {

                        AddProductScreen(

                            onProductAdded = { product ->

                                productList.add(0, product)

                                currentScreen = "home"

                                scope.launch {
                                    snackbarHost.showSnackbar("Product added successfully")
                                }
                            }
                        )
                    }

                    "profile" -> {

                        ProfileScreen(
                            productCount = productList.size
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar() {

    TopAppBar(

        title = {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        "S",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    "StudentMart",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTopBar(onBack: () -> Unit) {

    TopAppBar(

        title = {
            Text("Create Product")
        },

        navigationIcon = {

            IconButton(
                onClick = onBack
            ) {

                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTopBar() {

    TopAppBar(
        title = {
            Text("My Profile")
        }
    )
}

@Composable
fun HomeScreen(
    products: List<Product>,
    onDeleteProduct: (Product) -> Unit
) {

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        item {
            GreetingCard(products.size)
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    "Trending Products",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Text("${products.size} items")
            }
        }

        items(products) { product ->

            ProductCard(

                product = product,

                onDelete = {
                    onDeleteProduct(product)
                }
            )
        }
    }
}

@Composable
fun GreetingCard(productCount: Int) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically

        ) {

            Column {

                Text(
                    "Welcome Back 💖",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "You have $productCount active products",
                    color = Color.White
                )
            }

            Icon(
                Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        product.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        product.description,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {

                    Text(
                        product.category,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    formatPrice(product.price),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun AddProductScreen(
    onProductAdded: (Product) -> Unit
) {

    var name by remember {
        mutableStateOf("")
    }

    var price by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var category by remember {
        mutableStateOf("Food")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    val categories = listOf(
        "Food",
        "Fashion",
        "Service",
        "Electronic"
    )

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement = Arrangement.spacedBy(14.dp)

    ) {

        item {

            OutlinedTextField(

                value = name,

                onValueChange = {
                    name = it
                },

                modifier = Modifier.fillMaxWidth(),

                label = {
                    Text("Product Name")
                }
            )
        }

        item {

            OutlinedTextField(

                value = price,

                onValueChange = {

                    price = it.filter { c ->
                        c.isDigit()
                    }
                },

                modifier = Modifier.fillMaxWidth(),

                label = {
                    Text("Price")
                },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )
        }

        item {

            Text(
                "Category",
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(categories) { item ->

                    FilterChip(

                        selected = category == item,

                        onClick = {
                            category = item
                        },

                        label = {
                            Text(item)
                        }
                    )
                }
            }
        }

        item {

            OutlinedTextField(

                value = description,

                onValueChange = {
                    description = it
                },

                modifier = Modifier.fillMaxWidth(),

                label = {
                    Text("Description")
                },

                minLines = 4
            )
        }

        item {

            Button(

                onClick = {

                    loading = true

                    scope.launch {

                        delay(1000)

                        onProductAdded(

                            Product(
                                name = name,
                                price = price,
                                description = description,
                                category = category
                            )
                        )

                        loading = false
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)

            ) {

                if (loading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                } else {

                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Save Product")
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(productCount: Int) {

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment = Alignment.CenterHorizontally

                ) {

                    Box(

                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),

                        contentAlignment = Alignment.Center

                    ) {

                        Text(
                            "SM",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        "Student Seller",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "$productCount products available",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Products",
                    value = "$productCount",
                    icon = Icons.AutoMirrored.Filled.List
                )

                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Orders",
                    value = "12",
                    icon = Icons.Default.ShoppingCart
                )
            }
        }

        item {

            ProfileMenuItem(
                icon = Icons.Default.Edit,
                title = "Edit Profile"
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                icon = Icons.Default.Notifications,
                title = "Notifications"
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                icon = Icons.Default.Info,
                title = "About App"
            )
        }

        item {

            OutlinedButton(

                onClick = {},

                modifier = Modifier.fillMaxWidth(),

                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.error
                )

            ) {

                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    "Logout",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier,
    label: String,
    value: String,
    icon: ImageVector
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp)
    ) {

        Column(

            modifier = Modifier.padding(20.dp),

            horizontalAlignment = Alignment.CenterHorizontally

        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                value,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Text(
                label,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {

        Row(

            modifier = Modifier.padding(16.dp),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                title,
                modifier = Modifier.weight(1f)
            )

            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}

fun formatPrice(price: String): String {

    val number = price.toLongOrNull()
        ?: return "Rp $price"

    val format = NumberFormat.getNumberInstance(
        Locale.forLanguageTag("id-ID")
    )

    return "Rp ${format.format(number)}"
}