package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.DatabaseProvider
import com.example.myapplication.data.entity.UserEntity
import com.example.myapplication.model.AppDestinations
import com.example.myapplication.model.InventoryItem
import com.example.myapplication.ui.components.AppBar
import com.example.myapplication.ui.components.PieChart
import com.example.myapplication.ui.screens.BabyNamesScreen
import com.example.myapplication.ui.screens.InventoryEditScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MyApplicationApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun MyApplicationApp() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.getDatabase(context) }
    val userDao = database.userDao()

    var loggedInProfile by remember { mutableStateOf<UserEntity?>(null) }
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    var existingUsers by remember { mutableStateOf<List<UserEntity>>(emptyList()) }

    val favouriteNames = remember {
        mutableStateListOf<String>()
    }


    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            existingUsers = userDao.getAllUsers()
        }
    }

    // Maps storing isolated inventory lists per username
    val userInventories = remember {
        mutableStateMapOf<String, androidx.compose.runtime.snapshots.SnapshotStateList<InventoryItem>>()
    }

    if (loggedInProfile == null) {
        LoginScreen(
            existingUsers = existingUsers,
            onLogin = { user ->
                loggedInProfile = user
                CoroutineScope(Dispatchers.IO).launch {
                    userDao.insertUser(user)
                    existingUsers = userDao.getAllUsers()
                }
            }
        )
    } else {
        val username = loggedInProfile!!.username
        val currentInventory = userInventories.getOrPut(username) {
            mutableStateListOf(
                InventoryItem("Diapers Size 1", 0, 500),
                InventoryItem("Diapers Size 2", 0, 600),
                InventoryItem("Bottles", 0, 12),
                InventoryItem("Pacifiers", 0, 10)
            )
        }

        NavigationSuiteScaffold(
            navigationSuiteItems = {
                AppDestinations.entries.forEach {
                    item(
                        icon = {
                            Icon(
                                painterResource(it.icon),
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
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    AppBar(
                        title = { Text("${currentDestination.label} (${loggedInProfile!!.momsName})") }
                    )
                }
            ) { innerPadding ->
                when (currentDestination) {
                    AppDestinations.HOME -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Welcome Back, ${loggedInProfile!!.momsName}!",
                                        style = MaterialTheme.typography.headlineSmall
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Let's prepare for baby's arrival! Track your inventory and stay prepared for every change, feed, and sleep.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            PieChart(
                                inventory = currentInventory,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    AppDestinations.INVENTORY -> {
                        InventoryEditScreen(
                            inventory = currentInventory,
                            onUpdateItem = { index, newItem ->
                                currentInventory[index] = newItem
                            },
                            onAddItem = { newItem ->
                                currentInventory.add(newItem)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                    AppDestinations.NAMES -> {
                        BabyNamesScreen(
                            favouriteNames = favouriteNames,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                    AppDestinations.PROFILE -> {
                        Box(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = "Parent Profile Details",
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                    Text(
                                        text = "Mom's Name: ${loggedInProfile!!.momsName}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = "Baby's Name: ${loggedInProfile!!.babysName.ifBlank { "Not specified" }}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = "Baby Gender: ${loggedInProfile!!.babyGender.ifBlank { "Not specified" }}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = "Due Date: ${loggedInProfile!!.dueDate.ifBlank { "Not specified" }}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = "❤️ Favourite Baby Names",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(top = 16.dp)
                                    )

                                    if (favouriteNames.isEmpty()) {

                                        Text(
                                            text = "No saved baby names yet.",
                                            modifier = Modifier.padding(top = 8.dp)
                                        )

                                    } else {

                                        favouriteNames.forEach { name ->

                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 8.dp)
                                            ) {

                                                Text(
                                                    text = name,
                                                    modifier = Modifier.padding(12.dp)
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { loggedInProfile = null },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Logout / Switch Profile")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
