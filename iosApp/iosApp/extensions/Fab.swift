import SwiftUI
import shared

struct FloatingActionButtonView: View {
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Image(systemName: "checkmark")
                .resizable()
                .scaledToFit()
                .frame(width: 16, height: 16)
                .foregroundColor(Color.white)
        }
        .frame(width: 55, height: 55)
        .background(Color(sharedColorLong: 0xFFFF6F00))
        .cornerRadius(10)
        .shadow(radius: 4)
    }
}

extension View {
    @ViewBuilder
    func safeAreaPaddingFix() -> some View {
        if #available(iOS 17.0, *) {
            self.safeAreaPadding(.bottom)
        } else {
            self.padding(.bottom, 0)
        }
    }
    
}
