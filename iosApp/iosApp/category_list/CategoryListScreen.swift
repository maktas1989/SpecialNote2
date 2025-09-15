import SwiftUI
import shared
// Reklam View'ini kullanabilmek için Banner.swift dosyasını import etmemize gerek yok
// Çünkü aynı module (iosApp) içindeler, direkt erişebiliriz.

struct CategoryListScreen: View {
    @StateObject private var viewModel = CategoryListViewModel(
        categoryDataSource: DatabaseModule().categoryDataSource // Hata düzeltildi: categoryDataSource parametresi eklendi
    )
    
    @State private var alertItem: AlertItem?

    // Kendi AdMob banner reklam birimi kimliğini buraya ekle
    // Test için: "ca-app-pub-3940256099942544/2934735716"
    // Senin gerçek kimliğin: "ca-app-pub-3952893430741480/8240264665"
    private let bannerAdUnitID = "ca-app-pub-3952893430741480/8240264665" // BURAYI KENDİ KİMLİĞİNLE DEĞİŞTİR


    var body: some View {
        NavigationView {
            VStack {
                HStack {
                    if viewModel.isSearchActive {
                        TextField("Kategorilerde Ara...", text: $viewModel.searchText)
                            .textFieldStyle(.roundedBorder)
                            .frame(maxWidth: .infinity)
                            .transition(.move(edge: .leading))
                    } else {
                        Text("Tüm Kategoriler")
                            .font(.title2)
                            .fontWeight(.bold)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    Button(action: {
                        withAnimation {
                            viewModel.toggleIsSearchActive()
                        }
                    }) {
                        Image(systemName: viewModel.isSearchActive ? "xmark.circle.fill" : "magnifyingglass")
                            .foregroundColor(.primary)
                    }
                    NavigationLink(destination: CategoryInsertScreen()) {
                        Image(systemName: "plus")
                            .foregroundColor(.primary)
                    }
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 20)
                .padding(.top, 10)
                .padding(.bottom, 5)

                BannerAdView(adUnitID: bannerAdUnitID, width: 320, height: 50)
                    .frame(width: 320, height: 50)
                    .padding(.bottom, 10)

                List {
                    ForEach(viewModel.filteredCategories, id: \.id) { category in
                        ZStack {
                            NavigationLink(destination: CategoryUpdateScreen(
                                categoryId: category.id?.int64Value ?? 0
                            )) {
                                EmptyView()
                            }
                            .opacity(0)
                            .buttonStyle(.plain)
                            VStack(alignment: .leading, spacing: 0) {
                                HStack(alignment: .center) {
                                    Text(category.title)
                                        .font(.headline)
                                        .lineLimit(1)
                                        .frame(maxWidth: .infinity, alignment: .leading)
                                        .foregroundColor(.black)
                                    Button(action: {
                                        print("Category ID: \(category.id?.int64Value ?? 0)")
                                        alertItem = AlertItem.deleteConfirmation(
                                            itemName: category.title,
                                            onDelete: {
                                                if let id = category.id?.int64Value {
                                                    viewModel.deleteCategoryById(id: id)
                                                }
                                            },
                                            onCancel: {}
                                        )
                                    }) {
                                        Image(systemName: "xmark.circle.fill")
                                            .font(.body)
                                            .foregroundColor(.black)
                                    }
                                    .buttonStyle(.plain)
                                }
                                .padding(.vertical, 20)
                                .padding(.horizontal, 10)
                                Text("Oluşturma Tarihi: \(category.createdAt.format())")
                                    .font(.caption)
                                    .foregroundColor(.black)
                                    .frame(maxWidth: .infinity, alignment: .trailing)
                                    .padding(.bottom, 10)
                                    .padding(.horizontal, 10)
                            }
                            .background(Color(sharedColorLong: category.colorHex))
                            .cornerRadius(10)
                            .shadow(color: Color.black.opacity(0.2), radius: 3, x: 0, y: 2)
                            .padding(5)
                        }
                        .listRowInsets(EdgeInsets())
                        .listRowSeparator(.hidden)
                    }
                }
                .listStyle(.plain)
                if viewModel.filteredCategories.isEmpty {
                    Text(viewModel.searchText.isEmpty
                            ? "Henüz hiç kategori yok. Eklemek için '+' butonuna dokunun."
                            : "Hiç kategori bulunamadı.")
                        .foregroundColor(.gray)
                        .padding()
                }
            }
            .navigationBarHidden(true)
            .onAppear { viewModel.loadCategories() }
            .alert(item: $alertItem) { alertItem in
                Alert(
                    title: Text(alertItem.title),
                    message: alertItem.message != nil ? Text(alertItem.message!) : nil,
                    primaryButton: alertItem.primaryButton,
                    secondaryButton: alertItem.secondaryButton ?? .cancel()
                )
            }
            .onReceive(viewModel.$errorMessage) { newValue in
                if let message = newValue {
                    alertItem = AlertItem.error(
                        message: message,
                        onDismiss: { viewModel.clearErrorMessage() }
                    )
                }
            }
        }
    }
}   
