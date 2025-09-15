package com.firsatbilisim.specialnote2kmm.other_files

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.firsatbilisim.specialnote2kmm.android.category_insert.CategoryInsertScreen
import com.firsatbilisim.specialnote2kmm.android.category_list.CategoryListScreen
import com.firsatbilisim.specialnote2kmm.android.category_update.CategoryUpdateScreen
import com.firsatbilisim.specialnote2kmm.android.di.AppModule.provideMessageDisplay
import com.firsatbilisim.specialnote2kmm.android.note_insert.NoteInsertScreen
import com.firsatbilisim.specialnote2kmm.android.note_list.NoteListScreen
import com.firsatbilisim.specialnote2kmm.android.note_update.NoteUpdateScreen

@Composable
fun TranslationPage() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val messageDisplay = remember { provideMessageDisplay(context) }

    // 🔥 Yeni state değişkeni: Bildirim izni verildi mi? 🔥
    var hasNotificationPermission by remember { mutableStateOf(false) }

    // 🔥 Yeni state değişkeni: İzin diyaloğunu göstermeli miyiz? (Manuel olarak başlatacağız) 🔥
    var shouldShowPermissionRationale by remember { mutableStateOf(false) }

    val requestNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "Bildirim izni verildi!", Toast.LENGTH_SHORT).show()
            // İzin verilince navigasyon başlatılacak, LaunchedEffect'i tetikleyebilir
        } else {
            Toast.makeText(context, "Bildirim izni reddedildi. Hatırlatıcılar çalışmayabilir.", Toast.LENGTH_LONG).show()
            // Kullanıcı izni reddetti, bir sonraki adımda ne yapacağımıza karar ver
            // shouldShowPermissionRationale = true // İzin diyalogu tekrar gösterilebilir mi kontrolü
        }
    }

    // İlk kontrol ve izin durumu yönetimi
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            )
            hasNotificationPermission = (permissionCheck == PackageManager.PERMISSION_GRANTED)

            if (!hasNotificationPermission) {
                // Eğer izin yoksa, izin diyalogunu hemen gösterme,
                // önce kullanıcıya durumu açıklayan bir UI göster.
                shouldShowPermissionRationale = true
            }
        } else {
            // Android 13'ten düşükse izin otomatik verili kabul edilir.
            hasNotificationPermission = true
        }
    }

    // 🔥 Deep Link İşleme Logic'i Buraya Taşınıyor 🔥
    // Bu kısım sadece hasNotificationPermission TRUE olduğunda çalışmalı
    LaunchedEffect(hasNotificationPermission) {
        if (hasNotificationPermission) {
            val activity = context as? ComponentActivity
            val intent = activity?.intent

            if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
                val uri = intent.data

                val noteIdString = uri?.pathSegments?.getOrNull(1)
                val categoryIdString = uri?.pathSegments?.getOrNull(2)

                val noteId = noteIdString?.toLongOrNull() ?: -1L
                val categoryId = categoryIdString?.toLongOrNull() ?: -1L

                if (noteId != -1L && categoryId != -1L) {
                    kotlinx.coroutines.delay(100)

                    navController.navigate("category_list") {
                        popUpTo("category_list") { inclusive = true }
                        launchSingleTop = true
                    }
                    navController.navigate("note_list/$categoryId")
                    navController.navigate("note_update/$noteId/$categoryId")

                    activity?.intent = null
                }
            }
        }
    }

    // 🔥 İzin Yönetimi için Yeni Composable Yapısı 🔥
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
        // Android 13 ve üzeri ve izin verilmemişse
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Hatırlatıcılarınızın düzgün çalışması için bildirim iznine ihtiyacımız var.")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                // Kullanıcıya izin diyalogunu göster
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }) {
                Text("İzin Ver")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                // Kullanıcı ayarlar sayfasından manuel olarak izin verebilir.
                // Bu genellikle kullanıcı ikinci kez reddettiğinde veya "bir daha sorma" dediğinde kullanılır.
                val packageName = context.packageName
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                context.startActivity(intent)
            }) {
                Text("Ayarlara Git")
            }
        }
    } else {
        // İzin verilmişse veya Android 13'ten düşükse ana navigasyonu göster
        NavHost(navController = navController, startDestination = "category_list") {
            composable(route = "category_list") {
                CategoryListScreen(navController = navController)
            }
            composable(route = "category_insert") {
                CategoryInsertScreen(navController = navController)
            }
            composable(route = "category_update/{categoryId}",
                arguments = listOf(
                    navArgument(name = "categoryId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: -1L
                CategoryUpdateScreen(navController = navController, categoryId = categoryId)
            }
            composable(route = "note_list/{categoryId}",
                arguments = listOf(
                    navArgument(name = "categoryId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: -1L
                NoteListScreen(navController = navController, categoryId = categoryId)
            }
            composable(route = "note_insert/{categoryId}",
                arguments = listOf(
                    navArgument(name = "categoryId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: -1L
                NoteInsertScreen(navController = navController, categoryId = categoryId)
            }

            composable(
                route = "note_update/{noteId}/{categoryId}",
                arguments = listOf(
                    navArgument("noteId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("categoryId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getLong("noteId") ?: -1L
                val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: -1L

                NoteUpdateScreen(navController = navController, noteId = noteId, categoryId = categoryId)
            }
        }
    }
}