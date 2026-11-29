package com.example.standuptrackapp.presentation.home.adapter

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.ItemRecentActivityBinding
import com.example.standuptrackapp.databinding.FragmentRecentActivityBinding
import com.example.standuptrackapp.domain.model.ActivityType
import com.example.standuptrackapp.domain.model.RecentActivity
import com.example.standuptrackapp.utils.ResourceProvider

class RecentActivityViewHolder(
    private val binding: ItemRecentActivityBinding,
    private val resourceProvider: ResourceProvider
) : RecyclerView.ViewHolder(binding.root) {

    private fun resolveActivityTitle(
        key: String?,
        description: String,
        context: Context
    ): String {
        if (description.isNotBlank()) return description
        return when (key) {
            "activity_team_lead_added" -> context.getString(R.string.activity_team_lead_added)
            "activity_report_submitted" -> context.getString(R.string.activity_report_submitted)
            "activity_org_joined" -> context.getString(R.string.activity_org_joined)
            "activity_profile_updated" -> context.getString(R.string.activity_profile_updated)
            "activity_trainee_added" -> context.getString(R.string.activity_trainee_added)
            "activity_user_added" -> context.getString(R.string.activity_user_added)
            "activity_user_deleted" -> context.getString(R.string.activity_user_deleted)
            "activity_role_changed" -> context.getString(R.string.activity_role_changed)
            "activity_report_updated" -> context.getString(R.string.activity_report_updated)
            else -> description
        }
    }

    fun bind(activity: RecentActivity) {
        binding.apply {
            tvActivityTitle.text = resolveActivityTitle(activity.activityKey, activity.title, itemView.context)
            tvActivityTime.text = activity.timeAgo

            // Set icon and background color based on activity type
            when (activity.type) {
                ActivityType.TEAM_LEAD_ADDED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_user_plus)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.REPORT_SUBMITTED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_file)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.ORGANIZATION_JOINED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_building)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.PROFILE_UPDATED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_edit)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.USER_ADDED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_building_2)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.TRAINEE_ADDED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_user_check)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.USER_DELETED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_delete)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.USER_ROLE_CHANGED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_edit)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
                ActivityType.REPORT_UPDATED -> {
                    ivActivityIcon.setImageResource(R.drawable.ic_file)
                    iconBackground.setBackgroundResource(R.drawable.bg_avatar_circle)
                    ivActivityIcon.setColorFilter(
                        ContextCompat.getColor(binding.root.context, R.color.white)
                    )
                }
            }
        }
    }
}