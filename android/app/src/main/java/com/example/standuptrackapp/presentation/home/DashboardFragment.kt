package com.example.standuptrackapp.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentDashboardBinding
import com.example.standuptrackapp.domain.model.Role
import com.example.standuptrackapp.presentation.home.adapter.RecentActivityAdapter
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import javax.inject.Inject

@AndroidEntryPoint
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var userPreferences: UserPreferences
    private var currentRole: Role = Role.TEAM_MEMBER
    private lateinit var adapter: RecentActivityAdapter

    @Inject
    lateinit var resourceProvider: ResourceProvider

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())
        setupRecyclerView()
        setupListeners()
        loadUserInfo()
        observeViewModel()
        observeRecentActivity()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDashboard()
    }

    private fun setupListeners() {
        binding.btnViewAll.setOnClickListener {
            findNavController().navigate(R.id.nav_recent_activity)
        }
        binding.btnSubmitReport.setOnClickListener {
            findNavController().navigate(R.id.nav_daily_standup_submission)
        }
        binding.btnViewReports.setOnClickListener {
            val dest = if (currentRole == Role.TEAM_MEMBER) R.id.nav_my_reports else R.id.nav_team_reports
            findNavController().navigate(dest)
        }
    }

    private fun setupRecyclerView() {
        adapter = RecentActivityAdapter(resourceProvider)  // Pass resourceProvider here
        binding.rvRecentActivity.adapter = adapter
    }

    private fun loadUserInfo() {
        lifecycleScope.launch {
            val userName = userPreferences.userName.first() ?: resourceProvider.getString(R.string.user_placeholder)
            val orgName  = userPreferences.organizationName.first() ?: resourceProvider.getString(R.string.organisation_placeholder)
            val userRole = userPreferences.userRole.first() ?: resourceProvider.getString(R.string.role_team_member)

            currentRole = Role.fromString(userRole)
            binding.tvWelcome.text = resourceProvider.getString(R.string.welcome_back_format, userName)
            // Populate role pill and company chip (web hero-card style)
            binding.tvRole.text = userRole.uppercase()
            binding.tvCompany.text = orgName
            val completedCount = 0 // will be updated from stats
            binding.tvQuickSummary.text = "Your team's most important updates will appear here."
            updateUIForRole(orgName)
        }
    }

    private fun updateUIForRole(orgName: String) {
        binding.apply {
            when (currentRole) {
                Role.OWNER -> {
                    tvSubtitle.text = resourceProvider.getString(R.string.subtitle_owner_dashboard, orgName)
                    tvTotalUsersLabel.text = resourceProvider.getString(R.string.label_total_users)
                    clTeamLeads.visibility   = View.VISIBLE
                    clTotalUsers.visibility  = View.VISIBLE
                    btnSubmitReport.visibility = View.GONE
                }
                Role.TEAM_LEAD -> {
                    tvSubtitle.text = resourceProvider.getString(R.string.subtitle_team_lead_dashboard, orgName)
                    tvTotalUsersLabel.text = resourceProvider.getString(R.string.label_total_users)
                    clTeamLeads.visibility   = View.VISIBLE
                    clTotalUsers.visibility  = View.VISIBLE
                    btnSubmitReport.visibility = View.VISIBLE
                }
                Role.TEAM_MEMBER -> {
                    tvSubtitle.text = resourceProvider.getString(R.string.subtitle_dashboard, orgName)
                    clTeamLeads.visibility       = View.GONE
                    clTotalUsers.visibility      = View.GONE
                    llStatsRow1.visibility       = View.GONE
                    llStatsRow2.visibility       = View.GONE
                    cardRecentActivity.visibility = View.GONE
                    cardOrgInsights.visibility   = View.GONE
                    btnSubmitReport.visibility   = View.VISIBLE
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.statsState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    result.data?.let { displayStats(it) }
                }
                is Resource.Error -> {
                    showLoading(false)
                    Snackbar.make(binding.root, result.message ?: resourceProvider.getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayStats(stats: com.example.standuptrackapp.data.remote.dto.DashboardStatsResponse) {
        binding.apply {
            tvTotalUsersCount.text  = stats.totalUsers.toString()
            tvTotalUsersChange.text = resourceProvider.getString(R.string.users_added_this_week, stats.usersAddedThisWeek)
            tvTeamLeadsCount.text   = stats.teamLeads.toString()
            tvTeamLeadsChange.text  = resourceProvider.getString(R.string.team_leads_added_this_month, stats.teamLeadsAddedThisMonth)
            tvTraineesCount.text    = stats.trainees.toString()
            tvTraineesChange.text   = resourceProvider.getString(R.string.trainees_added_this_week, stats.traineesAddedThisWeek)

            val completionPercent = stats.reportCompletionRate.roundToInt()
            tvReportsTodayCount.text = "${stats.reportsToday}/${stats.totalUsers}"
            tvReportsCompletion.text = resourceProvider.getString(R.string.completion_percent, completionPercent)

            if (stats.reportComplianceRate != null) {
                tvDailyReportsAvg.text = "${stats.reportComplianceRate.roundToInt()}%"
            } else {
                tvDailyReportsAvg.text = String.format(resourceProvider.getString(R.string._1f), stats.avgDailyReports ?: 0.0)
            }

            // Team growth — derive colour from sign of value, not from backend string
            stats.teamGrowthPercentage?.let { growth ->
                val growthText = if (growth >= 0) "+${growth.roundToInt()}%" else "${growth.roundToInt()}%"
                tvTeamGrowth.text = growthText
                val colorRes = when {
                    growth > 0 -> R.color.green
                    growth < 0 -> R.color.error
                    else       -> R.color.dark_text
                }
                tvTeamGrowth.setTextColor(resources.getColor(colorRes, null))
            } ?: run {
                tvTeamGrowth.text = resourceProvider.getString(R.string._0)
                tvTeamGrowth.setTextColor(resources.getColor(R.color.dark_text, null))
            }

            stats.activeStreaks?.let { streaks ->
                stats.engagementRate?.let { engagement ->
                    tvActiveStreaks.text = resourceProvider.getString(R.string.users_with_streaks, streaks, stats.totalUsers, engagement.roundToInt())
                } ?: run { tvActiveStreaks.text = resourceProvider.getString(R.string.users_small, streaks) }
            } ?: run { tvActiveStreaks.text = resourceProvider.getString(R.string.stat_zero_users)}
        }
    }

    private fun observeRecentActivity() {
        viewModel.activityState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {}
                is Resource.Success -> {
                    result.data?.let { activities ->
                        if (activities.isEmpty()) {
                            binding.emptyState.visibility    = View.VISIBLE
                            binding.rvRecentActivity.visibility = View.GONE
                        } else {
                            binding.emptyState.visibility    = View.GONE
                            binding.rvRecentActivity.visibility = View.VISIBLE
                            val list = activities.map { activity ->
                                com.example.standuptrackapp.domain.model.RecentActivity(
                                    id = activity.id,
                                    title = activity.description,
                                    activityKey = activity.activityKey,
                                    timeAgo = activity.timeAgo,
                                    type = mapActivityType(activity.activityType)
                                )
                            }
                            adapter.submitList(list.take(1))
                        }
                    }
                }
                is Resource.Error -> {
                    Snackbar.make(binding.root, resourceProvider.getString(R.string.error_loading_data), Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun mapActivityType(type: String): com.example.standuptrackapp.domain.model.ActivityType {
        return when (type.uppercase()) {
            "TEAM_LEAD_ADDED" -> com.example.standuptrackapp.domain.model.ActivityType.TEAM_LEAD_ADDED
            "REPORT_SUBMITTED" -> com.example.standuptrackapp.domain.model.ActivityType.REPORT_SUBMITTED
            "ORGANIZATION_JOINED" -> com.example.standuptrackapp.domain.model.ActivityType.ORGANIZATION_JOINED
            "PROFILE_UPDATED" -> com.example.standuptrackapp.domain.model.ActivityType.PROFILE_UPDATED
            "TRAINEE_ADDED" -> com.example.standuptrackapp.domain.model.ActivityType.TRAINEE_ADDED
            "USER_ADDED" -> com.example.standuptrackapp.domain.model.ActivityType.USER_ADDED
            "USER_DELETED" -> com.example.standuptrackapp.domain.model.ActivityType.USER_DELETED
            "USER_ROLE_CHANGED" -> com.example.standuptrackapp.domain.model.ActivityType.USER_ROLE_CHANGED
            "REPORT_UPDATED" -> com.example.standuptrackapp.domain.model.ActivityType.REPORT_UPDATED
            else -> com.example.standuptrackapp.domain.model.ActivityType.PROFILE_UPDATED
        }
    }

    private fun showLoading(isLoading: Boolean) {
        val alpha = if (isLoading) 0.5f else 1f
        binding.cardTotalUsers.alpha    = alpha
        binding.cardTeamLeads.alpha     = alpha
        binding.cardTrainees.alpha      = alpha
        binding.cardReportsToday.alpha  = alpha
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}