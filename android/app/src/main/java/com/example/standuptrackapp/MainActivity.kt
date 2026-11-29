package com.example.standuptrackapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import androidx.appcompat.app.AppCompatDelegate
import com.example.standuptrackapp.data.local.ThemePreferences
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.ActivityMainBinding
import com.example.standuptrackapp.presentation.base.BaseActivity   // ← NEW
import com.example.standuptrackapp.utils.NavigationManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : BaseActivity() {          // ← extends BaseActivity, not AppCompatActivity

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var userPreferences: UserPreferences

    private val fragmentsWithoutBottomNav = setOf(
        R.id.nav_splash_One,
        R.id.nav_splash_two,
        R.id.nav_splash_three,
        R.id.nav_notification,
        R.id.nav_login,
        R.id.nav_register,
        R.id.nav_forget_password_one,
        R.id.nav_forget_password_two,
        R.id.nav_forget_password_three,
        R.id.nav_success,
        R.id.nav_reports_details,
        R.id.nav_user_details,
        R.id.nav_daily_standup_submission,
        R.id.nav_recent_activity,
        R.id.nav_help_support
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        applyPersistedTheme()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userPreferences = UserPreferences(this)

        setupNavigation()
        requestNotificationPermissionIfNeeded()
        checkIfLoggedIn()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.fragment_container) as NavHostFragment
        navController = navHostFragment.navController

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNavigation.visibility =
                if (fragmentsWithoutBottomNav.contains(destination.id)) View.GONE else View.VISIBLE
        }
    }

    private fun checkIfLoggedIn() {
        lifecycleScope.launch {
            val authToken = userPreferences.authToken.first()
            if (!authToken.isNullOrEmpty()) {
                val roleString = userPreferences.userRole.first()
                if (roleString != null) {
                    val userRole = NavigationManager.roleFromString(roleString)
                    configureNavigationForRole(userRole)
                }
            }
        }
    }

    fun configureNavigationForRole(userRole: NavigationManager.UserRole) {
        NavigationManager.setupBottomNavigation(binding.bottomNavigation, userRole)
        binding.bottomNavigation.setupWithNavController(navController)

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    when (userRole) {
                        NavigationManager.UserRole.OWNER,
                        NavigationManager.UserRole.TEAM_LEAD ->
                            navController.navigate(R.id.nav_dashboard)
                        NavigationManager.UserRole.TEAM_MEMBER ->
                            navController.navigate(R.id.nav_member_home)
                    }
                    true
                }
                R.id.nav_users -> {
                    navController.navigate(R.id.nav_user_management); true
                }
                R.id.reportsTabContainerFragment -> {
                    navController.navigate(R.id.reportsTabContainerFragment)
                    true
                }
                R.id.nav_settings -> {
                    navController.navigate(R.id.nav_settings); true
                }
                else -> false
            }
        }
    }

    fun onLoginSuccess() {
        lifecycleScope.launch {
            val roleString = userPreferences.userRole.first()
            if (roleString != null) {
                val userRole = NavigationManager.roleFromString(roleString)
                configureNavigationForRole(userRole)
                when (userRole) {
                    NavigationManager.UserRole.OWNER,
                    NavigationManager.UserRole.TEAM_LEAD ->
                        navController.navigate(R.id.nav_dashboard)
                    NavigationManager.UserRole.TEAM_MEMBER ->
                        navController.navigate(R.id.nav_member_home)
                }
            }
        }
    }

    private fun applyPersistedTheme() {
        val themePrefs = ThemePreferences(applicationContext)
        when (themePrefs.getPersistedThemeSync()) {
            ThemePreferences.THEME_DARK ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            ThemePreferences.THEME_LIGHT ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            else ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
}