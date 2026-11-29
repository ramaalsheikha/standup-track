package com.example.standuptrackapp.presentation.reports

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentReportsTabContainerBinding
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Container fragment that shows TabLayout with My Reports and Team Reports
 * for Team Leads, or navigates directly for other roles
 */
@AndroidEntryPoint
class ReportsTabContainerFragment : Fragment() {

    private var _binding: FragmentReportsTabContainerBinding? = null
    private val binding get() = _binding!!

    private lateinit var userPreferences: UserPreferences
    private lateinit var adapter: ReportsViewPagerAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsTabContainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userPreferences = UserPreferences(requireContext())
        loadUserRoleAndSetup()
    }

    private fun loadUserRoleAndSetup() {
        lifecycleScope.launch {
            val userRole = userPreferences.userRole.first() ?: "TEAM_MEMBER"
            Log.d("ReportsTab", "User role: $userRole")

            when (userRole.uppercase()) {
                "OWNER" -> {
                    // Owner: Navigate directly to Team Reports
                    Log.d("ReportsTab", "Owner - navigating to Team Reports")
                    findNavController().navigate(R.id.nav_team_reports)
                }
                "TEAM_LEAD" -> {
                    //  FIXED: Team Lead - Show TabLayout (DON'T navigate away!)
                    Log.d("ReportsTab", "Team Lead - showing tabs")
                    setupTabLayout()
                }
                "TEAM_MEMBER", "TRAINEE" -> {
                    Log.d("ReportsTab", "Team Member - showing tabs")
                    setupTabLayout()
                }
                else -> {
                    // Default to My Reports
                    Log.d("ReportsTab", "Unknown role ($userRole) - navigating to My Reports")
                    findNavController().navigate(R.id.nav_my_reports)
                }
            }
        }
    }

    /**
     *  Setup TabLayout with ViewPager2 for Team Lead
     */
    private fun setupTabLayout() {
        Log.d("ReportsTab", "Setting up TabLayout")

        //  Show the tab layout
        binding.tabLayout.visibility = View.VISIBLE
        binding.viewPager.visibility = View.VISIBLE

        //  Create adapter
        adapter = ReportsViewPagerAdapter(this)
        binding.viewPager.adapter = adapter

        //  Connect TabLayout with ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 ->   getString(R.string.my_reports)
                1 ->   getString(R.string.team_reports)
                else -> ""
            }
        }.attach()

        Log.d("ReportsTab", "TabLayout setup complete")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}