package com.example.taskmate

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private val taskFragment = TaskFragment()
    private val focusStatsFragment = FocusStatsFragment()
    private val accountFragment = AccountFragment()
    private var activeFragment: Fragment = taskFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPrefs = getSharedPreferences("TaskMatePrefs", MODE_PRIVATE)
        if (!sharedPrefs.getBoolean("isLoggedIn", false)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, accountFragment, "ACCOUNT")
                .hide(accountFragment)
                .add(R.id.fragmentContainer, focusStatsFragment, "FOCUS")
                .hide(focusStatsFragment)
                .add(R.id.fragmentContainer, taskFragment, "TASKS")
                .commit()
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_tasks -> {
                    switchFragment(taskFragment)
                    true
                }
                R.id.nav_focus -> {
                    switchFragment(focusStatsFragment)
                    true
                }
                R.id.nav_account -> {
                    switchFragment(accountFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun switchFragment(target: Fragment) {
        if (activeFragment != target) {
            supportFragmentManager.beginTransaction()
                .hide(activeFragment)
                .show(target)
                .commit()
            activeFragment = target

            when (target) {
                is TaskFragment -> target.loadTasks()
                is FocusStatsFragment -> target.loadStats()
                is AccountFragment -> target.loadAccountStats()
            }
        }
    }
}
