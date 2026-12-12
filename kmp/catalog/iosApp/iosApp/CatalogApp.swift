import Catalog
import SwiftUI

@main
struct CatalogApp: App {
    var body: some Scene {
        WindowGroup { CatalogView().ignoresSafeArea() }
    }
}

struct CatalogView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        // Launch arguments: "-page Button" opens a page directly, "-rtl YES" mirrors the app, "-fontScale 2" enlarges text.
        let options = UserDefaults.standard
        let scale = options.float(forKey: "fontScale")
        return MainViewControllerKt.MainViewController(
            page: options.string(forKey: "page"),
            rtl: options.bool(forKey: "rtl"),
            fontScale: scale > 0 ? scale : 1
        )
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
