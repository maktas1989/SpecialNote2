import Foundation
import shared
import SwiftUI // SwiftUI import'ı ObservableObject için gerekli

@MainActor class CategoryListViewModel: ObservableObject {
    // categoryDataSource'u artık init'ten alacağımız için burada private let olarak tanımlıyoruz,
    // ancak init içinde değerini atayacağız.
    private let categoryDataSource: CategoryDataSource
    private let searchCategory = SearchCategories()

    // Kategorilerin orijinal listesi
    private var categories: [shared.Category] = [] {
        didSet {
            // categories değiştiğinde filteredCategories'i güncelle
            self.filteredCategories = searchCategory.execute(categories: self.categories, query: searchText)
        }
    }

    // Filtrelenmiş kategoriler, UI'da gösterilecek olanlar
    @Published private(set) var filteredCategories: [shared.Category] = []
    
    // Arama metni, değiştikçe filtrelemeyi tetikler
    @Published var searchText: String = "" {
        didSet {
            self.filteredCategories = searchCategory.execute(categories: self.categories, query: searchText)
        }
    }
    
    // Arama çubuğunun aktif olup olmadığını gösterir
    @Published var isSearchActive: Bool = false
    
    // Hata mesajlarını göstermek için
    @Published var errorMessage: String? = nil
    
    // MARK: - Yeni Eklendi: Seçili Kategori ID'si
    // Bu değişken, CategoryListScreen'de bir kategori seçildiğinde güncellenecek
    // ve ContentView veya diğer ekranlar tarafından kullanılabilir.
    @Published var selectedCategoryId: Int64? = nil

    // MARK: - Init Metodu
    // categoryDataSource'u parametre olarak alacak şekilde güncelliyoruz.
    // Bu, bağımlılık enjeksiyonu için daha temiz bir yaklaşımdır.
    init(categoryDataSource: CategoryDataSource) { // <-- BURASI DEĞİŞTİRİLDİ!
        self.categoryDataSource = categoryDataSource
        // ViewModel başlatıldığında kategorileri yükle
        loadCategories()
    }

    // MARK: - Kategori Yükleme
    func loadCategories() {
        errorMessage = nil // Önceki hataları temizle
        // KMM'den kategori verilerini asenkron olarak al
        categoryDataSource.getAllCategories { categories, error in
            // UI güncellemelerini ana thread'de yap
            DispatchQueue.main.async {
                if let error = error {
                    print("loadCategories hata: \(error)")
                    // Hata mesajını kullanıcıya göster
                    self.errorMessage = error.localizedDescription.isEmpty ? "Kategoriler yüklenemedi: \(error.localizedDescription)" : error.localizedDescription
                } else if let categories = categories {
                    print("Kategoriler başarıyla yüklendi: \(categories.count)")
                    self.categories = categories // Orijinal listeyi güncelle
                } else {
                    print("loadCategories: Hiçbir veri dönmedi")
                    self.errorMessage = "Hiçbir kategori bulunamadı."
                }
            }
        }
    }

    // MARK: - Kategori Silme
    func deleteCategoryById(id: Int64) {
        errorMessage = nil // Önceki hataları temizle
        // KMM'den kategori silme işlemini asenkron olarak yap
        categoryDataSource.deleteCategoryById(id: id) { error in
            // UI güncellemelerini ana thread'de yap
            DispatchQueue.main.async {
                if let error = error {
                    print("deleteCategoryById hata: \(error)")
                    // Hata mesajını kullanıcıya göster
                    self.errorMessage = error.localizedDescription.isEmpty ? "Kategori silinemedi: \(error.localizedDescription)" : error.localizedDescription
                } else {
                    print("Kategori başarıyla silindi: ID \(id)")
                    self.loadCategories() // Kategorileri yeniden yükle
                }
            }
        }
    }

    // MARK: - Arama Çubuğu Yönetimi
    func toggleIsSearchActive() {
        isSearchActive.toggle()
        if !isSearchActive {
            searchText = "" // Arama kapatıldığında arama metnini temizle
        }
    }
    
    // MARK: - Hata Mesajını Temizleme
    func clearErrorMessage() {
        errorMessage = nil
    }
    
    // MARK: - Yeni Eklendi: Kategori Seçme Fonksiyonu
    // CategoryListScreen'de bir kategoriye tıklandığında çağrılacak.
    func selectCategory(id: Int64) {
        self.selectedCategoryId = id
        print("CategoryListViewModel: Kategori seçildi: \(id)")
    }
}
