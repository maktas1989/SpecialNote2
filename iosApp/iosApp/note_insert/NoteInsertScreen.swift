import SwiftUI
import shared

struct NoteInsertScreen: View {
    @StateObject var viewModel: NoteInsertViewModel
    @Environment(\.dismiss) var dismiss
    @State private var keyboardHeight: CGFloat = 0

    init(categoryId: Int64, noteId: Int64? = nil) {
        _viewModel = StateObject(wrappedValue: NoteInsertViewModel(
            categoryId: categoryId
        ))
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
                    Text("Not Ekle")
                        .font(.title2)
                        .fontWeight(.bold)
                        .foregroundColor(.primary)
                        .padding(.top, 10)
                    Spacer()
                }
                .padding(.horizontal, 0)
                .padding(.vertical, 20)
                .padding(.bottom, 5)
                Color(sharedColorLong: viewModel.state.noteColor.int64Value)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .overlay(
                        ScrollView {
                            VStack(alignment: .leading, spacing: 16) {
                                ZStack(alignment: .leading) {
                                    if viewModel.state.title.isEmpty {
                                        Text("Lütfen bu alana not adını yazınız")
                                            .foregroundColor(.black)
                                            .font(.system(size: 16, weight: .semibold))
                                            .padding(.horizontal)
                                            .padding(.vertical, 12)
                                    }

                                    TextField("", text: $viewModel.state.title)
                                        .font(.system(size: 16, weight: .semibold))
                                        .foregroundColor(.black)
                                        .padding(.horizontal)
                                        .padding(.vertical, 12)
                                        .background(RoundedRectangle(cornerRadius: 8).fill(Color.clear))
                                        .accentColor(.black)
                                }
                                Divider().background(Color.primary.opacity(0.7))
                                ZStack(alignment: .leading) {
                                    if viewModel.state.content.isEmpty {
                                        Text("Lütfen bu alana not'un açıklamasını yazınız")
                                            .foregroundColor(.black)
                                            .font(.system(size: 16, weight: .semibold))
                                            .padding(.horizontal)
                                            .padding(.vertical, 12)
                                    }

                                    TextField("", text: $viewModel.state.content)
                                        .font(.system(size: 16, weight: .semibold))
                                        .foregroundColor(.black)
                                        .padding(.horizontal)
                                        .padding(.vertical, 12)
                                        .background(RoundedRectangle(cornerRadius: 8).fill(Color.clear))
                                        .accentColor(.black)
                                }
                                HStack {
                                    Spacer()
                                    Button("Rastgele Renk Ata") {
                                        viewModel.assignRandomNoteColor()
                                    }
                                    .padding(.horizontal, 16)
                                    .padding(.vertical, 10)
                                    .foregroundColor(.white)
                                    .background(Color.black.opacity(0.6))
                                    .cornerRadius(8)
                                    Spacer()
                                }

                                Spacer()
                            }
                            .padding()
                        }
                    )
                    .ignoresSafeArea(.keyboard)
            }
            ZStack {
                VStack {
                    Toggle(isOn: Binding(
                        get: { viewModel.state.hasReminder },
                        set: { viewModel.setHasReminder(newValue: $0) }
                    )) {
                        Text("Hatırlatıcı Ekle")
                            .foregroundColor(.black)
                            .font(.system(size: 16, weight: .semibold))
                    }
                    .padding(.top, 10)
                    /*FloatingActionButtonView(action: {
                        viewModel.saveNote()
                    })
                    .padding(.bottom, viewModel.state.hasReminder ? 10 : 0)*/
                    if viewModel.state.hasReminder {
                        VStack(alignment: .leading, spacing: 10) {
                            HStack {
                                DatePicker(
                                    "Tarih Seç",
                                    selection: Binding(
                                        get: { viewModel.state.reminderDate ?? Date() },
                                        set: { viewModel.setReminderDate(newValue: $0) }
                                    ),
                                    displayedComponents: .date
                                )
                                .datePickerStyle(.compact)
                                .labelsHidden()
                                .colorScheme(.light)
                                .accentColor(.black)
                                Spacer()
                            }
                            .padding(.vertical, 12)
                            .padding(.horizontal, 12)
                            .frame(maxWidth: .infinity)
                            .background(Color.white.opacity(0.3))
                            .cornerRadius(8)
                            HStack {
                                DatePicker(
                                    "Saat Seç",
                                    selection: Binding(
                                        get: { viewModel.state.reminderTime ?? Date() },
                                        set: { viewModel.setReminderTime(newValue: $0) }
                                    ),
                                    displayedComponents: .hourAndMinute
                                )
                                .labelsHidden()
                                .colorScheme(.light)
                                .accentColor(.black)
                                Spacer()
                            }
                            .padding(.vertical, 12)
                            .padding(.horizontal, 12)
                            .frame(maxWidth: .infinity)
                            .background(Color.white.opacity(0.3))
                            .cornerRadius(8)
                        }
                    }
                }
                .padding(15)
                .background(Color.white.opacity(0.2))
                .foregroundColor(.black)
                .cornerRadius(8)
                .padding(.bottom, 20)
            }
            .animation(.easeOut(duration: 0.25), value: keyboardHeight)
            FloatingActionButtonView(action: {
                viewModel.saveNote()
            })
            .padding(.bottom, 25)
        }
        .navigationBarHidden(true)
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            NotificationCenter.default.addObserver(forName: UIResponder.keyboardWillShowNotification, object: nil, queue: .main) { notification in
                if let frame = notification.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? CGRect {
                    withAnimation {
                        keyboardHeight = frame.height
                    }
                }
            }

            NotificationCenter.default.addObserver(forName: UIResponder.keyboardWillHideNotification, object: nil, queue: .main) { _ in
                withAnimation {
                    keyboardHeight = 0
                }
            }
        }
        .onDisappear {
            NotificationCenter.default.removeObserver(self)
        }
        .onDisappear {
            NotificationCenter.default.removeObserver(self)
        }
        .alert(isPresented: Binding(get: {
            viewModel.state.showAlert && !viewModel.state.noteSavedSuccessfully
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
        .onChange(of: viewModel.state.noteSavedSuccessfully) { success in
            if success {
                dismiss()
                viewModel.state.noteSavedSuccessfully = false
            }
        }
    }
}
