package app.couch.launcher

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import app.couch.launcher.domain.ControllerAction
import app.couch.launcher.domain.ControllerKeys
import app.couch.launcher.ui.CouchRoot

class MainActivity : ComponentActivity() {
    private val vm: CouchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        hideSystemBars()
        // A home screen never finishes on back; back walks the shell's own stack.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = vm.onAction(ControllerAction.BACK)
        })
        setContent { CouchRoot(vm) }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        vm.refresh()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val action = ControllerKeys.actionFor(event.keyCode)
        if (action != null && event.keyCode != KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) vm.onAction(action)
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun hideSystemBars() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
