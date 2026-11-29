package com.example.standuptrackapp.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.FragmentRecentActivityBinding
import com.example.standuptrackapp.domain.model.ActivityType
import com.example.standuptrackapp.domain.model.RecentActivity
import com.example.standuptrackapp.presentation.home.adapter.RecentActivityAdapter
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RecentActivityFragment : Fragment() {

    private var _binding: FragmentRecentActivityBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RecentActivityAdapter
    private val viewModel: RecentActivityViewModel by viewModels()

    @Inject
    lateinit var resourceProvider: ResourceProvider

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecentActivityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = RecentActivityAdapter(resourceProvider)
        binding.rvRecentActivity.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
    }

    private fun observeViewModel() {
        viewModel.activityState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    result.data?.let { activities ->
                        if (activities.isEmpty()) {
                            binding.emptyState.visibility = View.VISIBLE
                            binding.rvRecentActivity.visibility = View.GONE
                        } else {
                            binding.emptyState.visibility = View.GONE
                            binding.rvRecentActivity.visibility = View.VISIBLE
                            val list = activities.map { activity ->
                                RecentActivity(
                                    id = activity.id,
                                    title = activity.description,
                                    activityKey = activity.activityKey,
                                    timeAgo = activity.timeAgo,
                                    type = mapActivityType(activity.activityType)
                                )
                            }
                            adapter.submitList(list)
                        }
                    }
                }
                is Resource.Error -> {
                    showLoading(false)
                    Snackbar.make(
                        binding.root,
                        result.message ?: resourceProvider.getString(R.string.err_loading),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun mapActivityType(type: String): ActivityType {
        return when (type.uppercase()) {
            "TEAM_LEAD_ADDED"     -> ActivityType.TEAM_LEAD_ADDED
            "REPORT_SUBMITTED"    -> ActivityType.REPORT_SUBMITTED
            "ORGANIZATION_JOINED" -> ActivityType.ORGANIZATION_JOINED
            "PROFILE_UPDATED"     -> ActivityType.PROFILE_UPDATED
            "TRAINEE_ADDED"       -> ActivityType.TRAINEE_ADDED
            "USER_ADDED"          -> ActivityType.USER_ADDED
            "USER_DELETED"        -> ActivityType.USER_DELETED
            "USER_ROLE_CHANGED"   -> ActivityType.USER_ROLE_CHANGED
            "REPORT_UPDATED"      -> ActivityType.REPORT_UPDATED
            else                  -> ActivityType.PROFILE_UPDATED
        }
    }

    private fun showLoading(isLoading: Boolean) {
        // Add a ProgressBar in the layout if needed; no-op here keeps existing behaviour
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}