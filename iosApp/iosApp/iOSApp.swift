import SwiftUI
import shared // KMM shared modülünü import etmeyi unutma
import GoogleMobileAds // AdMob için gerekli
import UserNotifications // Bildirimler için gerekli

// MARK: - Uygulama Navigasyon Durumu (AppNavigationState)
// Bu sınıf, bildirime tıklama gibi dış olaylardan tetiklenen navigasyon durumunu yönetir.
// @Published özellikleri sayesinde SwiftUI View'leri bu durumu dinleyebilir.
class AppNavigationState: ObservableObject {
    // Bildirimden gelen not ID'si
    @Published var selectedNoteId: Int64? = nil
    // Bildirimden gelen kategori ID'si (NoteUpdateScreen için)
    @Published var selectedCategoryIdForNoteUpdate: Int64? = nil
    // Not detay ekranına gitme isteğini tetikleyen bayrak
    @Published var shouldNavigateToNoteUpdate: Bool = false
    
    // Not detay ekranına navigasyonu tetiklemek için kullanılan fonksiyon
    func navigateToNoteUpdate(noteId: Int64, categoryId: Int64) {
        self.selectedNoteId = noteId
        self.selectedCategoryIdForNoteUpdate = categoryId
        self.shouldNavigateToNoteUpdate = true
        print("AppNavigationState: Not detayına navigasyon isteği alındı. Not ID: \(noteId), Kategori ID: \(categoryId)")
    }
    
    // Navigasyon tamamlandıktan sonra durumu sıfırlamak için
    func resetNavigation() {
        self.selectedNoteId = nil
        self.selectedCategoryIdForNoteUpdate = nil
        self.shouldNavigateToNoteUpdate = false
        print("AppNavigationState: Navigasyon durumu sıfırlandı.")
    }
}

// MARK: - Bildirim Delege (NotificationDelegate)
// UNUserNotificationCenterDelegate protokolünü uygulayarak bildirim etkileşimlerini yakalar.
// NSObject'den türemesi gereklidir.
class NotificationDelegate: NSObject, UNUserNotificationCenterDelegate {
    // Navigasyon durumunu güncellemek için AppNavigationState referansı
    // Bu referans, init'te değil, uygulama başlatıldıktan sonra atanacak.
    var navigationState: AppNavigationState? // Optional yapıldı ve weak referans kaldırıldı (döngüsel referans riski yok)

    override init() {
        super.init()
        print("NotificationDelegate başlatıldı.")
    }

    // Uygulama ön plandayken (açıkken) bir bildirim geldiğinde çalışır.
    func userNotificationCenter(_ center: UNUserNotificationCenter,
                                willPresent notification: UNNotification,
                                withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        print("NotificationDelegate: Uygulama ön plandayken bildirim geldi: \(notification.request.content.userInfo)")
        completionHandler([.banner, .sound, .badge])
    }

    // Kullanıcı bir bildirime tıkladığında veya bir bildirim aksiyonu seçtiğinde tetiklenir.
    // Bu metod @MainActor üzerinde çalışmalı çünkü UI güncellemeleri tetikleyebilir.
    @MainActor
    func userNotificationCenter(_ center: UNUserNotificationCenter,
                                didReceive response: UNNotificationResponse,
                                withCompletionHandler completionHandler: @escaping () -> Void) {
        
        let userInfo = response.notification.request.content.userInfo
        print("NotificationDelegate: Bildirime tıklandı. UserInfo: \(userInfo)")
        
        if let noteId = userInfo["noteId"] as? Int64,
           let categoryId = userInfo["categoryId"] as? Int64 {
            
            print("NotificationDelegate: Bildirimden alınan Not ID: \(noteId), Kategori ID: \(categoryId)")
            
            // navigationState'in nil olmadığını kontrol et ve navigasyonu tetikle
            // Bu çağrı, ContentView'deki .onChange gözlemcisini tetikleyecek.
            self.navigationState?.navigateToNoteUpdate(noteId: noteId, categoryId: categoryId)
            
        } else {
            print("NotificationDelegate: HATA - Bildirim userInfo'sunda 'noteId' veya 'categoryId' bulunamadı veya Int64 değil.")
            if let rawNoteId = userInfo["noteId"] {
                print("Raw noteId type: \(type(of: rawNoteId)), value: \(rawNoteId)")
            }
            if let rawCategoryId = userInfo["categoryId"] {
                print("Raw categoryId type: \(type(of: rawCategoryId)), value: \(rawCategoryId)")
            }
        }
        
        completionHandler()
    }
}

// MARK: - Uygulama Giriş Noktası (iosAppApp)
@main
struct iosApp: App {
    // Uygulamanın navigasyon durumunu tutan ve EnvironmentObject olarak paylaşılacak obje
    @StateObject private var appNavigationState = AppNavigationState()
    
    // CategoryListViewModel'i de burada oluşturup enjekte ediyoruz.
    @StateObject private var categoryListViewModel = CategoryListViewModel(
        categoryDataSource: DatabaseModule().categoryDataSource
    )
    
    // NotificationDelegate'i uygulamanın ömrü boyunca tutmak için bir State değişkeni
    // Bu, delegate'in hafızadan silinmemesini sağlar.
    // Init içinde değil, burada direkt başlatıyoruz.
    @State private var notificationDelegate = NotificationDelegate() // Init'te parametre almıyor artık

    init() {
        // AdMob SDK'yı başlat
        MobileAds.shared.start(completionHandler: { status in
            print("AdMob SDK Başlatıldı.")
        })
        
        // UNUserNotificationCenter'a delegate'i atıyoruz.
        // notificationDelegate objesi @State olduğu için init içinde erişilebilir.
        UNUserNotificationCenter.current().delegate = notificationDelegate
        
        print("iosApp: Uygulama başlatma işlemleri tamamlandı.")
    }

    var body: some Scene {
        WindowGroup {
            // ContentView'i WindowGroup'un kökü yapıyoruz.
            ContentView()
                // appNavigationState'i ve categoryListViewModel'i ContentView'e ve tüm alt view'lerine aktarıyoruz.
                .environmentObject(appNavigationState)
                .environmentObject(categoryListViewModel)
                // KRİTİK: ContentView göründüğünde delegate'e doğru appNavigationState örneğini atıyoruz.
                // Bu, "Accessing StateObject<AppNavigationState>'s object without being installed on a View" hatasını çözer.
                .onAppear {
                    // Bu kod, appNavigationState tamamen kurulduktan sonra çalışır.
                    notificationDelegate.navigationState = appNavigationState
                    print("iosApp: ContentView onAppear'da NotificationDelegate'e appNavigationState referansı verildi.")
                }
        }
    }
}

