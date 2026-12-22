package com.example.myactivitymonitor

import android.app.AlertDialog
import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import android.app.Activity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var summary: TextView
    private lateinit var list: LinearLayout
    private lateinit var blockerStatus: TextView
    private var range = Calendar.DAY_OF_MONTH

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        refresh()
    }

    override fun onResume() {
        super.onResume()
        updateBlockerStatus()
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 28)
            setBackgroundColor(0xFFF5F7FB.toInt())
        }
        scroll.fitsSystemWindows = true
        scroll.addView(root)
        setContentView(scroll)

        root.addView(TextView(this).apply {
            text = "My Activity Monitor"
            textSize = 25f
            setTextColor(0xFF14213D.toInt())
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Private, on-device app usage report"
            textSize = 14f
            setTextColor(0xFF596579.toInt())
            setPadding(0, 5, 0, 18)
        })

        val permission = Button(this).apply {
            text = "Enable Usage Access"
            setOnClickListener { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
        }
        root.addView(permission)

        val choices = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            val day = RadioButton(context).apply { text = "Today"; id = 1; isChecked = true }
            val week = RadioButton(context).apply { text = "7 days"; id = 2 }
            val month = RadioButton(context).apply { text = "30 days"; id = 3 }
            addView(day); addView(week); addView(month)
            setOnCheckedChangeListener { _, id ->
                range = when (id) {
                    2 -> Calendar.WEEK_OF_YEAR
                    3 -> Calendar.MONTH
                    else -> Calendar.DAY_OF_MONTH
                }
                refresh()
            }
        }
        root.addView(choices)

        summary = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF14213D.toInt())
            setPadding(0, 18, 0, 12)
        }
        root.addView(summary)
        root.addView(TextView(this).apply {
            text = "App usage"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF14213D.toInt())
            setPadding(0, 8, 0, 8)
        })
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list)
        root.addView(TextView(this).apply {
            text = "\nPrivacy & limitations\nOnly Android's app-usage statistics are read. This app does not record messages, keystrokes, screen contents, passwords, or private browsing data. Websites and individual Instagram Reels/YouTube videos are not exposed by Android's standard usage-access API. Data shown is processed on this device."
            textSize = 13f
            setTextColor(0xFF596579.toInt())
            setPadding(0, 12, 0, 8)
        })
        root.addView(Button(this).apply {
            text = "Refresh report"
            setOnClickListener { refresh() }
        })

        root.addView(TextView(this).apply {
            text = "Game & app blocking"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF14213D.toInt())
            setPadding(0, 24, 0, 8)
        })
        root.addView(TextView(this).apply {
            text = "Blocks any app marked as a \"game\" automatically, plus whatever you add below, by sending you to the home screen the moment it opens. For games played inside a browser, this can't target one site — set a filtering Private DNS (Settings > Network > Private DNS) on the phone instead, which blocks known gaming domains across any browser."
            textSize = 13f
            setTextColor(0xFF596579.toInt())
            setPadding(0, 0, 0, 12)
        })
        blockerStatus = TextView(this).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 10)
        }
        root.addView(blockerStatus)
        root.addView(Button(this).apply {
            text = "Enable Blocker Permission"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(CheckBox(this).apply {
            text = "Auto-block apps marked as games"
            isChecked = blockerPrefs().getBoolean(KEY_AUTO_GAMES, true)
            setPadding(0, 10, 0, 0)
            setOnCheckedChangeListener { _, checked ->
                blockerPrefs().edit().putBoolean(KEY_AUTO_GAMES, checked).apply()
            }
        })
        root.addView(Button(this).apply {
            text = "Manage Blocked Apps"
            setOnClickListener { showBlockListDialog() }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = 10
            layoutParams = params
        })
    }

    private fun blockerPrefs() = getSharedPreferences(PREFS_BLOCKER, Context.MODE_PRIVATE)

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expected = "$packageName/${GameBlockerService::class.java.name}"
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun updateBlockerStatus() {
        if (isAccessibilityServiceEnabled()) {
            blockerStatus.text = "Blocker is ON"
            blockerStatus.setTextColor(0xFF1E8E3E.toInt())
        } else {
            blockerStatus.text = "Blocker is OFF — tap Enable Blocker Permission, find Device Report, turn it on."
            blockerStatus.setTextColor(0xFFB3261E.toInt())
        }
    }

    private fun showBlockListDialog() {
        val pm = packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(launcherIntent, 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .distinctBy { it.first }
            .filter { it.first != packageName }
            .sortedBy { it.second.lowercase() }

        if (apps.isEmpty()) {
            Toast.makeText(this, "No apps found to list.", Toast.LENGTH_SHORT).show()
            return
        }

        val blocked = (blockerPrefs().getStringSet(KEY_BLOCKED, emptySet()) ?: emptySet()).toMutableSet()
        val labels = apps.map { it.second }.toTypedArray()
        val checked = apps.map { blocked.contains(it.first) }.toBooleanArray()

        AlertDialog.Builder(this)
            .setTitle("Select apps to block")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                val pkg = apps[which].first
                if (isChecked) blocked.add(pkg) else blocked.remove(pkg)
            }
            .setPositiveButton("Save") { _, _ ->
                blockerPrefs().edit().putStringSet(KEY_BLOCKED, blocked).apply()
                Toast.makeText(this, "Block list saved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun refresh() {
        list.removeAllViews()
        if (!hasUsageAccess()) {
            summary.text = "Usage access permission is required to show reports."
            list.addView(TextView(this).apply {
                text = "Tap “Enable Usage Access”, find My Activity Monitor, and allow usage access. Return here and tap Refresh report."
                textSize = 15f
                setTextColor(0xFF354052.toInt())
                setPadding(0, 8, 0, 8)
            })
            return
        }

        val end = System.currentTimeMillis()
        val startCal = Calendar.getInstance().apply {
            when (range) {
                Calendar.WEEK_OF_YEAR -> add(Calendar.DAY_OF_YEAR, -7)
                Calendar.MONTH -> add(Calendar.DAY_OF_YEAR, -30)
                else -> {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
            }
        }
        val start = startCal.timeInMillis
        val manager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val stats: List<UsageStats> = manager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, start, end
        ) ?: emptyList()

        val totals = stats.groupBy { it.packageName }
            .mapValues { entry -> entry.value.sumOf { it.totalTimeInForeground } }
            .filter { it.value > 0L && it.key != packageName }
            .toList()
            .sortedByDescending { it.second }

        val totalMs = totals.sumOf { it.second }
        summary.text = "Total recorded app time: ${formatDuration(totalMs)}\n${totals.size} apps with recorded activity"

        if (totals.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "No usage data found for this period. Check Usage Access and try again."
                textSize = 15f
                setTextColor(0xFF354052.toInt())
            })
        }

        totals.forEachIndexed { index, item ->
            val packageName = item.first
            val duration = item.second
            val appName = try {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
            } catch (e: Exception) { packageName }

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 13, 16, 13)
                setBackgroundColor(0xFFFFFFFF.toInt())
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, 10)
                layoutParams = params
            }
            card.addView(TextView(this).apply {
                text = "${index + 1}. $appName"
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(0xFF14213D.toInt())
            })
            card.addView(TextView(this).apply {
                text = "${formatDuration(duration)}  •  $packageName"
                textSize = 12f
                setTextColor(0xFF657187.toInt())
                setPadding(0, 4, 0, 0)
            })
            list.addView(card)
        }
    }

    private fun formatDuration(ms: Long): String {
        val minutes = ms / 60000
        val hours = minutes / 60
        val remaining = minutes % 60
        return if (hours > 0) "${hours}h ${remaining}m" else "${remaining}m"
    }

    companion object {
        const val PREFS_BLOCKER = "game_blocker_prefs"
        const val KEY_BLOCKED = "blocked_packages"
        const val KEY_AUTO_GAMES = "auto_block_games"
    }
}
