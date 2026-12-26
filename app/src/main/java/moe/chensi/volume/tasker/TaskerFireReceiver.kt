package moe.chensi.volume.tasker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import moe.chensi.volume.MyApplication
import moe.chensi.volume.PopupActivity

class TaskerFireReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bundle = intent.getBundleExtra("com.twofortyfouram.locale.intent.extra.BUNDLE")
            ?: return

        val action = bundle.getString("action") ?: return
        val packageName = bundle.getString("package") ?: ""
        val level = bundle.getInt("level", 50)

        val application = context.applicationContext as? MyApplication ?: return
        val manager = application.manager

        when (action) {
            "increase" -> manager.adjustAppVolume(packageName.ifEmpty { null }, 0.1f)
            "decrease" -> manager.adjustAppVolume(packageName.ifEmpty { null }, -0.1f)
            "set" -> manager.setAppVolume(packageName.ifEmpty { null }, level / 100f)
            "popup" -> {
                val popupIntent = Intent(context, PopupActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                context.startActivity(popupIntent)
            }
        }
    }
}
