// iosApp/iosApp/utils/KotlinToLong.swift (veya Int64+KotlinLong.swift)

import Foundation
import shared // shared modülünü import ettiğinden emin ol

// Swift Int64'ü KotlinLong'a çeviren uzantı.
extension Int64 {
    func toKotlinLong() -> KotlinLong {
        return KotlinLong(value: self)
    }
}
