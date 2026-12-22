import ARKit
import AVFoundation
import Capacitor
import Foundation

@objc(ARPlugin)
public class ARPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "ARPlugin"
    public let jsName = "AR"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "isSupported", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "start", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "hitTest", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "placeModel", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stop", returnType: CAPPluginReturnPromise)
    ]
    private let implementation = AR()

    override public func load() {
        implementation.onPlane = { [weak self] plane in
            self?.notifyListeners("planeDetected", data: plane)
        }
    }

    @objc func isSupported(_ call: CAPPluginCall) {
        call.resolve(["supported": ARWorldTrackingConfiguration.isSupported])
    }

    @objc func start(_ call: CAPPluginCall) {
        guard ARWorldTrackingConfiguration.isSupported else {
            call.reject("AR is not supported on this device.")
            return
        }
        let planes = call.getString("planes") ?? "horizontal"
        AVCaptureDevice.requestAccess(for: .video) { granted in
            DispatchQueue.main.async {
                guard granted else {
                    call.reject("Camera permission denied.")
                    return
                }
                guard let webView = self.bridge?.webView,
                      self.implementation.start(below: webView, planes: planes) else {
                    call.reject("Could not attach the AR view.")
                    return
                }
                call.resolve()
            }
        }
    }

    @objc func hitTest(_ call: CAPPluginCall) {
        guard let x = call.getDouble("x"), let y = call.getDouble("y") else {
            call.reject("x and y are required.")
            return
        }
        DispatchQueue.main.async {
            guard self.implementation.isRunning else {
                call.reject("Call start() first.")
                return
            }
            if let position = self.implementation.hitTest(x: x, y: y) {
                call.resolve(["position": position])
            } else {
                call.resolve(["position": NSNull()])
            }
        }
    }

    @objc func placeModel(_ call: CAPPluginCall) {
        guard let path = call.getString("url"),
              let position = call.getObject("position"),
              let x = (position["x"] as? NSNumber)?.floatValue,
              let y = (position["y"] as? NSNumber)?.floatValue,
              let z = (position["z"] as? NSNumber)?.floatValue else {
            call.reject("url and position are required.")
            return
        }
        let url = path.hasPrefix("file://")
            ? URL(string: path)
            : Bundle.main.resourceURL?.appendingPathComponent("public").appendingPathComponent(path)
        guard let modelURL = url else {
            call.reject("Invalid url.")
            return
        }
        DispatchQueue.main.async {
            guard self.implementation.isRunning else {
                call.reject("Call start() first.")
                return
            }
            do {
                try self.implementation.placeModel(url: modelURL, position: SIMD3<Float>(x, y, z))
                call.resolve()
            } catch {
                call.reject("Could not load the model: \(error.localizedDescription)")
            }
        }
    }

    @objc func stop(_ call: CAPPluginCall) {
        DispatchQueue.main.async {
            self.implementation.stop()
            call.resolve()
        }
    }
}
