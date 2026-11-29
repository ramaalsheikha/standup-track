package com.example.standuptrackapp.presentation.reports

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.FragmentTeamReportsBinding
import com.example.standuptrackapp.presentation.reports.adapter.TeamReportsAdapter
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TeamReportsFragment : Fragment() {

    private var _binding: FragmentTeamReportsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TeamReportsViewModel by viewModels()
    private lateinit var adapter: TeamReportsAdapter

    @Inject
    lateinit var resourceProvider: ResourceProvider

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTeamReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupFilterChips()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshReports()
    }

    private fun setupRecyclerView() {
        adapter = TeamReportsAdapter(resourceProvider) { report ->
            val bundle = Bundle().apply {
                putString(resourceProvider.getString(R.string.report_id), report.id)
                putString(resourceProvider.getString(R.string.report_source), "TEAM_REPORTS")
            }
            findNavController().navigate(R.id.nav_reports_details, bundle)
        }
        binding.rvUsersManagement.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@TeamReportsFragment.adapter
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { text ->
            viewModel.searchReports(text.toString())
        }
    }

    private fun setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chipToday -> ReportFilter.TODAY
                R.id.chipWeek -> ReportFilter.WEEK
                R.id.chipMonth -> ReportFilter.MONTH
                else -> ReportFilter.ALL
            }
            viewModel.applyFilter(filter)
        }
    }

    private fun observeViewModel() {
        viewModel.reportsState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    Log.d("TeamReports", "Loading reports...")
                    showLoading(true)
                }
                is Resource.Success -> {
                    Log.d("TeamReports", "Loaded ${result.data?.size ?: 0} reports")
                    showLoading(false)
                }
                is Resource.Error -> {
                    Log.e("TeamReports", "Error: ${result.message}")
                    showLoading(false)
                    Snackbar.make(binding.root, result.message ?: resourceProvider.getString(R.string.failed_to_load_reports), Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.filteredReports.observe(viewLifecycleOwner) { reports ->
            adapter.submitList(reports)
            if (reports.isEmpty()) {
                binding.rvUsersManagement.visibility = View.GONE
                binding.tvEmptyState.visibility = View.VISIBLE
            } else {
                binding.rvUsersManagement.visibility = View.VISIBLE
                binding.tvEmptyState.visibility = View.GONE
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.etSearch.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}