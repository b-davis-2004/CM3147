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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.AppDestinations
import com.example.myapplication.model.InventoryItem
import com.example.myapplication.model.UserProfile
import com.example.myapplication.ui.components.AppBar
import com.example.myapplication.ui.components.FilledCardExample
import com.example.myapplication.ui.components.PieChart
import com.example.myapplication.ui.screens.InventoryEditScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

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
    var loggedInProfile by remember { mutableStateOf<UserProfile?>(null) }
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    // Maps storing isolated profiles and inventory lists per username
    val userProfiles = remember { mutableStateMapOf<String, UserProfile>() }
    val userInventories = remember {
        mutableStateMapOf<String, androidx.compose.runtime.snapshots.SnapshotStateList<InventoryItem>>()
    }

    if (loggedInProfile == null) {
        LoginScreen(
            existingProfiles = userProfiles,
            onLogin = { profile ->
                userProfiles[profile.username] = profile
                loggedInProfile = profile
            }
        )
    } else {
        val username = loggedInProfile!!.username
        val currentInventory = userInventories.getOrPut(username) {
            mutableStateListOf(
                InventoryItem("$username - Diapers Size 1", 50, 500),
                InventoryItem("$username - Diapers Size 2", 100, 600),
                InventoryItem("Bottles", 5, 12),
                InventoryItem("Pacifiers", 2, 10)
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
                            FilledCardExample()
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

//https://api.api-ninjas.com/v1/babynames
//saving Api for later :)
