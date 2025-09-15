import SwiftUI
import shared

struct CategoryInsertScreen: View {
    @StateObject private var viewModel: CategoryInsertViewModel
    @Environment(\.dismiss) var dismiss

    init() {
        _viewModel = StateObject(wrappedValue: CategoryInsertViewModel())
    }

    var body: some View {
        ZStack(alignment: .bottom) {
            VStack {
                HStack {
                    Button(action: {
                        dismiss()
                    }) {
                        Image(systemName: "chevron.left")
                            .font(.title2)
                            .fontWeight(.bold)
                            .foregroundColor(.primary)
                            .padding(.top, 10)
                    }
                    .padding(.trailing, 0)
                    Text("Kategori Ekle")
                        .font(.title2)
                        .fontWeight(.bold)
                        .foregroundColor(.primary)
                        .padding(.top, 10)
                    Spacer()
                }
                .padding(.horizontal, 0)
                .padding(.vertical, 20)
                .padding(.bottom, 5)
                Color(sharedColorLong: viewModel.state.categoryColor.int64Value)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .overlay(
                        VStack {
                            TextField(
                                "",
                                text: $viewModel.state.categoryTitle,
                                prompt: Text("Lütfen bu alana kategori adını yazınız").foregroundColor(.black)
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
                viewModel.saveCategory()
            })
            .padding(.bottom, 10)
        }
        .navigationBarHidden(true)
        .navigationBarTitleDisplayMode(.inline)
        .overlay {
            if viewModel.state.isSaving {
                ProgressView("Kaydediliyor...")
                    .padding()
                    .background(Color.secondary.opacity(0.8))
                    .cornerRadius(10)
                    .shadow(radius: 5)
            }
        }
        .alert(isPresented: Binding(get: {
            viewModel.state.showAlert && !viewModel.state.categorySavedSuccessfully
        }, set: { _ in
            viewModel.state.showAlert = false
            viewModel.state.alertMessage = ""
        })) {
            Alert(
                title: Text("Hata"),
                message: Text(viewModel.state.alertMessage),
                dismissButton: .default(Text("Tamam"))
            )
        }
        .onChange(of: viewModel.state.categorySavedSuccessfully) { success in
            if success {
                dismiss()
                viewModel.state.categorySavedSuccessfully = false
            }
        }
    }
}
