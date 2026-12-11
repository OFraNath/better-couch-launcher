package app.couch.launcher

import android.content.Intent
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
import app.couch.launcher.domain.Screen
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

    /** Home pressed while the shell is already in front returns to the Home screen. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Same test Launcher3 uses: focused, and not merely brought forward from behind an app.
        val alreadyInFront = hasWindowFocus() && intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT == 0
        if (alreadyInFront && intent.hasCategory(Intent.CATEGORY_HOME)) vm.goTo(Screen.Home)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val action = ControllerKeys.actionFor(event.keyCode)
        if (action == ControllerAction.BACK) {
            // Every BACK-mapped button (not just the literal BACK key) goes through the
            // dispatcher, so a BackHandler set up inside an overlay - such as a slider that's
            // armed for editing - gets first refusal before this falls through to the shell's
            // own BACK handling (which closes the overlay).
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) onBackPressedDispatcher.onBackPressed()
            return true
        }
        if (action != null) {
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
