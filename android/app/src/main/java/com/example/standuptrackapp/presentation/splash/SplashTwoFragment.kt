package com.example.standuptrackapp.presentation.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.FragmentSplashTwoBinding

class SplashTwoFragment : Fragment() {
    private var _binding: FragmentSplashTwoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSplashTwoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnNext.setOnClickListener { findNavController().navigate(R.id.nav_splash_three) }
        binding.btnBack.setOnClickListener { findNavController().navigate(R.id.nav_splash_One) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}