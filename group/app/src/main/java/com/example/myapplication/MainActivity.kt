package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.webkit.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {

    private lateinit var appWebView: WebView
    private val userRepository = UserRepository()

    // Лаунчер для запроса разрешения
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(this, "Нужно разрешение на камеру", Toast.LENGTH_SHORT).show()
        }
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            sendImageToWebView(bitmap)
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, it)
                sendImageToWebView(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeWebView()
        setContentView(appWebView)
    }

    private fun initializeWebView() {
        appWebView = WebView(this).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            }
            
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    checkUserStatus()
                }
            }
            
            // Важно для видео и камеры!
            webChromeClient = WebChromeClient()
            
            addJavascriptInterface(WebAppInterface(), "Android")
            loadUrl("file:///android_asset/index.html")
        }
    }

    private fun checkUserStatus() {
        val email = userRepository.getCurrentUserEmail()
        if (email != null) {
            appWebView.evaluateJavascript("onAuthSuccess('$email')", null)
        } else {
            appWebView.evaluateJavascript("showAuth()", null)
        }
    }

    private fun sendImageToWebView(bitmap: Bitmap) {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        val base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        appWebView.post {
            appWebView.evaluateJavascript("setPhoto('$base64Image')", null)
        }
    }

    inner class WebAppInterface {
        @JavascriptInterface
        fun login(e: String, p: String) = userRepository.login(e, p) { s, err ->
            runOnUiThread { if (s) checkUserStatus() else appWebView.evaluateJavascript("handleError('$err')", null) }
        }

        @JavascriptInterface
        fun register(e: String, p: String) = userRepository.register(e, p) { s, err ->
            runOnUiThread { if (s) checkUserStatus() else appWebView.evaluateJavascript("handleError('$err')", null) }
        }

        @JavascriptInterface
        fun logout() {
            FirebaseAuth.getInstance().signOut()
            runOnUiThread { checkUserStatus() }
        }

        @JavascriptInterface
        fun openCamera() {
            if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                cameraLauncher.launch(null)
            } else {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        @JavascriptInterface
        fun openGallery() = galleryLauncher.launch("image/*")
    }
}