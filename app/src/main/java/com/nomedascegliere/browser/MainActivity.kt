package com.nomedascegliere.browser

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
        // (Il pulsante download lo aggiungeremo dopo)

        // 2. Inizializziamo il motore e la prima scheda
        var session = GeckoSession()
                // SENSORE PER LA BARRA DEGLI INDIRIZZI
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                session: GeckoSession,
                url: String?,
                perms: MutableList<String>,
                hasUserGesture: Boolean
            ) {
                // Se c'è un nuovo indirizzo, aggiornalo nella barra in alto
                if (url != null) {
                    runOnUiThread {
                        urlBar.setText(url)
                    }
                }
            }
        }
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                session : GeckoSession,
                perms: Mutable<String>,
                hasUserGesture: Boolean
                ) {
                if(url  != null() {
                    run0nUiThread {
                        urlBar.setText(url)
                    }
                }
            }
        }
        if (runtime == null) {
            runtime = GeckoRuntime.create(this)
        }
        session.open(runtime!!)
        view.setSession(session)

        // 3. Logica del pulsante "Vai"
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

        // 4. Logica Indietro e Avanti
        btnBack.setOnClickListener { session.goBack() }
        btnForward.setOnClickListener { session.goForward() }

        // 5. Logica Nuova Scheda (Tabs)
        btnTabs.setOnClickListener {
            session = GeckoSession()
            session.open(runtime!!)
            view.setSession(session)
            session.loadUri("resource://android/assets/index.html")
        }

        // 6. Logica Impostazioni (AlertDialog)
        btnSettings.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Impostazioni")
            builder.setMessage("Vuoi abilitare o disabilitare i JavaScript per questa scheda?")
            
            builder.setPositiveButton("Attiva JS") { dialog, _ ->
                // Sintassi corretta per Kotlin: usa la proprietà, non il metodo
                session.settings.allowJavascript = true 
                dialog.dismiss()
            }
            
            builder.setNegativeButton("Disattiva JS") { dialog, _ ->
                session.settings.allowJavascript = false
                dialog.dismiss()
            }
            
            builder.show()
        }

        // 7. Carica la homepage all'avvio
        session.loadUri("resource://android/assets/index.html")
    }
}
