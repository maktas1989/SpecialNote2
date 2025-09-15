import SwiftUI
import shared

struct NoteListScreen: View {
    @Environment(\.dismiss) var dismiss
    @StateObject private var viewModel: NoteListViewModel
    @State private var isSearchActive: Bool = false
    @State private var alertItem: AlertItem?
    
    private let bannerAdUnitID = "ca-app-pub-3952893430741480/8240264665" // BURAYI KENDİ KİMLİĞİNLE DEĞİŞTİR

    init(categoryId: Int64) { // 'Int64' olmalı, burada bir yazım hatası olabilir
        _viewModel = StateObject(wrappedValue: NoteListViewModel(categoryId: categoryId))
    }

    var body: some View {
        NavigationView {
            VStack {
                HStack {
                    // Geri butonu: Sadece sol taraftan bir boşluk veriyoruz
                    Button(action: { dismiss() }) {
                        Image(systemName: "chevron.left")
                            .font(.title2)
                            .fontWeight(.bold)
                            .foregroundColor(.primary)
                    }
                    if isSearchActive {
                        TextField("Not Ara...", text: $viewModel.searchText)
                            .textFieldStyle(.roundedBorder)
                            .frame(maxWidth: .infinity)
                            .transition(.move(edge: .leading))
                            .padding(.horizontal, 0)
                    } else {
                        Text("Tüm Notlar")
                            .font(.title2)
                            .fontWeight(.bold)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    Spacer()
                    Button(action: {
                        withAnimation {
                            isSearchActive.toggle()
                            if !isSearchActive {
                                viewModel.searchText = ""
                            }
                        }
                    }) {
                        Image(systemName: isSearchActive ? "xmark.circle.fill" : "magnifyingglass")
                            .foregroundColor(.primary)
                    }
                    .padding(.trailing, 0)
                    NavigationLink(destination: NoteInsertScreen(categoryId: viewModel.categoryId)) {
                        Image(systemName: "plus")
                            .foregroundColor(.primary)
                    }
                    .padding(.trailing, 16)
                }
                .padding(.horizontal, 0) 
                .padding(.vertical, 20)
                .padding(.top, 10)
                .padding(.bottom, 5)
                Spacer()
                if viewModel.isLoading {
                    ProgressView("Notlar Yükleniyor...")
                        .padding()
                    Spacer()
                } else if viewModel.filteredNotes.isEmpty {
                    Text(viewModel.searchText.isEmpty
                            ? "Henüz hiç not yok. Eklemek için '+' butonuna dokunun."
                            : "Hiç not bulunamadı.")
                        .foregroundColor(.gray)
                        .padding()
                } else {
                    
                BannerAdView(adUnitID: bannerAdUnitID, width: 320, height: 50)
                    .frame(width: 320, height: 50)
                    .padding(.bottom, 10)
                
                    List {
                        ForEach(viewModel.filteredNotes, id: \.id) { note in
                            ZStack {
                                NavigationLink(
                                    destination: NoteUpdateScreen(
                                        noteId: note.id?.int64Value ?? 0,
                                        categoryId: viewModel.categoryId
                                    )) {
                                    EmptyView()
                                }
                                VStack(alignment: .leading, spacing: 0) {
                                    HStack(alignment: .center) {
                                        Text(note.title)
                                            .font(.headline)
                                            .lineLimit(1)
                                            .frame(maxWidth: .infinity, alignment: .leading)
                                            .foregroundColor(.black)
                                        
                                        // Silme Butonu
                                        Button(action: {
                                            print("Note ID: \(note.id?.int64Value ?? 0)")
                                            alertItem = AlertItem.deleteConfirmation(
                                                itemName: "Not",
                                                onDelete: {
                                                    if let id = note.id?.int64Value {
                                                        viewModel.deleteNoteById(id: id)
                                                    }
                                                },
                                                onCancel: {}
                                            )
                                        }) {
                                            Image(systemName: "xmark.circle.fill")
                                                .font(.body)
                                                .foregroundColor(.black)
                                        }
                                        .buttonStyle(.plain) // Buton stilini düz yap
                                    }
                                    .padding(.vertical, 20)
                                    .padding(.horizontal, 10)
                                    
                                    Text(note.content)
                                        .font(.subheadline)
                                        .lineLimit(3)
                                        .multilineTextAlignment(.leading)
                                        .frame(maxWidth: .infinity, alignment: .leading)
                                        .foregroundColor(.black.opacity(0.5))
                                        .padding(.horizontal, 10)
                                    
                                    HStack {
                                        if note.isReminderSet {
                                            HStack(spacing: 4) {
                                                Image(systemName: "bell.fill")
                                                    .font(.caption)
                                                    .foregroundColor(Color.black)
                                                if let reminderTime = note.reminderTime {
                                                    Text("Hatırlatıcı: \(reminderTime.format())")
                                                        .font(.caption)
                                                        .foregroundColor(Color.black)
                                                } else {
                                                    Text("Hatırlatıcı: Ayarlı")
                                                        .font(.caption)
                                                        .foregroundColor(Color.black)
                                                }
                                            }
                                        } else {
                                            Text("Hatırlatıcı Ayarlı Değil")
                                                .font(.caption)
                                                .foregroundColor(.black)
                                        }
                                        Spacer()
                                        VStack(alignment: .trailing, spacing: 6) {
                                            Text("Oluşturma: \(note.createdAt.format())")
                                                .font(.caption)
                                                .foregroundColor(.black)
                                            if let updatedAt = note.updatedAt {
                                                Text("Güncelleme: \(updatedAt.format())")
                                                    .font(.caption)
                                                    .foregroundColor(.black)
                                            }
                                        }
                                    }
                                    .padding(.horizontal, 10)
                                    .padding(.top, 20)
                                    .padding(.bottom, 10)
                                }
                                .background(Color(sharedColorLong: note.colorHex))
                                .cornerRadius(10)
                                .shadow(color: Color.black.opacity(0.2), radius: 3, x: 0, y: 2)
                                .padding(5)
                                
                            } // ZStack sonu
                            .listRowInsets(EdgeInsets())
                            .listRowSeparator(.hidden)
                            .listRowBackground(Color.clear) // Liste arka planını şeffaf yap
                        }
                    }
                    .listStyle(.plain)
                    .background(Color.clear)
                }
            }
            .navigationBarHidden(true)
            .onAppear {
                viewModel.loadNotesForCategory()
            }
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
