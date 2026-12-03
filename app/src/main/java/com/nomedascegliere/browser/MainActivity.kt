package com.nomedascegliere.browser

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import android.widget.Button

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

session.loadUri("resource://android/assets/index.html")
    }
}
