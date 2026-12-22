// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "WorldlinesAr",
    platforms: [.iOS(.v16)],
    products: [
        .library(
            name: "WorldlinesAr",
            targets: ["ARPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor.git", from: "9.0.0")
    ],
    targets: [
        .target(
            name: "ARPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor")
            ],
            path: "ios/Sources/ARPlugin")
    ]
)