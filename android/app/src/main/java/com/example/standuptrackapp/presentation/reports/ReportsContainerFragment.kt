package com.example.standuptrackapp.presentation.reports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentReportsContainerBinding
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Container fragment that handles role-based navigation for Reports tab
 *
 * Behavior:
 * - OWNER: Shows Team Reports directly (all organization reports)
 * - TEAM_LEAD: Shows selection dialog (My Reports or Team Reports)
 * - TRAINEE/TEAM_MEMBER: Shows My Reports directly (only their own reports)
 */
@AndroidEntryPoint
class ReportsContainerFragment : Fragment() {

    private var _binding: FragmentReportsContainerBinding? = null
    private val binding get() = _binding!!

    private lateinit var userPreferences: UserPreferences

    @Inject
    lateinit var resourceProvider: ResourceProvider

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsContainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userPreferences = UserPreferences(requireContext())
        loadUserRoleAndNavigate()
    }

    /**
     * Load user role and navigate based on role
     */
    private fun loadUserRoleAndNavigate() {
        lifecycleScope.launch {
            val userRole = userPreferences.userRole.first() ?: "TEAM_MEMBER"

            when (userRole.uppercase()) {
                "OWNER" -> {
                    // OWNER: Navigate directly to Team Reports (shows all reports)
                    findNavController().navigate(R.id.nav_team_reports)
                }

                "TEAM_LEAD" -> {
                    // TEAM_LEAD: Navigate directly to Team Reports (all org reports, same as OWNER)
                    findNavController().navigate(R.id.nav_team_reports)
                }

                "TEAM_MEMBER", "TRAINEE" -> {
                    // TRAINEE/TEAM_MEMBER: Navigate directly to My Reports
                    findNavController().navigate(R.id.nav_my_reports)
                }

                else -> {
                    // Default to My Reports for unknown roles
                    findNavController().navigate(R.id.nav_my_reports)
                }
            }
        }
    }

    /**
     * Show selection dialog for TEAM_LEAD using DialogFragment with commit pattern
     */
    private fun showReportSelectionDialog() {
        val dialog = ReportSelectionDialogFragment()
        childFragmentManager.commit {
            add(dialog, getString(R.string.reportselectiondialog))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}