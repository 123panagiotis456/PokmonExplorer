@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.pokemonexplorer.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pokemonexplorer.domain.model.PokemonItem
import com.example.pokemonexplorer.ui.components.TypeDropdown
import com.example.pokemonexplorer.viewmodel.HomeViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val uiState by viewModel.state.collectAsState()
    var selectedPokemon by remember { mutableStateOf<PokemonItem?>(null) }

    if (selectedPokemon != null) {
        PokemonDetailsScreen(
            pokemon = selectedPokemon!!,
            onBack = { selectedPokemon = null }
        )
    } else {
        Scaffold(
            topBar = { SmallTopAppBar(title = { Text("Pokémon Explorer") }) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Filter section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                TypeDropdown(
                                    value = uiState.type,
                                    onChange = { viewModel.onTypeSelected(it) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            OutlinedTextField(
                                modifier = Modifier.weight(1f),
                                value = uiState.query,
                                onValueChange = { viewModel.onQueryChanged(it) },
                                label = { Text("Search Pokémon") },
                                singleLine = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    uiState.isLoading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }

                    uiState.error != null -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Error: ${uiState.error}",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    uiState.items.isEmpty() -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) { Text("No Pokémon found") }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.items) { pokemon ->
                                PokemonCard(
                                    pokemon = pokemon,
                                    onClick = { selectedPokemon = pokemon }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Pagination controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { viewModel.loadPage(uiState.page - 1) },
                                enabled = uiState.page > 0 && !uiState.isLoading,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Previous")
                                Spacer(Modifier.width(7.dp))
                                Text("Previous")
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Page ${uiState.page + 1} of ${
                                    ((uiState.totalCount + 19) / 20).coerceAtLeast(1)
                                }",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Button(
                                onClick = { viewModel.loadPage(uiState.page + 1) },
                                enabled = uiState.canLoadMore && !uiState.isLoading,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Next")
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PokemonCard(pokemon: PokemonItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.name,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(pokemon.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun PokemonDetailsScreen(pokemon: PokemonItem, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text(pokemon.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.name,
                modifier = Modifier.size(180.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("HP: ${pokemon.hp}", style = MaterialTheme.typography.titleMedium)
            Text("Attack: ${pokemon.attack}", style = MaterialTheme.typography.titleMedium)
            Text("Defense: ${pokemon.defense}", style = MaterialTheme.typography.titleMedium)
        }
    }
}
