package com.nomedascegliere.browser

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.WebResponse

class MainActivity : AppCompatActivity() {

    companion object {
        private var runtime: GeckoRuntime? = null
    }

    // Stato dei pulsanti Indietro/Avanti, aggiornato dal NavigationDelegate
    private var canGoBack = false
    private var canGoForward = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Elementi dell'interfaccia
        val view = findViewById<GeckoView>(R.id.geckoview)
        val urlBar = findViewById<EditText>(R.id.url_bar)
        val goButton = findViewById<Button>(R.id.go_button)
        val btnBack = findViewById<Button>(R.id.btn_back)
        val btnForward = findViewById<Button>(R.id.btn_forward)
        val btnTabs = findViewById<Button>(R.id.btn_tabs)
        val btnDownload = findViewById<Button>(R.id.btn_download)
        val btnSettings = findViewById<Button>(R.id.btn_settings)

        // 2. Funzione che imposta i "sensori" su una sessione
        fun setupSession(s: GeckoSession) {
            canGoBack = false
            canGoForward = false

            s.navigationDelegate = object : GeckoSession.NavigationDelegate {
                override fun onLocationChange(
                    session: GeckoSession,
                    url: String?,
                    perms: List<GeckoSession.PermissionDelegate.ContentPermission>,
                    hasUserGesture: Boolean
                ) {
                    if (url != null) {
                        runOnUiThread {
                            when {
                                url.endsWith("index.html") -> urlBar.setText("Home")
                                url.endsWith("gioco.html") -> urlBar.setText("Giochino")
                                url.startsWith("resource://") -> urlBar.setText("Pagina Locale")
                                else -> urlBar.setText(url)
                            }
                        }
                    }
                }

                override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                    this@MainActivity.canGoBack = canGoBack
                }

                override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                    this@MainActivity.canGoForward = canGoForward
                }
            }

            s.contentDelegate = object : GeckoSession.ContentDelegate {
                override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
                    val request = DownloadManager.Request(Uri.parse(response.uri))
                    request.setNotificationVisibility(
                        DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                    )
                    request.setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS,
                        "download_browser"
                    )
                    val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                    manager.enqueue(request)
                }
            }
        }

        // 3. Sessione iniziale
        var session = GeckoSession()
        setupSession(session)
        if (runtime == null) {
            runtime = GeckoRuntime.create(this)
        }
        session.open(runtime!!)
        view.setSession(session)

        // 4. Pulsante "Vai"
        goButton.setOnClickListener {
            var input = urlBar.text.toString().trim()
            if (!input.startsWith("http://") && !input.startsWith("https://")) {
                input = if (input.contains(" ")) {
                    "https://www.google.com/search?q=" + input.replace(" ", "+")
                } else {
                    "https://$input"
                }
            }
            session.loadUri(input)
        }

        // 5. Indietro / Avanti
        btnBack.setOnClickListener {
            if (canGoBack) session.goBack()
        }
        btnForward.setOnClickListener {
            if (canGoForward) session.goForward()
        }

        // 6. Nuova scheda
        btnTabs.setOnClickListener {
            session = GeckoSession()
            setupSession(session)
            session.open(runtime!!)
            view.setSession(session)
            session.loadUri("resource://android/assets/index.html")
        }

        // 7. Download: apre la schermata dei download di Android
        btnDownload.setOnClickListener {
            startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
        }

        // 8. Impostazioni JavaScript
        btnSettings.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Impostazioni")
            builder.setMessage("Vuoi abilitare o disabilitare i JavaScript per questa scheda?")
            builder.setPositiveButton("Attiva JS") { dialog, _ ->
                session.settings.allowJavascript = true
                dialog.dismiss()
            }
            builder.setNegativeButton("Disattiva JS") { dialog, _ ->
                session.settings.allowJavascript = false
                dialog.dismiss()
            }
            builder.show()
        }

        // 9. Homepage all'avvio
        session.loadUri("resource://android/assets/index.html")
    }
}
