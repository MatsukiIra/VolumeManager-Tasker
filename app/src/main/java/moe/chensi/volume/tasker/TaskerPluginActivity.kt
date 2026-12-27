package moe.chensi.volume.tasker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.chensi.volume.ui.theme.VolumeManagerTheme

class TaskerPluginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isEdit = intent.action == "com.twofortyfouram.locale.intent.action.EDIT_SETTING"

        // Load existing config when editing
        val existingBundle = intent.getBundleExtra("com.twofortyfouram.locale.intent.extra.BUNDLE")
        val existingAction = existingBundle?.getString("action") ?: "increase"
        val existingPackage = existingBundle?.getString("package") ?: ""
        val existingLevel = existingBundle?.getString("level") ?: "8"

        setContent {
            VolumeManagerTheme {
                TaskerConfigScreen(
                    isEdit = isEdit,
                    initialAction = existingAction,
                    initialPackage = existingPackage,
                    initialLevel = existingLevel,
                    onConfirm = { action, packageName, level ->
                        val result = Intent().apply {
                            val bundle = Bundle().apply {
                                putString("action", action)
                                putString("package", packageName)
                                putString("level", level)
                                // Tell Tasker to replace %variables in these keys before firing
                                putString("net.dinglisch.android.tasker.extras.VARIABLE_REPLACE_KEYS", "level package")
                            }
                            putExtra("com.twofortyfouram.locale.intent.extra.BUNDLE", bundle)
                            putExtra("com.twofortyfouram.locale.intent.extra.BLURB", 
                                when (action) {
                                    "increase" -> "增加音量 ${packageName.ifEmpty { "媒体" }}"
                                    "decrease" -> "降低音量 ${packageName.ifEmpty { "媒体" }}"
                                    "popup" -> "弹出音量界面"
                                    "set" -> "设置音量 $level 级 ${packageName.ifEmpty { "媒体" }}"
                                    else -> action
                                }
                            )
                        }
                        setResult(Activity.RESULT_OK, result)
                        finish()
                    },
                    onCancel = {
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun TaskerConfigScreen(
    isEdit: Boolean,
    initialAction: String,
    initialPackage: String,
    initialLevel: String,
    onConfirm: (String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var action by remember { mutableStateOf(initialAction) }
    var packageName by remember { mutableStateOf(initialPackage) }
    var level by remember { mutableStateOf(initialLevel) }

    Column(Modifier.padding(16.dp)) {
        Text("Tasker 插件配置", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        Text("动作")
        Row {
            listOf("increase" to "增加", "decrease" to "降低", "popup" to "弹出界面", "set" to "设置等级").forEach { (key, label) ->
                FilterChip(
                    selected = action == key,
                    onClick = { action = key },
                    label = { Text(label) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = packageName,
            onValueChange = { packageName = it },
            label = { Text("包名 (空=系统媒体音量)") },
            modifier = Modifier.fillMaxWidth()
        )

        if (action == "set") {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = level,
                onValueChange = { level = it },
                label = { Text("音量等级 (0-15 或 Tasker 变量)") },
                placeholder = { Text("例如: 8 或 %volume") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onCancel) { Text("取消") }
            Button(onClick = { onConfirm(action, packageName, level) }) { Text("确定") }
        }
    }
}
