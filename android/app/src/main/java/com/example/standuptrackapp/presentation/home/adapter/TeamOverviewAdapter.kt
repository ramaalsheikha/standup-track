package com.example.standuptrackapp.presentation.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.UserResponse

class TeamOverviewAdapter : ListAdapter<UserResponse, TeamOverviewAdapter.ViewHolder>(DIFF) {

    var myTeamLeadId: String? = null

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<UserResponse>() {
            override fun areItemsTheSame(a: UserResponse, b: UserResponse) = a.id == b.id
            override fun areContentsTheSame(a: UserResponse, b: UserResponse) = a == b
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvUserName)
        val tvEmail: TextView = view.findViewById(R.id.tvUserEmail)
        val tvRoleBadge: TextView = view.findViewById(R.id.tvRoleBadge)
        val tvMyLeadBadge: TextView = view.findViewById(R.id.tvMyLeadBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_team_overview, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = getItem(position)
        holder.tvName.text = user.name
        holder.tvEmail.text = user.email

        val roleLabel: String
        val bgRes: Int
        val textColorRes: Int
        when (user.role.uppercase()) {
            "OWNER" -> {
                roleLabel = "Owner"
                bgRes = R.drawable.bg_badge_owner
                textColorRes = R.color.badge_owner_text
            }
            "TEAM_LEAD" -> {
                roleLabel = "Team Lead"
                bgRes = R.drawable.bg_badge_team_lead
                textColorRes = R.color.badge_team_lead_text
            }
            else -> {
                roleLabel = "Team Member"
                bgRes = R.drawable.bg_badge_trainee
                textColorRes = R.color.badge_member_text
            }
        }
        holder.tvRoleBadge.text = roleLabel
        holder.tvRoleBadge.setBackgroundResource(bgRes)
        holder.tvRoleBadge.setTextColor(holder.itemView.context.getColor(textColorRes))

        holder.tvMyLeadBadge.visibility =
            if (myTeamLeadId != null && user.id == myTeamLeadId) View.VISIBLE else View.GONE
    }
}
