package com.nomedascegliere.browser

import android.app.DownloadManager
import android.net.Uri
import android.os.Environment
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : AppCompatActivity() {

    companion object {
        private var runtime: GeckoRuntime? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Colleghiamo tutti gli elementi dell'interfaccia
        val view = findViewById<GeckoView>(R.id.geckoview)
        val urlBar = findViewById<EditText>(R.id.url_bar)
        val goButton = findViewById<Button>(R.id.go_button)
        
        val btnBack = findViewById<Button>(R.id.btn_back)
        val btnForward = findViewById<Button>(R.id.btn_forward)
        val btnTabs = findViewById<Button>(R.id.btn_tabs)
        val btnSettings = findViewById<Button>(R.id.btn_settings)

        // 2. Inizializziamo il motore e la prima scheda
        var session = GeckoSession()
        if (runtime == null) {
            runtime = GeckoRuntime.create(this)
        }
        session.open(runtime!!)
        view.setSession(session)

        // 3. SENSORE PER LA BARRA (Scheda iniziale)
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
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
        }
                // SENSORE PER I DOWNLOAD
        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onExternalResponse(session: GeckoSession, response: GeckoSession.WebResponse) {
                // Se GeckoView incontra un file che non può mostrare, usa DownloadManager
                val request = DownloadManager.Request(Uri.parse(response.uri))
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "download_browser")
                
                val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                manager.enqueue(request)
            }
        }
        
        // 4. Logica del pulsante "Vai"
        goButton.setOnClickListener {
            var input = urlBar.text.toString().trim()
            if (!input.startsWith("http://") && !input.startsWith("https://")) {
                if (input.contains(" ")) {
                    input = "https://www.google.com/search?q=" + input.replace(" ", "+")
                } else {
                    input = "https://$input"
                }
            }
            session.loadUri(input)
        }

                // 5. Logica Indietro e Avanti (con controllo di sicurezza)
        btnBack.setOnClickListener { 
            if (session.canGoBack()) {
                session.goBack() 
            }
        }
        
        btnForward.setOnClickListener { 
            if (session.canGoForward()) {
                session.goForward() 
            }
        }

        // 6. Logica Nuova Scheda (Tabs)
        btnTabs.setOnClickListener {
            session = GeckoSession()
            session.open(runtime!!)
            view.setSession(session)
            session.loadUri("resource://android/assets/index.html")
            
            // Riapplica il sensore anche alla nuova scheda!
            session.navigationDelegate = object : GeckoSession.NavigationDelegate {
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
            }
        }

        // 7. Logica Impostazioni (AlertDialog)
        btnSettings.setOnClickListener {
            // Uso this@MainActivity per evitare errori di Context
            val builder = AlertDialog.Builder(this@MainActivity)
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

        // 8. Carica la homepage all'avvio
        session.loadUri("resource://android/assets/index.html")
    }
}
