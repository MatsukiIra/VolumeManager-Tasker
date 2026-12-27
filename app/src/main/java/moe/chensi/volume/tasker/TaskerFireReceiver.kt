package moe.chensi.volume.tasker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import moe.chensi.volume.MyApplication
import moe.chensi.volume.PopupActivity

class TaskerFireReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bundle = intent.getBundleExtra("com.twofortyfouram.locale.intent.extra.BUNDLE")
            ?: intent.extras

        val action = bundle?.getString("action") ?: return
        val packageName = bundle.getString("package") ?: ""
        val levelStr = bundle.getString("level") ?: "8"
        val level = levelStr.toIntOrNull() ?: 8

        val application = context.applicationContext as? MyApplication ?: return
        val manager = application.manager

        val mainHandler = Handler(Looper.getMainLooper())
        val showToast = application.toastEnabled.value

        when (action) {
            "increase" -> {
                val result = manager.adjustVolumeBySteps(packageName.ifEmpty { null }, 1)
                if (showToast) {
                    val msg = if (result.startsWith("app:")) "已增加应用音量 1 级" else "已增加媒体音量 1 级"
                    mainHandler.post {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "decrease" -> {
                val result = manager.adjustVolumeBySteps(packageName.ifEmpty { null }, -1)
                if (showToast) {
                    val msg = if (result.startsWith("app:")) "已降低应用音量 1 级" else "已降低媒体音量 1 级"
                    mainHandler.post {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "set" -> {
                val result = manager.setVolumeToLevel(packageName.ifEmpty { null }, level)
                if (showToast) {
                    val msg = if (result.startsWith("app:")) "已设置应用音量为 $level 级" else "已设置媒体音量为 $level 级"
                    mainHandler.post {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "popup" -> {
                val popupIntent = Intent(context, PopupActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                context.startActivity(popupIntent)
            }
        }
    }
}
