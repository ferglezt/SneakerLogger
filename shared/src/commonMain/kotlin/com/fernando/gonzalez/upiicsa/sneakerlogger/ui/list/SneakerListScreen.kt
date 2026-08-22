package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.Sneaker
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.model.SortOption
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common.SwipeToDeleteItem
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common.rememberFileExporter
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common.rememberFileImporter
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toDisplayString
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SneakerListScreen(
    onAddSneakerClick: () -> Unit,
    onSneakerClick: (Long) -> Unit,
    viewModel: SneakerListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val fileExporter = rememberFileExporter()
    val fileImporter = rememberFileImporter(onFilePicked = viewModel::onImportFilePicked)

    LaunchedEffect(uiState.sortOption, uiState.query) {
        if (uiState.sneakers.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.exportRequest.collect { (fileName, json) -> fileExporter.export(fileName, json) }
    }

    LaunchedEffect(Unit) {
        viewModel.importConfirmationRequest.collect { json -> pendingImportJson = json }
    }

    LaunchedEffect(Unit) {
        viewModel.message.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    if (pendingImportJson != null) {
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            title = { Text("Replace collection?") },
            text = {
                Text(
                    "Importing will permanently delete your current sneaker collection and " +
                        "replace it with the imported one. This action cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onImportConfirmed(pendingImportJson.orEmpty())
                    pendingImportJson = null
                }) {
                    Text("Replace")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Sort by",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp),
                )
                HorizontalDivider()
                SortOption.entries.forEach { option ->
                    val onSelect = {
                        viewModel.onSortOptionChange(option)
                        scope.launch { drawerState.close() }
                        Unit
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onSelect)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = uiState.sortOption == option, onClick = onSelect)
                        Text(text = option.label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch { drawerState.close() }
                            viewModel.onExportClick()
                        }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Export collection")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch { drawerState.close() }
                            fileImporter.import()
                        }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Import collection")
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Sneakers") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Sort options")
                        }
                    },
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = onAddSneakerClick) {
                    Icon(Icons.Default.Add, contentDescription = "Add sneaker")
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                TextField(
                    value = uiState.query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    placeholder = { Text("Search sneakers") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                )

                if (uiState.sneakers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (uiState.query.isBlank()) {
                                "Your collection is empty. Tap + to add a sneaker."
                            } else {
                                "No sneakers match your search."
                            },
                        )
                    }
                } else {
                    LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 88.dp)) {
                        items(uiState.sneakers, key = { it.id }) { sneaker ->
                            SwipeToDeleteItem(
                                confirmTitle = "Delete ${sneaker.name}?",
                                confirmMessage = "This will also delete its entire wear history. This action cannot be undone.",
                                onDelete = { viewModel.onDeleteSneaker(sneaker.id) },
                            ) {
                                SneakerRow(sneaker = sneaker, onClick = { onSneakerClick(sneaker.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

private val SortOption.label: String
    get() = when (this) {
        SortOption.LEAST_RECENTLY_WORN -> "Least recently worn"
        SortOption.MOST_RECENTLY_WORN -> "Most recently worn"
        SortOption.HIGHEST_WEAR_COUNT -> "Highest wear count"
        SortOption.LOWEST_WEAR_COUNT -> "Lowest wear count"
        SortOption.NAME_ASC -> "Name (A–Z)"
        SortOption.NAME_DESC -> "Name (Z–A)"
    }

@Composable
private fun SneakerRow(sneaker: Sneaker, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = sneaker.imagePath?.let { "file://$it" },
            contentDescription = sneaker.name,
            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop,
        )
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(text = sneaker.name, style = MaterialTheme.typography.titleMedium)
            val subtitle = sneaker.lastWornDate?.let { "Last worn ${it.toDisplayString()}" }
                ?: "Never worn"
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Worn ${sneaker.wearCount} time${if (sneaker.wearCount == 1L) "" else "s"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
