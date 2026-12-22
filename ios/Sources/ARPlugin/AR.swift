import ARKit
import RealityKit
import UIKit
import WebKit

/// All methods must be called on the main thread.
final class AR: NSObject, ARSessionDelegate {
    var onPlane: (([String: Any]) -> Void)?
    private var arView: ARView?
    private weak var webView: WKWebView?
    private var wasOpaque = true
    private var previousBackground: UIColor?
    private var previousScrollBackground: UIColor?

    var isRunning: Bool { arView != nil }

    func start(below webView: WKWebView, planes: String) -> Bool {
        stop()
        guard let container = webView.superview else { return false }

        let view = ARView(frame: container.bounds, cameraMode: .ar, automaticallyConfigureSession: false)
        view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        container.insertSubview(view, belowSubview: webView)

        wasOpaque = webView.isOpaque
        previousBackground = webView.backgroundColor
        previousScrollBackground = webView.scrollView.backgroundColor
        webView.isOpaque = false
        webView.backgroundColor = .clear
        webView.scrollView.backgroundColor = .clear

        let configuration = ARWorldTrackingConfiguration()
        switch planes {
        case "vertical": configuration.planeDetection = [.vertical]
        case "both": configuration.planeDetection = [.horizontal, .vertical]
        default: configuration.planeDetection = [.horizontal]
        }
        view.session.delegate = self
        view.session.run(configuration)

        self.arView = view
        self.webView = webView
        return true
    }

    func hitTest(x: Double, y: Double) -> [String: Float]? {
        guard let arView = arView, let webView = webView else { return nil }
        let point = webView.convert(CGPoint(x: x, y: y), to: arView)
        guard let result = arView.raycast(from: point, allowing: .estimatedPlane, alignment: .any).first else {
            return nil
        }
        return vector(result.worldTransform)
    }

    func placeModel(url: URL, position: SIMD3<Float>) throws {
        guard let arView = arView else { return }
        let model = try Entity.load(contentsOf: url)
        let anchor = AnchorEntity(world: position)
        anchor.addChild(model)
        arView.scene.addAnchor(anchor)
    }

    func stop() {
        guard let view = arView else { return }
        view.session.pause()
        view.removeFromSuperview()
        arView = nil
        webView?.isOpaque = wasOpaque
        webView?.backgroundColor = previousBackground
        webView?.scrollView.backgroundColor = previousScrollBackground
    }

    func session(_ session: ARSession, didAdd anchors: [ARAnchor]) {
        for case let plane as ARPlaneAnchor in anchors {
            onPlane?([
                "id": plane.identifier.uuidString,
                "alignment": plane.alignment == .vertical ? "vertical" : "horizontal",
                "width": plane.planeExtent.width,
                "height": plane.planeExtent.height,
                "position": vector(plane.transform)
            ])
        }
    }

    private func vector(_ transform: simd_float4x4) -> [String: Float] {
        let column = transform.columns.3
        return ["x": column.x, "y": column.y, "z": column.z]
    }
}
