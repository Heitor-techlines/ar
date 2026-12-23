package com.worldlines.ar

import android.graphics.Color
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import com.getcapacitor.JSObject
import com.google.ar.core.Config
import com.google.ar.core.Plane
import com.google.ar.core.Pose
import com.google.ar.core.TrackingState
import io.github.sceneview.SceneView
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.node.ModelNode
import java.io.File

/** All methods must be called on the main thread. */
class AR(
    private val activity: AppCompatActivity,
    private val webView: WebView,
    private val onPlane: (JSObject) -> Unit
) {
    private var view: ARSceneView? = null
    private val seenPlanes = HashSet<Plane>()

    fun start(planes: String, done: (String?) -> Unit) {
        val parent = webView.parent as? ViewGroup ?: return done("Could not attach the AR view.")
        var pending: ((String?) -> Unit)? = done
        fun finish(error: String?) {
            pending?.invoke(error)
            pending = null
        }

        val sceneView = ARSceneView(
            context = activity,
            sharedActivity = activity,
            sharedLifecycle = activity.lifecycle,
            sessionConfiguration = { _, config ->
                // ARCore's HDR estimate left models black on a real phone, so the lights stay fixed.
                config.lightEstimationMode = Config.LightEstimationMode.DISABLED
                config.planeFindingMode = when (planes) {
                    "vertical" -> Config.PlaneFindingMode.VERTICAL
                    "both" -> Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
                    else -> Config.PlaneFindingMode.HORIZONTAL
                }
            },
            onSessionCreated = { finish(null) },
            onSessionFailed = { finish(it.message ?: it.javaClass.simpleName) },
            onSessionUpdated = { _, frame ->
                for (plane in frame.getUpdatedTrackables(Plane::class.java)) {
                    if (plane.trackingState == TrackingState.TRACKING && plane.subsumedBy == null && seenPlanes.add(plane)) {
                        onPlane(describe(plane))
                    }
                }
            }
        )
        // The AR view has no ambient light of its own; without it, faces turned from the main light are black.
        sceneView.indirectLight = SceneView.createEnvironment(sceneView.environmentLoader).indirectLight
        view = sceneView
        webView.setBackgroundColor(Color.TRANSPARENT)
        parent.addView(
            sceneView,
            0,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
    }

    /** x and y are CSS pixels. */
    fun hitTest(x: Float, y: Float): JSObject? {
        val density = activity.resources.displayMetrics.density
        val frame = view?.frame ?: return null
        val hit = frame.hitTest(x * density, y * density).firstOrNull {
            val trackable = it.trackable
            trackable is Plane && trackable.isPoseInPolygon(it.hitPose)
        } ?: return null
        return vector(hit.hitPose)
    }

    fun placeModel(url: String, x: Float, y: Float, z: Float) {
        val sceneView = view ?: return
        val session = sceneView.session ?: throw IllegalStateException("AR session is not ready.")
        val instance = if (url.startsWith("file://")) {
            sceneView.modelLoader.createModelInstance(File(requireNotNull(Uri.parse(url).path)))
        } else {
            sceneView.modelLoader.createModelInstance("public/$url")
        }
        val anchorNode = AnchorNode(sceneView.engine, session.createAnchor(Pose.makeTranslation(x, y, z)))
        anchorNode.addChildNode(ModelNode(modelInstance = instance))
        sceneView.addChildNode(anchorNode)
    }

    fun stop() {
        val sceneView = view ?: return
        view = null
        seenPlanes.clear()
        (sceneView.parent as? ViewGroup)?.removeView(sceneView)
        sceneView.destroy()
        webView.setBackgroundColor(Color.WHITE)
    }

    private fun describe(plane: Plane): JSObject = JSObject()
        .put("id", Integer.toHexString(plane.hashCode()))
        .put("alignment", if (plane.type == Plane.Type.VERTICAL) "vertical" else "horizontal")
        .put("width", plane.extentX.toDouble())
        .put("height", plane.extentZ.toDouble())
        .put("position", vector(plane.centerPose))

    private fun vector(pose: Pose): JSObject = JSObject()
        .put("x", pose.tx().toDouble())
        .put("y", pose.ty().toDouble())
        .put("z", pose.tz().toDouble())
}
