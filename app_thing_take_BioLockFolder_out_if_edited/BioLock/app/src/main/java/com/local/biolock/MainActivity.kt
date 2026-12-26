package com.local.biolock

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("biolock_prefs", Context.MODE_PRIVATE)
        val lockedApps = prefs.getStringSet("locked_apps", emptySet())?.toMutableSet() ?: mutableSetOf()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val btnAdmin = Button(this).apply {
            text = "1. Enable Screen-Lock Permission"
            setOnClickListener {
                val compName = ComponentName(this@MainActivity, AdminReceiver::class.java)
                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName)
                    putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Allows immediate screen lock on failed fingerprint.")
                }
                startActivity(intent)
            }
        }

        val btnAccess = Button(this).apply {
            text = "2. Enable App-Watch Service"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val scrollView = ScrollView(this)
        val listLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        val pm = packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val apps = pm.queryIntentActivities(mainIntent, 0)
            .map { it.activityInfo.packageName }
            .distinct()
            .filter { it != packageName }
            .sortedBy { pm.getApplicationLabel(pm.getApplicationInfo(it, 0)).toString().lowercase() }

        for (pkg in apps) {
            val label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
            val cb = CheckBox(this).apply {
                text = label
                isChecked = lockedApps.contains(pkg)
                textSize = 16f
                setPadding(12, 24, 12, 24)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) lockedApps.add(pkg) else lockedApps.remove(pkg)
                    prefs.edit().putStringSet("locked_apps", lockedApps.toSet()).apply()
                }
            }
            listLayout.addView(cb)
        }

        scrollView.addView(listLayout)
        rootLayout.addView(btnAdmin)
        rootLayout.addView(btnAccess)
        rootLayout.addView(scrollView)
        setContentView(rootLayout)
    }
}
