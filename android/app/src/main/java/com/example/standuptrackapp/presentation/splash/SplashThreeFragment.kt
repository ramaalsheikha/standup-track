package com.example.standuptrackapp.presentation.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.OnboardingPreferences
import com.example.standuptrackapp.databinding.FragmentSplashThreeBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashThreeFragment : Fragment() {
    private var _binding: FragmentSplashThreeBinding? = null
    private val binding get() = _binding!!
    @Inject
    lateinit var onboardingPreferences: OnboardingPreferences

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSplashThreeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnBack.setOnClickListener       { findNavController().navigate(R.id.nav_splash_two) }
        binding.btnGetStarted.setOnClickListener {
            onboardingPreferences.markOnboardingCompleted()
            findNavController().navigate(R.id.nav_notification)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}