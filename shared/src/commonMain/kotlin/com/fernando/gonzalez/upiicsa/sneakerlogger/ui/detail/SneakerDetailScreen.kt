package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common.SwipeToDeleteItem
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toDisplayString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SneakerDetailScreen(
    sneakerId: Long,
    onBack: () -> Unit,
    onAddWearClick: (Long) -> Unit,
    viewModel: SneakerDetailViewModel = koinViewModel(parameters = { parametersOf(sneakerId) }),
) {
    val detail by viewModel.detail.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.name.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddWearClick(sneakerId) }) {
                Icon(Icons.Default.Add, contentDescription = "Add new wear")
            }
        },
    ) { padding ->
        val current = detail
        if (current == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
            return@Scaffold
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AsyncImage(
                        model = current.imagePath?.let { "file://$it" },
                        contentDescription = current.name,
                        modifier = Modifier.size(200.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Text(
                        text = current.name,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                    Text(
                        text = "Worn ${current.wearHistory.size} time${if (current.wearHistory.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                HorizontalDivider()
                Text(
                    text = "Wear history",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }

            if (current.wearHistory.isEmpty()) {
                item {
                    Text(
                        text = "No wears logged yet.",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                items(current.wearHistory, key = { it.id }) { record ->
                    SwipeToDeleteItem(
                        confirmTitle = "Delete this wear?",
                        confirmMessage = "Remove the wear logged on ${record.date.toDisplayString()}? This action cannot be undone.",
                        onDelete = { viewModel.onDeleteWear(record.id) },
                    ) {
                        Text(
                            text = record.date.toDisplayString(),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
