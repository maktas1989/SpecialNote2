package com.firsatbilisim.specialnote2kmm.android.note_update

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.firsatbilisim.specialnote2kmm.design.FabButtonColor
import com.firsatbilisim.specialnote2kmm.domain.time.DateTimeUtil
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime

@Composable
fun NoteUpdateScreen(
    navController: NavController,
    noteId: Long,
    categoryId: Long,
    viewModel: NoteUpdateViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    val exactAlarmPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (alarmManager.canScheduleExactAlarms()) {
                scope.launch {
                    snackbarHostState.showSnackbar("Tam zamanlı alarm izni verildi. Notu tekrar kaydetmeyi deneyin.")
                }
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar("Tam zamanlı alarm izni reddedildi. Hatırlatıcı çalışmayabilir.", withDismissAction = true)
                }
            }
        }
    }

    LaunchedEffect(key1 = Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is UiEvent.ShowToast -> {
                    snackbarHostState.showSnackbar(event.message, withDismissAction = true)
                }
                is UiEvent.NoteUpdated -> {
                    navController.popBackStack()
                }
                is UiEvent.NoteDeleted -> {
                    navController.popBackStack()
                }
            }
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (state.isLoading) return@FloatingActionButton

                    if (state.isReminderActive) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                            if (!alarmManager.canScheduleExactAlarms()) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                exactAlarmPermissionLauncher.launch(intent)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Tam zamanlı alarm izni gerekiyor. Lütfen ayarlar'dan izin verin.", withDismissAction = true)
                                }
                                return@FloatingActionButton
                            }
                        }
                    }
                    viewModel.updateNote()
                },
                shape = RoundedCornerShape(10.dp),
                containerColor = FabButtonColor,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    //.imePadding()
                //enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Notu Güncelle",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                //.imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notu Güncelle",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(state.noteColor))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = viewModel::onTitleChanged,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Lütfen bu alana not adını yazınız",
                                color = Color.Black,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    HorizontalDivider(
                        color = Color.Black,
                        thickness = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 11.dp, end = 11.dp)
                    )

                    OutlinedTextField(
                        value = state.content,
                        onValueChange = viewModel::onContentChanged,
                        singleLine = false,
                        placeholder = {
                            Text(
                                text = "Lütfen bu alana not açıklamasını yazınız",
                                color = Color.Black,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .heightIn(min = 150.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        androidx.compose.material3.Button(
                            onClick = viewModel::assignRandomNoteColor,
                            shape = RoundedCornerShape(8.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Color.Black.copy(alpha = 0.6f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = "Rastgele Renk Ata",
                                fontSize = 14.sp
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Hatırlatıcı Ayarla",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Black
                            )
                            Switch(
                                checked = state.isReminderActive,
                                onCheckedChange = viewModel::onReminderActiveChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }

                        if (state.isReminderActive) {
                            Spacer(modifier = Modifier.height(12.dp))
                            // Tarih Seçici Metin Alanı
                            Text(
                                text = state.selectedReminderDateMillis?.let {
                                    DateTimeUtil.formatNoteDate(DateTimeUtil.toLocalDateTime(it, DateTimeUtil.currentSystemTimeZone()))
                                } ?: "Tarih Seç",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .clickable { viewModel.onDatePickerVisibilityChange(true) }
                                    .padding(12.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Saat Seçici Metin Alanı
                            Text(
                                text = state.selectedReminderDateMillis?.let {
                                    DateTimeUtil.formatNoteTime(DateTimeUtil.toLocalDateTime(it, DateTimeUtil.currentSystemTimeZone()))
                                } ?: "Saat Seç",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .clickable { viewModel.onTimePickerVisibilityChange(true) }
                                    .padding(12.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Black
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(25.dp))
                }
            }
        }
    }

    // Tarih Seçici Dialog
    if (state.showDatePicker) {
        val currentDateTime = remember { DateTimeUtil.toLocalDateTime(DateTimeUtil.nowEpochMillis(), DateTimeUtil.currentSystemTimeZone()) }
        val initialDate = remember(state.selectedReminderDateMillis) {
            state.selectedReminderDateMillis?.let {
                DateTimeUtil.toLocalDateTime(it, DateTimeUtil.currentSystemTimeZone()).date
            } ?: currentDateTime.date
        }
        val initialYear = initialDate.year
        val initialMonth = initialDate.monthNumber - 1
        val initialDay = initialDate.dayOfMonth

        val onDateSetListener = rememberUpdatedState { year: Int, monthOfYear: Int, dayOfMonth: Int ->
            val selectedDate = kotlinx.datetime.LocalDate(year, monthOfYear + 1, dayOfMonth)
            val selectedDateTimeMillis = DateTimeUtil.toEpochMilliseconds(
                dateTime = LocalDateTime(
                    year = selectedDate.year,
                    monthNumber = selectedDate.monthNumber,
                    dayOfMonth = selectedDate.dayOfMonth,
                    hour = 0,
                    minute = 0,
                    second = 0,
                    nanosecond = 0
                ),
                timeZone = DateTimeUtil.currentSystemTimeZone()
            )
            viewModel.onSelectedReminderDate(selectedDateTimeMillis)
        }

        val onDismissListener = rememberUpdatedState {
            viewModel.onDatePickerVisibilityChange(false)
        }

        DisposableEffect(Unit) {
            val dialog = DatePickerDialog(
                context,
                { _, year, monthOfYear, dayOfMonth -> onDateSetListener.value(year, monthOfYear, dayOfMonth) },
                initialYear,
                initialMonth,
                initialDay
            ).apply {
                setOnDismissListener { onDismissListener.value() }
                show()
            }
            onDispose {
                dialog.dismiss()
            }
        }
    }

    // Saat Seçici Dialog
    if (state.showTimePicker) {
        val currentDateTime = remember { DateTimeUtil.toLocalDateTime(DateTimeUtil.nowEpochMillis(), DateTimeUtil.currentSystemTimeZone()) }
        val initialHour = remember(state.selectedReminderDateMillis) {
            state.selectedReminderDateMillis?.let {
                DateTimeUtil.toLocalDateTime(it, DateTimeUtil.currentSystemTimeZone()).hour
            } ?: currentDateTime.hour
        }
        val initialMinute = remember(state.selectedReminderDateMillis) {
            state.selectedReminderDateMillis?.let {
                DateTimeUtil.toLocalDateTime(it, DateTimeUtil.currentSystemTimeZone()).minute
            } ?: currentDateTime.minute
        }

        val onTimeSetListener = rememberUpdatedState { hourOfDay: Int, minute: Int ->
            viewModel.onSelectedReminderTime(hourOfDay, minute)
        }

        val onDismissListener = rememberUpdatedState {
            viewModel.onTimePickerVisibilityChange(false)
        }

        DisposableEffect(Unit) {
            val dialog = TimePickerDialog(
                context,
                { _, hourOfDay, minute -> onTimeSetListener.value(hourOfDay, minute) },
                initialHour,
                initialMinute,
                true // 24 saat formatı
            ).apply {
                setOnDismissListener { onDismissListener.value() }
                show()
            }
            onDispose {
                dialog.dismiss()
            }
        }
    }

    if (showDeleteConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmationDialog = false },
            title = { Text("Notu Sil") },
            text = { Text("Bu notu silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteNote()
                        showDeleteConfirmationDialog = false
                    }
                ) {
                    Text("Evet")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmationDialog = false }
                ) {
                    Text("Hayır")
                }
            }
        )
    }
}
