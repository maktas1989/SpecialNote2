import SwiftUI
import shared

extension Color {
    init(sharedColorLong hex: Int64) {
        let alpha = Double((hex >> 24) & 0xFF) / 255.0
        let red = Double((hex >> 16) & 0xFF) / 255.0
        let green = Double((hex >> 8) & 0xFF) / 255.0
        let blue = Double(hex & 0xFF) / 255.0
        self.init(
            .sRGB,
            red: red,
            green: green,
            blue: blue,
            opacity: alpha
        )
    }
    
    func toSharedColorLong() -> Int64 {
        let components = self.cgColor?.components
        let r: CGFloat = components?[0] ?? 0.0
        let g: CGFloat = components?.count ?? 0 > 2 ? components?[1] ?? 0.0 : components?[0] ?? 0.0
        let b: CGFloat = components?.count ?? 0 > 2 ? components?[2] ?? 0.0 : components?[0] ?? 0.0
        let a: CGFloat = components?.count ?? 0 > 3 ? components?[3] ?? 0.0 : 1.0
        let alpha = Int64(a * 255.0) << 24
        let red = Int64(r * 255.0) << 16
        let green = Int64(g * 255.0) << 8
        let blue = Int64(b * 255.0)
        return alpha | red | green | blue
    }
}
