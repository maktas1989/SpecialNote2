package com.firsatbilisim.specialnote2kmm.android.category_list

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.firsatbilisim.specialnote2kmm.android.admob.AdMobBanner
import com.firsatbilisim.specialnote2kmm.design.FabButtonColor
import com.firsatbilisim.specialnote2kmm.domain.time.DateTimeUtil
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun CategoryListScreen(
    navController: NavController,
    viewModel: CategoryListViewModel = hiltViewModel(),
    // KRİTİK DÜZELTME: MessageDisplay parametresi kaldırıldı, çünkü ViewModel içinde UiEvent ile yönetiliyor.
    // messageDisplay: MessageDisplay
) {
    val state by viewModel.state.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope() // CoroutineScope tanımlandı

    var showDeleteDialog by remember { mutableStateOf(false) }
    var categoryIdToDelete by remember { mutableStateOf<Long?>(null) }
    var categoryTitleToDelete by remember { mutableStateOf("") }

    // ViewModel'den gelen tek seferlik olayları dinle (Toast mesajları için)
    LaunchedEffect(key1 = Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is UiEvent.ShowToast -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(event.message, withDismissAction = true)
                    }
                }
            }
        }
    }

    LaunchedEffect(key1 = true) {
        viewModel.loadCategories()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }, // SnackbarHost eklendi
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Yükleme durumundaysa tıklamayı engelle
                    if (state.isLoading) return@FloatingActionButton
                    navController.navigate(route = "category_insert")
                },
                shape = RoundedCornerShape(10.dp),
                containerColor = FabButtonColor,
                modifier = Modifier.padding(bottom = 16.dp), // NotListScreen ile tutarlı padding
                //enabled = !state.isLoading // Yükleme durumunda butonu devre dışı bırak
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Kategori Ekle",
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
        ) {
            // Başlık ve Arama Çubuğu Bölümü
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 10.dp), // NotListScreen ile tutarlı padding
                horizontalArrangement = Arrangement.SpaceBetween, // Elemanları iki yana yasla
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Arama çubuğu veya başlık metni
                AnimatedVisibility(
                    visible = state.isSearchActive,
                    enter = fadeIn(animationSpec = tween(800)), // Animasyon süresi eklendi
                    exit = fadeOut(animationSpec = tween(800)),  // Animasyon süresi eklendi
                    modifier = Modifier.weight(1f) // Arama çubuğunun genişlemesini sağlar
                ) {
                    TextField(
                        value = state.searchText,
                        onValueChange = { newText ->
                            viewModel.onSearchTextChange(newText)
                        },
                        placeholder = {
                            Text(
                                text = "Kategori Ara...",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), // Opaklık ayarı
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                modifier = Modifier.offset(x = (-13).dp) // Negatif offset ile sola kaydırma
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
                        modifier = Modifier.fillMaxWidth() // TextField'ın tüm genişliği kaplamasını sağla
                    )
                }

                AnimatedVisibility(
                    visible = !state.isSearchActive,
                    enter = fadeIn(animationSpec = tween(800)), // Animasyon süresi eklendi
                    exit = fadeOut(animationSpec = tween(800)),  // Animasyon süresi eklendi
                    modifier = Modifier.weight(1f) // Başlığın genişlemesini sağlar
                ) {
                    Text(
                        text = "Tüm Kategoriler", // Kategori başlığı
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Arama/Kapatma Butonu
                IconButton(
                    onClick = { viewModel.onToggleSearch() }, // onToggleSearch kullanılıyor
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    if (!state.isSearchActive) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Kategori Ara"
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kategori Arama kapat"
                        )
                    }
                }
            }

            // AdMobBanner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(top = 10.dp, bottom = 20.dp) // NotListScreen ile tutarlı padding
            ) {
                AdMobBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                )
            }

            // Kategori Listesi veya Durum Mesajları
            if (state.isLoading) { // isLoading StateFlow'dan gözlemleniyor
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(50.dp))
                }
            } else if (state.errorMessage != null) { // errorMessage StateFlow'dan gözlemleniyor
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
            } else if (state.categories.isEmpty()) { // Kategori listesi boşsa
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Henüz kategori yok!", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp), // Yatay padding eklendi
                    verticalArrangement = Arrangement.spacedBy(8.dp) // NotListScreen ile tutarlı aralık
                ) {
                    items(state.categories, key = { it.id!! }) { category -> // Key eklendi
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 0.dp), // Card'ın kendi padding'i kaldırıldı
                            onClick = {
                                navController.navigate("category_update/${category.id}")
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(category.colorHex))
                                    .padding(start = 17.dp, bottom = 10.dp, end = 10.dp, top = 5.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = category.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = Color.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            categoryIdToDelete = category.id
                                            categoryTitleToDelete = category.title
                                            showDeleteDialog = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Kategori Sil",
                                            tint = Color.Black
                                        )
                                    }
                                }
                                Text(
                                    text = "Oluşturma Tarihi: ${DateTimeUtil.formatNoteDateTimeTurkish(category.createdAt)}",
                                    color = Color.DarkGray,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 5.dp, bottom = 5.dp, end = 15.dp)
                                )
                            }
                        }
                    }
                } // LazyColumn the end
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                    categoryIdToDelete = null
                    categoryTitleToDelete = ""
                    scope.launch { snackbarHostState.showSnackbar("İşlem iptal edildi.") } // Snackbar kullanıldı
                },
                title = { Text("Kategoriyi Sil") },
                text = { Text("`${categoryTitleToDelete}` kategorisini silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            categoryIdToDelete?.let { id ->
                                viewModel.deleteCategoryById(id)
                            }
                            showDeleteDialog = false
                            categoryIdToDelete = null
                            categoryTitleToDelete = ""
                        }
                    ) {
                        Text("Evet")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            categoryIdToDelete = null
                            categoryTitleToDelete = ""
                            scope.launch { snackbarHostState.showSnackbar("İşlem iptal edildi.") } // Snackbar kullanıldı
                        }
                    ) {
                        Text("Hayır")
                    }
                }
            )
        }
    }
}
