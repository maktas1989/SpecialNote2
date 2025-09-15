import SwiftUI
import GoogleMobileAds // GADMobileAds ve diğerleri için bu import gerekli
import UIKit

struct BannerViewControllerRepresentable: UIViewControllerRepresentable {
    let adUnitID: String
    let adSize: AdSize

    // MARK: - Coordinator Class
    class Coordinator: NSObject, BannerViewDelegate {
        var parent: BannerViewControllerRepresentable

        init(_ parent: BannerViewControllerRepresentable) {
            self.parent = parent
        }

        func bannerViewDidReceiveAd(_ bannerView: BannerView) {
            print("AdMob: Reklam başarıyla yüklendi! 👍")
        }

        // Hata yakalama metodunu güncelliyoruz
        func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) {
            print("AdMob: Reklam yüklenirken hata oluştu! 🚨")
            print("AdMob Hata Detayı: \(error.localizedDescription)") // Kullanıcıya gösterilecek hata mesajı

            // Hatanın koduna erişmek için error._code kullanıyoruz
            let errorCode = (error as NSError).code // NSError'e dönüştürüp kodu alıyoruz

            print("AdMob Genel Hata Kodu: \(errorCode)")

            // Bilinen AdMob hata kodlarını kontrol edelim
            switch errorCode {
            case 0: // GADRequestError.invalidRequest.rawValue'ya karşılık gelebilir
                print("AdMob Hata Analizi: Geçersiz istek. Reklam birimi kimliği veya uygulama kimliği yanlış olabilir.")
            case 1: // GADRequestError.noFill.rawValue'ya karşılık gelebilir
                print("AdMob Hata Analizi: Reklam yok (No fill). Muhtemelen henüz gösterilecek reklam yok veya çok fazla test isteği yapıldı.")
            case 2: // GADRequestError.networkError.rawValue'ya karşılık gelebilir
                print("AdMob Hata Analizi: Ağ hatası. İnternet bağlantısını kontrol edin veya güvenlik duvarını.")
            case 3: // GADRequestError.internalError.rawValue'ya karşılık gelebilir
                print("AdMob Hata Analizi: Dahili hata. AdMob SDK'sında bir sorun olabilir.")
            // GADRequestError enum'undaki diğer rawValue'ları da ekleyebiliriz
            // Örneğin: GADRequestError.osVersionTooLow.rawValue (4), GADRequestError.timeout.rawValue (5)
            default:
                print("AdMob Hata Analizi: Bilinmeyen veya farklı bir hata kodu. Lütfen AdMob dokümantasyonuna bakın.")
            }
        }

        func bannerViewWillPresentScreen(_ bannerView: BannerView) {
            print("AdMob: Reklam tıklandı ve ekran açılıyor.")
        }

        func bannerViewWillDismissScreen(_ bannerView: BannerView) {
            print("AdMob: Reklam ekranı kapatılıyor.")
        }

        func bannerViewDidDismissScreen(_ bannerView: BannerView) {
            print("AdMob: Reklam ekranı tamamen kapatıldı.")
        }
    }

    func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    func makeUIViewController(context: Context) -> UIViewController {
        let bannerVC = UIViewController()
        let bannerView = BannerView(adSize: adSize)

        bannerView.adUnitID = adUnitID
        bannerView.rootViewController = bannerVC
        bannerView.delegate = context.coordinator
        bannerView.load(Request())
        
        bannerVC.view.addSubview(bannerView)
        bannerView.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            bannerView.centerXAnchor.constraint(equalTo: bannerVC.view.centerXAnchor),
            bannerView.centerYAnchor.constraint(equalTo: bannerVC.view.centerYAnchor)
        ])
        
        return bannerVC
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
        // Güncelleme işlemleri buraya
    }
}

struct BannerAdView: View {
    let adUnitID: String
    let width: CGFloat
    let height: CGFloat

    var body: some View {
        let customAdSize = AdSize(size: CGSize(width: width, height: height), flags: 0)
        BannerViewControllerRepresentable(adUnitID: adUnitID, adSize: customAdSize)
            .frame(width: width, height: height)
            .background(Color.clear)
    }
}
