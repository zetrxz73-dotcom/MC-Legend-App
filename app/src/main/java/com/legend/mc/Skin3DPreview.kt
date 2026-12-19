package com.legend.mc

import android.content.Context
import android.graphics.Bitmap
import android.opengl.Matrix
import android.view.Choreographer
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.Surface
import android.view.SurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.filament.Box
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.Filament
import com.google.android.filament.IndexBuffer
import com.google.android.filament.Material
import com.google.android.filament.RenderableManager
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
import com.google.android.filament.Texture
import com.google.android.filament.TextureSampler
import com.google.android.filament.TransformManager
import com.google.android.filament.VertexBuffer
import com.google.android.filament.Viewport
import com.google.android.filament.View as FilamentView
import com.google.android.filament.android.TextureHelper
import com.google.android.filament.android.UiHelper
import java.nio.ByteBuffer
import java.nio.ByteOrder

@Composable
internal fun Skin3DPreview(
    bitmap: Bitmap,
    modifier: Modifier = Modifier,
    slimArms: Boolean = false
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            FilamentSkinSurfaceView(context, bitmap, slimArms)
        },
        update = { view ->
            view.updateSkin(bitmap)
        },
        onRelease = { view ->
            view.release()
        }
    )
}

private class FilamentSkinSurfaceView(
    private val context: Context,
    initialBitmap: Bitmap,
    private val slimArms: Boolean
) : SurfaceView(context),
    UiHelper.RendererCallback,
    Choreographer.FrameCallback {

    companion object {
        init {
            Filament.init()
        }
    }

    private lateinit var engine: Engine
    private lateinit var renderer: com.google.android.filament.Renderer
    private lateinit var scene: Scene
    private lateinit var filamentView: FilamentView
    private lateinit var camera: Camera
    private lateinit var transformManager: TransformManager

    private var cameraEntity = 0
    private var rootEntity = 0
    private var rootTransform = 0

    private var engineCreated = false
    private var rendererCreated = false
    private var sceneCreated = false
    private var viewCreated = false
    private var cameraEntityCreated = false
    private var rootEntityCreated = false
    private var uiHelperAttachAttempted = false

    private val uiHelper =
        UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)

    private val choreographer = Choreographer.getInstance()

    private var swapChain: SwapChain? = null
    private var material: Material? = null
    private var materialInstance:
        com.google.android.filament.MaterialInstance? = null
    private var skinTexture: Texture? = null

    private val vertexBuffers = mutableListOf<VertexBuffer>()
    private val indexBuffers = mutableListOf<IndexBuffer>()
    private val characterEntities = mutableListOf<Int>()
    private val entityPartNames = mutableMapOf<Int, String>()

    private data class CuboidInfo(
        val partName: String,
        val centerX: Float,
        val centerY: Float,
        val centerZ: Float,
        val halfWidth: Float,
        val halfHeight: Float,
        val halfDepth: Float,
        val faces: Array<FloatArray>,
        val uvFaces: Array<FloatArray>
    )

    private val cuboidInfos = mutableListOf<CuboidInfo>()

    private val sceneEntities = mutableSetOf<Int>()

    private val rotationMatrix = FloatArray(16)
    private var rotationY = 0f
    private val pickHandler = Handler(Looper.getMainLooper())
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()

    private var touchDownX = 0f
    private var touchDownY = 0f
    private var touchMoved = false
    private var selectedPartName: String? = null

    private var lastTouchX = 0f
    private var released = false

    init {
        android.util.Log.d("Skin3DPreview", "Initializing Filament")
        try {
            engine = Engine.create()
            engineCreated = true

            renderer = engine.createRenderer()
            rendererCreated = true

            scene = engine.createScene()
            sceneCreated = true

            filamentView = engine.createView()
            viewCreated = true

            cameraEntity = EntityManager.get().create()
            cameraEntityCreated = true

            camera = engine.createCamera(cameraEntity)

            transformManager = engine.transformManager

            rootEntity = EntityManager.get().create()
            rootEntityCreated = true

            transformManager.create(rootEntity)
            rootTransform = transformManager.getInstance(rootEntity)

            filamentView.camera = camera
            filamentView.scene = scene

            // Include transparent outer skin layers in picking.
            filamentView.setTransparentPickingEnabled(true)

            loadSkinMaterial(initialBitmap)
            createCharacter()
            android.util.Log.d("Skin3DPreview", "Character created")

            uiHelper.setRenderCallback(this)
            uiHelperAttachAttempted = true
            uiHelper.attachTo(this)
        } catch (error: Throwable) {
            android.util.Log.e("Skin3DPreview", "Filament initialization failed", error)
            releaseFilament()
            throw error
        }
    }

    private fun loadSkinMaterial(bitmap: Bitmap) {
        android.util.Log.d("Skin3DPreview", "Loading skin material")
        val bytes = context.assets.open(
            "filament/skin.filamat"
        ).use { it.readBytes() }

        val materialBuffer = ByteBuffer
            .allocateDirect(bytes.size)
            .order(ByteOrder.nativeOrder())

        materialBuffer.put(bytes)
        materialBuffer.flip()

        val createdMaterial = Material.Builder()
            .payload(materialBuffer, bytes.size)
            .build(engine)
        material = createdMaterial

        val createdTexture = Texture.Builder()
            .width(bitmap.width)
            .height(bitmap.height)
            .levels(1)
            .sampler(Texture.Sampler.SAMPLER_2D)
            .format(Texture.InternalFormat.SRGB8_A8)
            .build(engine)
        skinTexture = createdTexture

        val safeBitmap = bitmap.copy(
            Bitmap.Config.ARGB_8888,
            false
        ) ?: error("تعذر نسخ صورة الجلد")

        try {
            TextureHelper.setBitmap(
                engine,
                createdTexture,
                0,
                safeBitmap,
                pickHandler
            ) {
                safeBitmap.recycle()
            }
        } catch (error: Exception) {
            safeBitmap.recycle()
            throw error
        }

        val createdInstance = createdMaterial.createInstance()
        materialInstance = createdInstance
        createdInstance.setParameter(
            "skinTexture",
            createdTexture,
            TextureSampler(
                TextureSampler.MinFilter.NEAREST,
                TextureSampler.MagFilter.NEAREST,
                TextureSampler.WrapMode.CLAMP_TO_EDGE
            )
        )
        android.util.Log.d("Skin3DPreview", "Skin material and texture loaded")
    }

    private fun createCharacter() {
        // Head: 64x64 skin UV origin (0, 0).
        createCuboid(
            partName = "head",
            width = 0.8f, height = 0.8f, depth = 0.8f,
            x = 0f, y = 2.2f, z = 0f,
            uvX = 0, uvY = 0
        )

        // Outer head layer (Hat): slightly enlarged geometry.
        createCuboid(
            partName = "hat",
            width = 0.86f, height = 0.86f, depth = 0.86f,
            x = 0f, y = 2.2f, z = 0f,
            uvX = 32, uvY = 0,
            uvWidthPixels = 8,
            uvHeightPixels = 8,
            uvDepthPixels = 8
        )

        // Body: UV origin (16, 16).
        createCuboid(
            partName = "body",
            width = 0.8f, height = 1.2f, depth = 0.4f,
            x = 0f, y = 1.2f, z = 0f,
            uvX = 16, uvY = 16
        )

        // Outer body layer (Jacket).
        createCuboid(
            partName = "jacket",
            width = 0.86f, height = 1.26f, depth = 0.46f,
            x = 0f, y = 1.2f, z = 0f,
            uvX = 16, uvY = 32,
            uvWidthPixels = 8,
            uvHeightPixels = 12,
            uvDepthPixels = 4
        )

        val armWidth = if (slimArms) 0.3f else 0.4f
        val armOffset = if (slimArms) 0.55f else 0.6f

        // Character's right arm.
        createCuboid(
            partName = "right_arm",
            width = armWidth, height = 1.2f, depth = 0.4f,
            x = -armOffset, y = 1.2f, z = 0f,
            uvX = 40, uvY = 16
        )

        // Character's left arm.
        createCuboid(
            partName = "left_arm",
            width = armWidth, height = 1.2f, depth = 0.4f,
            x = armOffset, y = 1.2f, z = 0f,
            uvX = 32, uvY = 48
        )

        // Outer right sleeve.
        createCuboid(
            partName = "right_sleeve",
            width = armWidth + 0.06f,
            height = 1.26f,
            depth = 0.46f,
            x = -armOffset, y = 1.2f, z = 0f,
            uvX = 40, uvY = 32,
            uvWidthPixels = if (slimArms) 3 else 4,
            uvHeightPixels = 12,
            uvDepthPixels = 4
        )

        // Outer left sleeve.
        createCuboid(
            partName = "left_sleeve",
            width = armWidth + 0.06f,
            height = 1.26f,
            depth = 0.46f,
            x = armOffset, y = 1.2f, z = 0f,
            uvX = 48, uvY = 48,
            uvWidthPixels = if (slimArms) 3 else 4,
            uvHeightPixels = 12,
            uvDepthPixels = 4
        )

        // Character's right leg.
        createCuboid(
            partName = "right_leg",
            width = 0.4f, height = 1.2f, depth = 0.4f,
            x = -0.2f, y = 0f, z = 0f,
            uvX = 0, uvY = 16
        )

        // Character's left leg.
        createCuboid(
            partName = "left_leg",
            width = 0.4f, height = 1.2f, depth = 0.4f,
            x = 0.2f, y = 0f, z = 0f,
            uvX = 16, uvY = 48
        )

        // Outer right pants layer.
        createCuboid(
            partName = "right_pants",
            width = 0.46f, height = 1.26f, depth = 0.46f,
            x = -0.2f, y = 0f, z = 0f,
            uvX = 0, uvY = 32,
            uvWidthPixels = 4,
            uvHeightPixels = 12,
            uvDepthPixels = 4
        )

        // Outer left pants layer.
        createCuboid(
            partName = "left_pants",
            width = 0.46f, height = 1.26f, depth = 0.46f,
            x = 0.2f, y = 0f, z = 0f,
            uvX = 0, uvY = 48,
            uvWidthPixels = 4,
            uvHeightPixels = 12,
            uvDepthPixels = 4
        )
    }

    private fun createCuboid(
        partName: String,
        width: Float,
        height: Float,
        depth: Float,
        x: Float,
        y: Float,
        z: Float,
        uvX: Int,
        uvY: Int,
        uvWidthPixels: Int = (width * 10f).toInt(),
        uvHeightPixels: Int = (height * 10f).toInt(),
        uvDepthPixels: Int = (depth * 10f).toInt()
    ) {
        val hx = width / 2f
        val hy = height / 2f
        val hz = depth / 2f

        // Each face has four vertices.
        // UV coordinates are temporary full-texture coordinates.
        val faces = arrayOf(
            floatArrayOf(
                -hx, -hy, hz,
                 hx, -hy, hz,
                 hx,  hy, hz,
                -hx,  hy, hz
            ),
            floatArrayOf(
                 hx, -hy, -hz,
                -hx, -hy, -hz,
                -hx,  hy, -hz,
                 hx,  hy, -hz
            ),
            floatArrayOf(
                 hx, -hy, hz,
                 hx, -hy, -hz,
                 hx,  hy, -hz,
                 hx,  hy, hz
            ),
            floatArrayOf(
                -hx, -hy, -hz,
                -hx, -hy, hz,
                -hx,  hy, hz,
                -hx,  hy, -hz
            ),
            floatArrayOf(
                -hx, hy, hz,
                 hx, hy, hz,
                 hx, hy, -hz,
                -hx, hy, -hz
            ),
            floatArrayOf(
                -hx, -hy, -hz,
                 hx, -hy, -hz,
                 hx, -hy, hz,
                -hx, -hy, hz
            )
        )

        val pixelWidth = uvWidthPixels
        val pixelHeight = uvHeightPixels
        val pixelDepth = uvDepthPixels

        fun u(pixel: Int) = pixel / 64f
        fun v(pixel: Int) = 1f - pixel / 64f

        val frontX = uvX + pixelDepth
        val frontY = uvY + pixelDepth
        val backX = uvX + pixelDepth * 2 + pixelWidth
        val sideLeftX = uvX
        val sideRightX = uvX + pixelDepth + pixelWidth
        val topX = uvX + pixelDepth
        val bottomX = uvX + pixelDepth + pixelWidth


        val uvFaces = arrayOf(
            floatArrayOf(
                u(frontX), v(frontY + pixelHeight),
                u(frontX + pixelWidth), v(frontY + pixelHeight),
                u(frontX + pixelWidth), v(frontY),
                u(frontX), v(frontY)
            ),
            floatArrayOf(
                u(backX + pixelWidth), v(frontY + pixelHeight),
                u(backX), v(frontY + pixelHeight),
                u(backX), v(frontY),
                u(backX + pixelWidth), v(frontY)
            ),
            floatArrayOf(
                u(sideRightX + pixelDepth), v(frontY + pixelHeight),
                u(sideRightX), v(frontY + pixelHeight),
                u(sideRightX), v(frontY),
                u(sideRightX + pixelDepth), v(frontY)
            ),
            floatArrayOf(
                u(sideLeftX + pixelDepth), v(frontY + pixelHeight),
                u(sideLeftX), v(frontY + pixelHeight),
                u(sideLeftX), v(frontY),
                u(sideLeftX + pixelDepth), v(frontY)
            ),
            floatArrayOf(
                u(topX), v(uvY + pixelDepth),
                u(topX + pixelWidth), v(uvY + pixelDepth),
                u(topX + pixelWidth), v(uvY),
                u(topX), v(uvY)
            ),
            floatArrayOf(
                u(bottomX), v(uvY),
                u(bottomX + pixelWidth), v(uvY),
                u(bottomX + pixelWidth), v(uvY + pixelDepth),
                u(bottomX), v(uvY + pixelDepth)
            )
        )

        cuboidInfos.add(
            CuboidInfo(
                partName = partName,
                centerX = x,
                centerY = y,
                centerZ = z,
                halfWidth = hx,
                halfHeight = hy,
                halfDepth = hz,
                faces = faces,
                uvFaces = uvFaces
            )
        )

        val vertexData = ByteBuffer
            .allocateDirect(24 * 20)
            .order(ByteOrder.nativeOrder())

        for (faceIndex in faces.indices) {
            val face = faces[faceIndex]
            val faceUv = uvFaces[faceIndex]

            for (i in 0 until 4) {
                vertexData.putFloat(face[i * 3])
                vertexData.putFloat(face[i * 3 + 1])
                vertexData.putFloat(face[i * 3 + 2])
                vertexData.putFloat(faceUv[i * 2])
                vertexData.putFloat(faceUv[i * 2 + 1])
            }
        }
        vertexData.flip()

        val indices = ByteBuffer
            .allocateDirect(36 * 2)
            .order(ByteOrder.nativeOrder())

        for (face in 0 until 6) {
            val base = face * 4
            indices.putShort(base.toShort())
            indices.putShort((base + 1).toShort())
            indices.putShort((base + 2).toShort())
            indices.putShort(base.toShort())
            indices.putShort((base + 2).toShort())
            indices.putShort((base + 3).toShort())
        }
        indices.flip()

        val vertexBuffer = VertexBuffer.Builder()
            .bufferCount(1)
            .vertexCount(24)
            .attribute(
                VertexBuffer.VertexAttribute.POSITION,
                0,
                VertexBuffer.AttributeType.FLOAT3,
                0,
                20
            )
            .attribute(
                VertexBuffer.VertexAttribute.UV0,
                0,
                VertexBuffer.AttributeType.FLOAT2,
                12,
                20
            )
            .build(engine)

        vertexBuffers.add(vertexBuffer)
        vertexBuffer.setBufferAt(engine, 0, vertexData)

        val indexBuffer = IndexBuffer.Builder()
            .indexCount(36)
            .bufferType(IndexBuffer.Builder.IndexType.USHORT)
            .build(engine)

        indexBuffers.add(indexBuffer)
        indexBuffer.setBuffer(engine, indices)

        val entity = EntityManager.get().create()
        entityPartNames[entity] = partName
        characterEntities.add(entity)

        val localTransform = FloatArray(16)
        Matrix.setIdentityM(localTransform, 0)
        Matrix.translateM(localTransform, 0, x, y, z)

        transformManager.create(
            entity,
            rootTransform,
            localTransform
        )

        RenderableManager.Builder(1)
            .boundingBox(
                Box(
                    0f, 0f, 0f,
                    hx, hy, hz
                )
            )
            .culling(false)
            .geometry(
                0,
                RenderableManager.PrimitiveType.TRIANGLES,
                vertexBuffer,
                indexBuffer
            )
            .material(0, materialInstance!!)
            .build(engine, entity)

        scene.addEntity(entity)
        sceneEntities.add(entity)
    }

    fun updateSkin(bitmap: Bitmap) {
        if (released) return
        val texture = skinTexture ?: return

        val safeBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false) ?: return

        try {
            TextureHelper.setBitmap(
                engine,
                texture,
                0,
                safeBitmap,
                pickHandler
            ) {
                safeBitmap.recycle()
            }
        } catch (error: Exception) {
            safeBitmap.recycle()
            throw error
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (released) return true

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                touchDownX = event.x
                touchDownY = event.y
                touchMoved = false
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - touchDownX
                val dy = event.y - touchDownY

                if (!touchMoved &&
                    dx * dx + dy * dy > touchSlop * touchSlop
                ) {
                    touchMoved = true
                }

                if (touchMoved) {
                    val delta = event.x - lastTouchX
                    rotationY += delta * 0.6f

                    Matrix.setRotateM(
                        rotationMatrix, 0, rotationY, 0f, 1f, 0f
                    )
                    transformManager.setTransform(rootTransform, rotationMatrix)
                }

                lastTouchX = event.x
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!touchMoved) {
                    pickPart(event.x, event.y)
                }
                performClick()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                touchMoved = false
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun pickPart(touchX: Float, touchY: Float) {
        if (released || width <= 0 || height <= 0) return

        val x = touchX.toInt().coerceIn(0, width - 1)
        val y = (height - 1 - touchY.toInt()).coerceIn(0, height - 1)

        filamentView.pick(
            x,
            y,
            pickHandler,
            FilamentView.OnPickCallback { result ->
                if (!released) {
                    selectedPartName = entityPartNames[result.renderable]
                    android.util.Log.d(
                        "Skin3DPreview",
                        "Selected part: ${selectedPartName ?: "none"}"
                    )
                }
            }
        )
    }


    override fun doFrame(frameTimeNanos: Long) {
        if (released) return

        try {
            val chain = swapChain
            if (uiHelper.isReadyToRender && chain != null) {
                if (renderer.beginFrame(chain, frameTimeNanos)) {
                    try {
                        renderer.render(filamentView)
                    } finally {
                        renderer.endFrame()
                    }
                }
            }
        } catch (error: Throwable) {
            android.util.Log.e(
                "Skin3DPreview",
                "Filament rendering failed",
                error
            )
            releaseFilament()
            return
        }

        if (!released) {
            choreographer.postFrameCallback(this)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!released) {
            choreographer.removeFrameCallback(this)
            choreographer.postFrameCallback(this)
        }
    }

    override fun onDetachedFromWindow() {
        choreographer.removeFrameCallback(this)
        super.onDetachedFromWindow()
    }

    internal fun release() {
        releaseFilament()
    }

    override fun onNativeWindowChanged(surface: Surface) {
        if (released) return
        android.util.Log.d("Skin3DPreview", "Native surface changed")

        swapChain?.let { engine.destroySwapChain(it) }
        swapChain = null

        swapChain = engine.createSwapChain(
            surface,
            uiHelper.swapChainFlags
        )
        android.util.Log.d("Skin3DPreview", "SwapChain created")
    }

    override fun onDetachedFromSurface() {
        swapChain?.let {
            engine.destroySwapChain(it)
            engine.flushAndWait()
        }
        swapChain = null
    }

    override fun onResized(width: Int, height: Int) {
        if (released || width <= 0 || height <= 0) return
        android.util.Log.d("Skin3DPreview", "Surface resized: ${width}x${height}")

        val aspect = width.toDouble() / height.toDouble()

        camera.setProjection(
            45.0,
            aspect,
            0.1,
            50.0,
            Camera.Fov.VERTICAL
        )

        camera.lookAt(
            0.0, 1.25, 5.0,
            0.0, 1.0, 0.0,
            0.0, 1.0, 0.0
        )

        filamentView.viewport = Viewport(
            0,
            0,
            width,
            height
        )
    }

    private fun releaseFilament() {
        if (released) return
        released = true
        android.util.Log.d("Skin3DPreview", "Releasing Filament resources")

        var cleanupFailure: Throwable? = null

        fun cleanup(action: () -> Unit) {
            try {
                action()
            } catch (error: Throwable) {
                val previous = cleanupFailure
                if (previous == null) {
                    cleanupFailure = error
                } else if (previous !== error) {
                    previous.addSuppressed(error)
                }
            }
        }

        cleanup {
            choreographer.removeFrameCallback(this)
        }

        if (uiHelperAttachAttempted) {
            cleanup {
                uiHelper.detach()
            }
            uiHelperAttachAttempted = false
        }

        if (engineCreated) {
            swapChain?.let { chain ->
                cleanup {
                    engine.destroySwapChain(chain)
                }
            }
        }
        swapChain = null

        characterEntities.toList().forEach { entity ->
            if (sceneEntities.remove(entity)) {
                cleanup {
                    scene.removeEntity(entity)
                }
            }

            if (engineCreated) {
                cleanup {
                    engine.destroyEntity(entity)
                }
            }

            cleanup {
                EntityManager.get().destroy(entity)
            }
        }
        characterEntities.clear()
        entityPartNames.clear()
        sceneEntities.clear()

        if (rootEntityCreated) {
            if (engineCreated) {
                cleanup {
                    engine.destroyEntity(rootEntity)
                }
            }
            cleanup {
                EntityManager.get().destroy(rootEntity)
            }
            rootEntityCreated = false
        }

        if (cameraEntityCreated) {
            if (engineCreated) {
                cleanup {
                    engine.destroyCameraComponent(cameraEntity)
                }
            }
            cleanup {
                EntityManager.get().destroy(cameraEntity)
            }
            cameraEntityCreated = false
        }

        if (engineCreated) {
            vertexBuffers.toList().forEach { buffer ->
                cleanup {
                    engine.destroyVertexBuffer(buffer)
                }
            }
            vertexBuffers.clear()

            indexBuffers.toList().forEach { buffer ->
                cleanup {
                    engine.destroyIndexBuffer(buffer)
                }
            }
            indexBuffers.clear()

            materialInstance?.let { instance ->
                cleanup {
                    engine.destroyMaterialInstance(instance)
                }
            }
            materialInstance = null

            skinTexture?.let { texture ->
                cleanup {
                    engine.destroyTexture(texture)
                }
            }
            skinTexture = null

            material?.let { value ->
                cleanup {
                    engine.destroyMaterial(value)
                }
            }
            material = null

            if (rendererCreated) {
                cleanup {
                    engine.destroyRenderer(renderer)
                }
                rendererCreated = false
            }

            if (viewCreated) {
                cleanup {
                    engine.destroyView(filamentView)
                }
                viewCreated = false
            }

            if (sceneCreated) {
                cleanup {
                    engine.destroyScene(scene)
                }
                sceneCreated = false
            }

            cleanup {
                engine.destroy()
            }
            engineCreated = false
        }

        cleanupFailure?.let { error ->
            android.util.Log.e(
                "Skin3DPreview",
                "Some Filament resources could not be released",
                error
            )
        }
    }
}
