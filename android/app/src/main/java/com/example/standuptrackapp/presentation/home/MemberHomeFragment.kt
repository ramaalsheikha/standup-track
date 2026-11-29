package com.example.standuptrackapp.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentMemberHomeBinding
import com.example.standuptrackapp.presentation.home.adapter.TeamOverviewAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@AndroidEntryPoint
class MemberHomeFragment : Fragment() {

    private var _binding: FragmentMemberHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var userPreferences: UserPreferences
    private val viewModel: MemberHomeViewModel by viewModels()
    private lateinit var teamOverviewAdapter: TeamOverviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMemberHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())
        setupTeamOverviewRecyclerView()
        setupListeners()
        observeViewModel()
        loadUserData()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshStats()
    }

    private fun setupTeamOverviewRecyclerView() {
        teamOverviewAdapter = TeamOverviewAdapter()
        binding.rvTeamOverview.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTeamOverview.adapter = teamOverviewAdapter
    }

    private fun setupListeners() {
        binding.btnSubmitReport.setOnClickListener {
            findNavController().navigate(R.id.nav_daily_standup_submission)
        }
        binding.tvViewReport.setOnClickListener {
            viewModel.recentReport.value?.let { report ->
                val bundle = Bundle().apply { putString(getString(R.string.report_id), report.id) }
                findNavController().navigate(R.id.nav_reports_details, bundle)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.streakData.observe(viewLifecycleOwner) { streak ->
            binding.tvStreakCount.text = getString(R.string.streak_goal_format, streak.currentDays, streak.goalDays)
            binding.progressStreak.progress = streak.percentage
            binding.tvStreakTitle.text = getString(R.string.streak_title_format, streak.currentDays)
            val remaining = streak.goalDays - streak.currentDays
            binding.tvStreakDesc.text = if (remaining > 0) {
                val dayWord = if (remaining == 1) getString(R.string.streak_day) else getString(R.string.streak_days)
                getString(R.string.streak_keep_going, remaining, dayWord)
            } else {
                getString(R.string.streak_goal_reached)
            }
        }

        viewModel.productiveHours.observe(viewLifecycleOwner) { hours ->
            binding.tvProductiveHours.text = String.format(getString(R.string._1f_s), hours, getString(R.string.hours_suffix))
        }

        viewModel.activityLevel.observe(viewLifecycleOwner) { level ->
            binding.tvActivityLevel.text = level
        }

        viewModel.recentReport.observe(viewLifecycleOwner) { report ->
            if (report != null) {
                binding.cardRecentUpdates.visibility = View.VISIBLE
                binding.tvRecentDate.text  = formatReportDate(report.reportDate)
                binding.tvRecentTime.text  = getString(R.string.submitted_at_format, formatSubmittedTime(report.submittedAt))
                val preview = if (report.whatDidIDo.length > 60) "${report.whatDidIDo.take(60)}…" else report.whatDidIDo
                binding.tvRecentDesc.text  = preview
                binding.tvRecentStatus.text = getString(R.string.status_submitted)
            } else {
                binding.cardRecentUpdates.visibility = View.GONE
            }
        }

        viewModel.teamOverview.observe(viewLifecycleOwner) { (users, myTeamLeadId) ->
            teamOverviewAdapter.myTeamLeadId = myTeamLeadId
            teamOverviewAdapter.submitList(users)
            binding.tvTeamOverviewBadge.text = "${users.size} members"
        }
    }

    private fun loadUserData() {
        lifecycleScope.launch {
            val userName = userPreferences.userName.first() ?: getString(R.string.placeholder_user)
            val orgName  = userPreferences.organizationName.first() ?: getString(R.string.placeholder_org)
            val userId   = userPreferences.userId.first() ?: ""
            binding.tvWelcome.text  = getString(R.string.hello_format, userName)
            binding.tvSubtitle.text = getString(R.string.today_format, getCurrentDate(), orgName)
            viewModel.loadTeamOverview(userId)
        }
    }

    private fun getCurrentDate(): String =
        SimpleDateFormat(getString(R.string.eeee_mmm_d), Locale.getDefault()).format(Date())

    private fun formatReportDate(dateString: String): String = try {
        java.time.LocalDate.parse(dateString)
            .format(DateTimeFormatter.ofPattern(getString(R.string.eeee_mmmm_d_yyyy)))
    } catch (e: Exception) { dateString }

    private fun formatSubmittedTime(isoDateTime: String): String = try {
        LocalDateTime.parse(isoDateTime).format(DateTimeFormatter.ofPattern(getString(R.string.h_mm_a)))
    } catch (e: Exception) { getString(R.string.loading) }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}