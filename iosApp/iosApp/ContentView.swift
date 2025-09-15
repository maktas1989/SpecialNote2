import SwiftUI
import shared // KMM shared modülünü import etmeyi unutma

// MARK: - Not Güncelleme Hedefi (NoteUpdateDestination)
// NavigationStack içinde belirli bir View'e programatik olarak gitmek için kullanılan Hashable bir struct.
// Bu, NoteUpdateScreen'e gitmek için gerekli olan not ve kategori ID'lerini taşır.
struct NoteUpdateDestination: Hashable {
    let noteId: Int64
    let categoryId: Int64
}

// MARK: - Ana İçerik View'i (ContentView)
struct ContentView: View {
    // AppNavigationState'i EnvironmentObject olarak alıyoruz.
    // Bu, iosApp.swift'te tanımlanan ve tüm uygulama genelinde paylaşılan navigasyon durumudur.
    @EnvironmentObject var appNavigationState: AppNavigationState
    
    // CategoryListViewModel'i de EnvironmentObject olarak alıyoruz.
    // Bu ViewModel, kategori listesini yönetir ve seçilen kategori ID'sini tutar.
    // categoryViewModel'in doğrudan 'selectedCategoryId' adında @Published bir property'si olduğunu varsayıyoruz.
    @EnvironmentObject var categoryViewModel: CategoryListViewModel
    
    // NavigationPath, NavigationStack içinde programatik navigasyonu yönetmek için kullanılır.
    // @State ile bu path'in View'in yaşam döngüsü boyunca persist kalmasını sağlarız.
    @State private var path = NavigationPath()

    var body: some View {
        // Uygulamanın ana navigasyon yığını.
        // Tüm ana akış bu NavigationStack içinde olmalıdır.
        // path'i CategoryListScreen ve altındaki tüm navigasyonlar için kullanacağız.
        NavigationStack(path: $path) {
            // Uygulamanın başlangıç ekranı CategoryListScreen olacak.
            // Bu ekranın içinde kendi NavigationStack'i OLMAMALIDIR.
            CategoryListScreen() // CategoryListScreen, uygulamanın ana içeriğini gösterecek
                // MARK: - Navigasyon Hedefleri
                // path.append() ile eklenen farklı tiplerdeki veriler için hangi View'e gidileceğini tanımlarız.
                
                // String tipindeki hedefler için (örneğin "addNote" veya "updateCategory")
                .navigationDestination(for: String.self) { destination in
                    if destination == "addNote" {
                        // Yeni not ekleme ekranına git
                        // categoryViewModel'in doğrudan selectedCategoryId property'sine erişiyoruz.
                        // NoteInsertScreen'in categoryId parametresini Int64? beklediğini varsayıyoruz.
                        NoteInsertScreen(categoryId: categoryViewModel.selectedCategoryId ?? -1)
                    } else if destination == "updateCategory" {
                        // Kategori güncelleme ekranına git (CategoryDetailScreen yerine CategoryUpdateScreen)
                        // CategoryListViewModel'den seçili kategori ID'sini alıyoruz.
                        if let selectedCategoryId = categoryViewModel.selectedCategoryId {
                            CategoryUpdateScreen(categoryId: selectedCategoryId)
                        } else {
                            // HATA DÜZELTME: Text'i Group içine sararak View uyumluluğunu sağla
                            Group {
                                Text("Kategori seçilmediği için güncelleme yapılamıyor.")
                            }
                            .navigationTitle("Hata")
                        }
                    } else {
                        // HATA DÜZELTME: Text'i Group içine sararak View uyumluluğunu sağla
                        Group {
                            Text("Bilinmeyen navigasyon hedefi: \(destination)")
                        }
                        .navigationTitle("Hata")
                    }
                }
                // NoteUpdateDestination tipindeki hedefler için (bildirimden gelen not detayına gitmek için)
                .navigationDestination(for: NoteUpdateDestination.self) { destination in
                    // HATA DÜZELTME: print ifadeleri onAppear içine taşındı
                    NoteUpdateScreen(noteId: destination.noteId, categoryId: destination.categoryId)
                        .onAppear {
                            print("ContentView: navigationDestination for NoteUpdateDestination tetiklendi.")
                            print("ContentView: Not Detay Ekranına gidiliyor: Not ID: \(destination.noteId), Kategori ID: \(destination.categoryId)")
                        }
                }
        }
        // MARK: - Uygulama Başlangıcında Yapılacaklar
        .onAppear {
            // Uygulama ilk açıldığında bildirim izinlerini iste.
            // Bu, kullanıcının bildirimleri alabilmesi için gereklidir.
            NotificationManager.shared.requestNotificationPermissions()
            print("ContentView: onAppear tetiklendi. Bildirim izinleri istendi.")
        }
        // MARK: - Navigasyon Durumu Değişikliklerini Dinleme
        // HATA DÜZELTME: iOS 17 öncesi uyumluluk için onChange syntax'ı değiştirildi.
        .onChange(of: appNavigationState.shouldNavigateToNoteUpdate) { newValue in // oldValue kaldırıldı
            print("ContentView: onChange - appNavigationState.shouldNavigateToNoteUpdate değişti: \(newValue)")
            if newValue { // Eğer navigasyon tetikleme bayrağı true ise
                // Gerekli not ve kategori ID'lerini appNavigationState'ten al.
                if let noteId = appNavigationState.selectedNoteId,
                   let categoryId = appNavigationState.selectedCategoryIdForNoteUpdate {
                    
                    // NoteUpdateDestination objesi oluştur.
                    let destination = NoteUpdateDestination(noteId: noteId, categoryId: categoryId)
                    print("ContentView: NavigationPath'e ekleniyor: \(destination)")
                    
                    // Bu objeyi NavigationPath'e ekleyerek NoteUpdateScreen'e navigasyonu tetikle.
                    path.append(destination)
                    
                    print("ContentView: Mevcut NavigationPath eleman sayısı: \(path.count)")
                    
                    // Navigasyonun tamamlandığından emin olmak için kısa bir gecikme ekleyerek
                    // navigasyon durumunu sıfırla. Bu, olası yarış koşullarını önler.
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) { // 0.1 saniye gecikme
                        self.appNavigationState.resetNavigation()
                        print("ContentView: AppNavigationState sıfırlandı.")
                    }
                } else {
                    print("ContentView: HATA - appNavigationState'te eksik not ID'si veya kategori ID'si var.")
                }
            }
        }
    }
}
