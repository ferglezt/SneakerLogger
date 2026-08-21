package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.detail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common.SwipeToDeleteItem
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common.rememberImagePicker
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
    var showImageSourceDialog by remember { mutableStateOf(false) }
    val imagePicker = rememberImagePicker(onImagePicked = viewModel::onImagePicked)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.errorMessage.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Update photo") },
            text = {
                Column {
                    ListItem(
                        headlineContent = { Text("Take photo") },
                        modifier = Modifier.clickable {
                            showImageSourceDialog = false
                            imagePicker.launchCamera()
                        },
                    )
                    ListItem(
                        headlineContent = { Text("Choose from gallery") },
                        modifier = Modifier.clickable {
                            showImageSourceDialog = false
                            imagePicker.launchGallery()
                        },
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showImageSourceDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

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
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    Box(modifier = Modifier.size(200.dp)) {
                        AsyncImage(
                            model = current.imagePath?.let { "file://$it" },
                            contentDescription = current.name,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        IconButton(
                            onClick = { showImageSourceDialog = true },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Update photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                    EditableSneakerName(
                        name = current.name,
                        onNameEdited = viewModel::onNameEdited,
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EditableSneakerName(
    name: String,
    onNameEdited: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isEditing by remember { mutableStateOf(false) }
    var editedName by remember(name) { mutableStateOf(name) }

    fun commit() {
        onNameEdited(editedName)
        isEditing = false
    }

    if (isEditing) {
        val focusRequester = remember { FocusRequester() }
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = editedName,
                onValueChange = { editedName = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.width(200.dp).focusRequester(focusRequester),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { commit() }),
            )
            IconButton(onClick = { commit() }) {
                Icon(Icons.Default.Check, contentDescription = "Save name")
            }
            IconButton(onClick = {
                editedName = name
                isEditing = false
            }) {
                Icon(Icons.Default.Close, contentDescription = "Cancel")
            }
        }
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
    } else {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            modifier = modifier.combinedClickable(
                onClick = {},
                onLongClick = { isEditing = true },
            ),
        )
    }
}
