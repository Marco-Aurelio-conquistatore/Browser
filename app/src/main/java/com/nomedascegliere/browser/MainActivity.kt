package com.nomedascegliere.browser

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import android.widget.Button
import android.app.AlertDialog

class MainActivity : AppCompatActivity() {

    companion object {
        private var runtime: GeckoRuntime? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val view = findViewById<GeckoView>(R.id.geckoview)
        var session = GeckoSession()

        if (runtime == null) {
            runtime = GeckoRuntime.create(this)
        }
        session.open(runtime!!)
        view.setSession(session)


val BtnBack = findViewById<Button>(R.id.btn_back)
val BtnForward = findViewById<Button>(R.id.btn_forward)

btnTabs.setOnClickListener {
    session = GeckoSession()
    session.open(runtime!!)
    view.setSession(session)
    session.loadUri("resource://android/assets/index.html")
}

btnSettings.setOnClickListener {
    val builder = AlertDialog.Builder(this)
    builder.setTitle("Impostazioni")
    builder.setMessage("Vuoi abilitare o disabilitare i JavaScript per questa sessione?")
    
    builder.setPositiveButton("Attiva JS") { dialog, _ ->
        session.settings.setJavaScriptEnabled(true)
        dialog.dismiss()
    }

    builder.setNegativeButton("Disattiva JS") { dialog, _ ->
        session.settings.setJavaScriptEnabled(false)
        dialog.dismiss()
    }
    
    builder.show()
}
session.loadUri("resource://android/assets/index.html")
    }
}
