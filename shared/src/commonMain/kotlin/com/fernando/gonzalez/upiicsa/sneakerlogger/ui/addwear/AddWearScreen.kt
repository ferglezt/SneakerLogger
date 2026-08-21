package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.addwear

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toEpochMillisUtc
import com.fernando.gonzalez.upiicsa.sneakerlogger.util.toLocalDateFromEpochMillisUtc
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AddWearScreen(
    sneakerId: Long,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: AddWearViewModel = koinViewModel(parameters = { parametersOf(sneakerId) }),
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate.toEpochMillisUtc())

    LaunchedEffect(viewModel) {
        viewModel.saved.collect { onSaved() }
    }
    LaunchedEffect(datePickerState) {
        snapshotFlow { datePickerState.selectedDateMillis }.collect { millis ->
            millis?.let { viewModel.onDateSelected(it.toLocalDateFromEpochMillisUtc()) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add new wear") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            DatePicker(state = datePickerState, modifier = Modifier.padding(16.dp))
            Button(
                onClick = viewModel::onSaveClick,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                Text("Save wear")
            }
        }
    }
}
