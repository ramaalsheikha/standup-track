// ── SplashOneFragment.kt ──────────────────────────────────────────────────────
package com.example.standuptrackapp.presentation.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.OnboardingPreferences
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentSplashOneBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SplashOneFragment : Fragment() {
    private var _binding: FragmentSplashOneBinding? = null
    private val binding get() = _binding!!
    @Inject
    lateinit var onboardingPreferences: OnboardingPreferences

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSplashOneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (onboardingPreferences.isOnboardingCompleted()) {
            lifecycleScope.launch {
                delay(1800) // Prevent splash flash by keeping it visible briefly
                val prefs = UserPreferences(requireContext())
                val isLoggedIn = !prefs.authToken.first().isNullOrEmpty()
                if (isLoggedIn) {
                    val role = prefs.userRole.first().orEmpty()
                    if (role == "TEAM_MEMBER") {
                        findNavController().navigate(R.id.nav_member_home)
                    } else {
                        findNavController().navigate(R.id.nav_dashboard)
                    }
                } else {
                    findNavController().navigate(R.id.nav_login)
                }
            }
            return
        }
        binding.btnNext.setOnClickListener  { findNavController().navigate(R.id.nav_splash_two) }
        binding.btnSkip.setOnClickListener  { findNavController().navigate(R.id.nav_notification) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}