package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.network.BabyNameApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.kotlinx.dataframe.api.rows

@Composable
fun BabyNamesScreen(
    favouriteNames: SnapshotStateList<String>,
    modifier: Modifier = Modifier
) {

    var gender by remember {
        mutableStateOf("boy")
    }

    var namesList by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "👶 Baby Name Recommendations",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "Discover beautiful baby names and save your favourites for your little one."
                )
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "Choose Gender",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            Button(
                onClick = {
                    gender = "boy"
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("👶 Boy")
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Button(
                onClick = {
                    gender = "girl"
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("👶 Girl")
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            onClick = {

                isLoading = true
                errorMessage = ""

                coroutineScope.launch {

                    try {

                        val df = withContext(
                            Dispatchers.IO
                        ) {

                            BabyNameApiService
                                .fetchBabyNamesDataFrame(
                                    gender
                                )
                        }

                        namesList =
                            df.rows()
                                .map { row ->
                                    row.values()
                                        .first()
                                        .toString()
                                }

                    } catch (e: Exception) {

                        errorMessage =
                            e.localizedMessage
                                ?: "Failed to load names"

                    } finally {

                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("✨ Find Baby Names")
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        if (namesList.isNotEmpty()) {

            Text(
                text = "${namesList.size} names found",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }

        if (isLoading) {

            CircularProgressIndicator()

        } else if (errorMessage.isNotBlank()) {

            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )

        } else {

            LazyColumn {

                items(namesList) { babyName ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = babyName,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )

                            Text(
                                text = "✨ Recommended baby name"
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Button(
                                onClick = {

                                    if (
                                        !favouriteNames.contains(
                                            babyName
                                        )
                                    ) {

                                        favouriteNames.add(
                                            babyName
                                        )
                                    }
                                }
                            ) {

                                Text(
                                    if (
                                        favouriteNames.contains(
                                            babyName
                                        )
                                    )
                                        "❤️ Saved"
                                    else
                                        "🤍 Save"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
