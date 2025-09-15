// InterstitialAdManager.swift
import Foundation
import GoogleMobileAds // Bu import satırı değişmiyor
import SwiftUI
import UIKit

class InterstitialAdManager: NSObject, ObservableObject, FullScreenContentDelegate {
    @Published var interstitialAd: InterstitialAd? // Bu InterstitialAd senin kmm shared modülünden veya eski AdMob yapından geliyor
    @Published var isLoading: Bool = false
    let adUnitID: String

    var onAdCompletion: (() -> Void)?

    private var isAdBeingPresented: Bool = false

    init(adUnitID: String) {
        self.adUnitID = adUnitID
        super.init()
    }

    func loadInterstitialAd() {
        guard !isLoading && interstitialAd == nil else {
            print("AdMob: Zaten bir reklam yükleniyor veya yüklü. Tekrar yükleme iptal edildi. 🛑")
            return
        }

        print("AdMob: Geçiş reklamı yükleniyor... ⏳")
        isLoading = true
        interstitialAd = nil

        let request = Request() // Senin projenin Request tipi

        // MARK: - DÜZELTME: load metodunun argüman etiketleri ve tipi (SDK versiyonuna göre)
        // Eğer InterstitialAd sınıfı GoogleMobileAds'den geliyorsa bu şekildedir.
        // Yok eğer KMM shared modülün kendi wrapper sınıfıysa, onun tanımlanmış metoduna bakmak gerekir.
        // En son ve uyumlu olması gereken hali:
        InterstitialAd.load(with: adUnitID, request: request, completionHandler: { [weak self] ad, error in
            guard let self = self else { return }

            self.isLoading = false

            if let error = error {
                print("AdMob: Geçiş reklamı yüklenirken hata oluştu! 🚨")
                print("AdMob Hata Detayı: \(error.localizedDescription)")
                let errorCode = (error as NSError).code
                print("AdMob Genel Hata Kodu: \(errorCode)")
                self.interstitialAd = nil
                
                self.onAdCompletion?()
                self.onAdCompletion = nil
                self.isAdBeingPresented = false
                return
            }

            self.interstitialAd = ad
            self.interstitialAd?.fullScreenContentDelegate = self
            print("AdMob: Geçiş reklamı başarıyla yüklendi! ✅")
            
            if self.onAdCompletion != nil {
                print("AdMob: Reklam yüklendi ve bekleyen bir gösterim/navigasyon isteği vardı, şimdi gösteriliyor. 📺")
                if let rootVC = UIApplication.shared.windows.first?.rootViewController {
                    // MARK: - DÜZELTME: present metodunun argüman etiketi (fromRootViewController yerine from)
                    self.interstitialAd?.present(from: rootVC) // Sadece 'from:' olarak düzeltildi
                } else {
                    print("AdMob: Root View Controller bulunamadı, reklam yüklenmesine rağmen gösterilemiyor. Direkt devam.")
                    self.onAdCompletion?()
                    self.onAdCompletion = nil
                }
            } else {
                print("AdMob: Reklam yüklendi, ancak şu an bekleyen bir gösterim isteği yok.")
            }
        })
    }

    func showAdIfReady(from viewController: UIViewController, completion: @escaping () -> Void) {
        guard !isAdBeingPresented else {
            print("AdMob: Zaten bir reklam gösteriliyor. Yeni istek yok sayıldı. ⏳")
            completion()
            return
        }
        
        self.onAdCompletion = completion

        if let ad = interstitialAd {
            print("AdMob: Geçiş reklamı anında gösteriliyor. 📺")
            isAdBeingPresented = true
            // MARK: - DÜZELTME: present metodunun argüman etiketi (fromRootViewController yerine from)
            ad.present(from: viewController) // Sadece 'from:' olarak düzeltildi
        } else if isLoading {
            print("AdMob: Reklam hala yükleniyor, gösterim isteği bekletiliyor... ⏳")
        } else {
            print("AdMob: Geçiş reklamı mevcut değil veya yüklenemedi. Direkt devam ediliyor. ❌")
            isAdBeingPresented = false
            self.onAdCompletion?()
            self.onAdCompletion = nil
        }
    }

    // MARK: - FullScreenContentDelegate Metotları

    func adWillPresentFullScreenContent(_ ad: FullScreenPresentingAd) {
        print("AdMob: Geçiş reklamı gösterilecek. 🎬")
    }

    func ad(_ ad: FullScreenPresentingAd, didFailToShowFullScreenContentWithError error: Error) {
        print("AdMob: Geçiş reklamı gösterilirken hata oluştu: \(error.localizedDescription) 💥")
        self.interstitialAd = nil
        self.isAdBeingPresented = false
        self.onAdCompletion?()
        self.onAdCompletion = nil
        self.loadInterstitialAd()
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        print("AdMob: Geçiş reklamı kapatıldı. Yeni bir reklam yüklenecek ve navigasyon tetiklenecek. 🚀")
        self.interstitialAd = nil
        self.isAdBeingPresented = false
        self.onAdCompletion?()
        self.onAdCompletion = nil
        self.loadInterstitialAd()
    }
}
