@file:Suppress("NAME_SHADOWING")

package com.firsatbilisim.specialnote2kmm.android.note_list

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.firsatbilisim.specialnote2kmm.android.admob.AdMobBanner
import com.firsatbilisim.specialnote2kmm.android.admob.InterstitialAdManager
import com.firsatbilisim.specialnote2kmm.design.FabButtonColor
import com.firsatbilisim.specialnote2kmm.domain.time.DateTimeUtil
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun NoteListScreen(
    navController: NavController,
    categoryId: Long,
    viewModel: NoteListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var noteIdToDelete by remember { mutableStateOf<Long?>(null) }
    var noteTitleToDelete by remember { mutableStateOf("") }

    LaunchedEffect(key1 = Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is UiEvent.ShowToast -> {
                    snackbarHostState.showSnackbar(event.message, withDismissAction = true)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadNotesAndCategories()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (state.isLoading) return@FloatingActionButton
                    activity?.let { currentActivity ->
                        InterstitialAdManager.showInterstitialAd(currentActivity) {
                            navController.navigate("note_insert/$categoryId")
                        }
                    } ?: run {
                        navController.navigate("note_insert/$categoryId")
                    }
                },
                shape = RoundedCornerShape(10.dp),
                containerColor = FabButtonColor,
                modifier = Modifier.padding(bottom = 16.dp),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Not Ekle",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = state.isSearchActive,
                    enter = fadeIn(animationSpec = tween(800)),
                    exit = fadeOut(animationSpec = tween(800)),
                    modifier = Modifier.weight(1f)
                ) {
                    TextField(
                        value = state.searchText,
                        onValueChange = { newText ->
                            viewModel.onSearchTextChange(newText)
                        },
                        placeholder = {
                            Text(
                                text = "Not Ara...",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                modifier = Modifier.offset(x = (-13).dp)
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = MaterialTheme.colorScheme.onSurface,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .offset(x = (-15).dp) // sola 8dp kaydır
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                AnimatedVisibility(
                    visible = !state.isSearchActive,
                    enter = fadeIn(animationSpec = tween(800)),
                    exit = fadeOut(animationSpec = tween(800)),
                    modifier = Modifier.weight(1f)
                ) {
                    val titleText = if (state.selectedCategoryId == null) {
                        "Tüm Notlar"
                    } else {
                        state.categories.find { it.id == state.selectedCategoryId }?.title ?: "Notlar"
                    }
                    Text(
                        text = titleText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(x = (-15).dp) // biraz sağa kaydır
                    )
                }
                IconButton(
                    onClick = { viewModel.onSearchActiveChange(!state.isSearchActive) },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    if (!state.isSearchActive) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Not Ara"
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Not arama kapat"
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(top = 10.dp, bottom = 20.dp)
            ) {
                AdMobBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                )
            }
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(50.dp))
                }
            } else if (state.errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
            } else if (state.notes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Henüz not yok!", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.notes, key = { it.id!! }) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 0.dp),
                            onClick = {
                                note.id?.let { noteId ->
                                    val categoryId = note.categoryId
                                    navController.navigate("note_update/$noteId/$categoryId")
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(note.colorHex))
                                    .padding(start = 17.dp, bottom = 10.dp, end = 10.dp, top = 5.dp),
                            ) {
                                Text(
                                    text = "Oluşturulma Tarihi: ${DateTimeUtil.formatNoteDateTimeTurkish(note.createdAt)}",
                                    color = Color.Black,
                                    fontSize = 14.sp
                                )
                                note.updatedAt?.let { updatedTime ->
                                    Text(
                                        text = "Güncelleme Tarihi: ${DateTimeUtil.formatNoteDateTimeTurkish(updatedTime)}",
                                        color = Color.Black,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(
                                    color = Color.Black,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp)
                                        .offset(x = (-8).dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = note.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = Color.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            note.id?.let { id ->
                                                noteIdToDelete = id
                                                noteTitleToDelete = note.title
                                                showDeleteDialog = true
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Notu Sil",
                                            tint = Color.Black
                                        )
                                    }
                                }
                                Text(
                                    text = note.content,
                                    fontWeight = FontWeight.Light,
                                    fontSize = 16.sp,
                                    color = Color.DarkGray,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(
                                    color = Color.Black,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp)
                                        .offset(x = (-8).dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (note.isReminderSet) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Image(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = "Hatırlatıcı Ayarlandı",
                                                modifier = Modifier.size(20.dp),
                                                colorFilter = ColorFilter.tint(Color.Black)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            note.reminderTime?.let { reminderTime ->
                                                Text(
                                                    text = "Hatırlatıcı: ${DateTimeUtil.formatNoteDateTimeTurkish(reminderTime)}",
                                                    color = Color.Black,
                                                    fontSize = 14.sp
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.width(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                    noteIdToDelete = null
                    noteTitleToDelete = ""
                    scope.launch { snackbarHostState.showSnackbar("İşlem iptal edildi.") }
                },
                title = { Text("Notu Sil") },
                text = { Text("`${noteTitleToDelete}` notu silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            noteIdToDelete?.let { id ->
                                viewModel.deleteNoteById(id)
                            }
                            showDeleteDialog = false
                            noteIdToDelete = null
                            noteTitleToDelete = ""
                        }
                    ) {
                        Text("Evet")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            noteIdToDelete = null
                            noteTitleToDelete = ""
                            scope.launch { snackbarHostState.showSnackbar("İşlem iptal edildi.") }
                        }
                    ) {
                        Text("Hayır")
                    }
                }
            )
        }
    }
}