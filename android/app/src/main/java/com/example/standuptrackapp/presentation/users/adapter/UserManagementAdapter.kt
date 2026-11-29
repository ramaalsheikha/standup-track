package com.example.standuptrackapp.presentation.users.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.UserResponse
import com.example.standuptrackapp.databinding.ItemUserBinding
import com.example.standuptrackapp.domain.model.Role

class UserManagementAdapter(
    private val onUserClick: (UserResponse) -> Unit
) : ListAdapter<UserResponse, UserManagementAdapter.UserViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding, onUserClick)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class UserViewHolder(
        private val binding: ItemUserBinding,
        private val onUserClick: (UserResponse) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: UserResponse) {
            binding.tvAvatar.text    = user.name.firstOrNull()?.uppercase() ?: "?"
            binding.tvUserName.text  = user.name
            binding.tvUserEmail.text = user.email
            binding.tvUserRoleBadge.text = Role.fromString(user.role).displayName(itemView.context)

            // "Added by" info: prefer addedByName, fall back to createdByName
            val addedByName = user.addedByName ?: user.createdByName
            if (!addedByName.isNullOrBlank()) {
                binding.tvAddedBy.visibility = View.VISIBLE
                binding.tvAddedBy.text = itemView.context.getString(
                    R.string.added_by_format, addedByName
                )
            } else {
                binding.tvAddedBy.visibility = View.GONE
            }

            binding.root.setOnClickListener { onUserClick(user) }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<UserResponse>() {
        override fun areItemsTheSame(oldItem: UserResponse, newItem: UserResponse) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: UserResponse, newItem: UserResponse) =
            oldItem == newItem
    }
}
