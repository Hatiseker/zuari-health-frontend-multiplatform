import SwiftUI
import Shared

@main
struct iOSApp: App {
    
    init() {
        // Start Koin for iOS
        KoinInitializer().init()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
