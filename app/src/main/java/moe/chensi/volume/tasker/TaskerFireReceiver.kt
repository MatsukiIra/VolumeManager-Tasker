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
        val level = bundle.getInt("level", 50)

        val application = context.applicationContext as? MyApplication ?: return
        val manager = application.manager

        val mainHandler = Handler(Looper.getMainLooper())

        when (action) {
            "increase" -> {
                manager.adjustAppVolume(packageName.ifEmpty { null }, 0.15f)
                mainHandler.post {
                    Toast.makeText(context, "已增加音量", Toast.LENGTH_SHORT).show()
                }
            }
            "decrease" -> {
                manager.adjustAppVolume(packageName.ifEmpty { null }, -0.15f)
                mainHandler.post {
                    Toast.makeText(context, "已降低音量", Toast.LENGTH_SHORT).show()
                }
            }
            "set" -> {
                manager.setAppVolume(packageName.ifEmpty { null }, level / 100f)
                mainHandler.post {
                    Toast.makeText(context, "已设置音量为 $level%", Toast.LENGTH_SHORT).show()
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
