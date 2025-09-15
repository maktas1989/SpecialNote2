import SwiftUI
import shared
import GoogleMobileAds
import UIKit

struct CategoryUpdateScreen: View {
    @StateObject private var viewModel: CategoryUpdateViewModel
    @Environment(\.dismiss) var dismiss

    @StateObject private var interstitialAdManager = InterstitialAdManager(adUnitID: "ca-app-pub-3952893430741480/4011846241")

    @State private var rootViewController: UIViewController?

    @State private var navigateToNotesList: Bool = false {
        didSet {
            print("CategoryUpdateScreen: navigateToNotesList değeri değişti: \(navigateToNotesList)")
        }
    }

    init(categoryId: Int64?) {
        _viewModel = StateObject(wrappedValue: CategoryUpdateViewModel(categoryId: categoryId))
    }

    var body: some View {
        ZStack(alignment: .bottom) {
            VStack(spacing: 0) {
                HStack {
                    Button(action: { dismiss() }) {
                        Image(systemName: "chevron.left")
                            .font(.title2)
                            .fontWeight(.bold)
                            .foregroundColor(.primary)
                            .padding(.top, 10)
                    }
                    .padding(.trailing, 0)

                    Text("Kategoriyi Düzenle")
                        .font(.title2)
                        .fontWeight(.bold)
                        .foregroundColor(.primary)
                        .padding(.top, 10)
                    Spacer()
                }
                .padding(.horizontal, 0)
                .padding(.vertical, 20)
                .background(Color(.systemBackground))

                VStack(alignment: .leading) {
                    Text("Burası kategoriye ait bilgiler içerir")
                        .fontWeight(.bold)
                        .font(.system(size: 14))
                        .foregroundColor(.primary)
                        .padding(.vertical, 5)
                        .padding(.leading, 15)
                    Divider()
                        .background(Color.primary.opacity(0.7))

                    if let categoryIdToView = viewModel.state.categoryId {
                        Button {
                            if let rootVC = UIApplication.shared.windows.first?.rootViewController {
                                self.rootViewController = rootVC
                                // MARK: - DÜZELTME: interstitialAdManager.showAdIfReady çağrısında .wrappedValue
                                interstitialAdManager.showAdIfReady(from: rootVC) {
                                    DispatchQueue.main.async {
                                        print("AdMob: Reklam akışı tamamlandı, navigasyon tetikleniyor -> navigateToNotesList = true")
                                        self.navigateToNotesList = true
                                    }
                                }
                            } else {
                                print("AdMob: rootViewController bulunamadı, reklam gösterilemiyor. Direkt Notlara gidiliyor.")
                                self.navigateToNotesList = true
                            }
                        } label: {
                            HStack {
                                Text("Kategoriye ait notları görüntülemek için tıklayınız")
                                    .fontWeight(.bold)
                                    .font(.system(size: 14))
                                    .foregroundColor(.primary)
                                    .padding(.leading, 15)
                                Spacer()
                            }
                            .padding(.vertical, 5)
                        }

                    } else {
                        Text("Kategori ID'si mevcut değil. Lütfen önce kategoriyi kaydedin.")
                            .foregroundColor(.white)
                            .font(.caption)
                            .padding(.leading, 15)
                            .padding(.vertical, 5)
                    }
                }
                .padding(15)
                .background(Color(.systemBackground))
                .padding(.horizontal, 0)

                Color(sharedColorLong: viewModel.state.categoryColor)
                    .overlay(
                        VStack {
                            TextField(
                                "",
                                text: $viewModel.state.categoryTitle,
                                prompt: Text("Lütfen kategori adını yazınız").foregroundColor(.black)
                            )
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundColor(.black)
                            .padding(.horizontal)
                            .padding(.vertical, 12)
                            .background(Color.clear)
                            .cornerRadius(8)
                            .accentColor(.black)

                            Button("Rastgele Renk Ata") {
                                viewModel.assignRandomCategoryColor()
                            }
                            .padding()
                            .foregroundColor(.white)
                            .background(Color.black.opacity(0.6))
                            .cornerRadius(8)
                            Spacer()
                        }
                        .padding()
                    )
                    .ignoresSafeArea(.keyboard)
            }
            FloatingActionButtonView(action: {
                viewModel.updateCategory()
            })
            .padding(.bottom, 20)
        }
        .background(Color(.systemGray6).ignoresSafeArea())
        .onAppear {
            print("AdMob: CategoryUpdateScreen göründü, reklam yükleniyor...")
            // MARK: - DÜZELTME: interstitialAdManager.loadInterstitialAd çağrısında .wrappedValue
            interstitialAdManager.loadInterstitialAd()
            self.navigateToNotesList = false
        }
        .onDisappear {
            // MARK: - DÜZELTME: interstitialAdManager.interstitialAd erişiminde .wrappedValue
            interstitialAdManager.interstitialAd = nil
            self.navigateToNotesList = false
        }
        .navigationBarHidden(true)
        .navigationBarBackButtonHidden(true)
        .background(
            NavigationLink(
                destination: NoteListScreen(categoryId: viewModel.state.categoryId ?? 0)
                    .navigationBarBackButtonHidden(true)
                    .navigationBarHidden(true),
                isActive: $navigateToNotesList
            ) {
                EmptyView()
            }
        )
        .alert(isPresented: $viewModel.state.showAlert) {
            Alert(
                title: Text(viewModel.state.categoryUpdatedSuccessfully ? "Başarılı" : "Hata"),
                message: Text(viewModel.state.errorMessage ?? "Bir sorun oluştu."),
                dismissButton: .default(Text("Tamam")) {
                    if viewModel.state.categoryUpdatedSuccessfully {
                        dismiss()
                    }
                    viewModel.state.showAlert = false
                    viewModel.state.errorMessage = nil
                }
            )
        }
        .onChange(of: viewModel.state.categoryUpdatedSuccessfully) { success in
            if success {
                dismiss()
                viewModel.state.categoryUpdatedSuccessfully = false
            }
        }
    }
}
