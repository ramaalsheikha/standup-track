package com.example.standuptrackapp.presentation.users

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.data.remote.dto.UserResponse
import com.example.standuptrackapp.databinding.FragmentUserDetailsBinding
import com.example.standuptrackapp.domain.model.Role
import com.example.standuptrackapp.utils.Resource
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@AndroidEntryPoint
class UserDetailsFragment : Fragment() {

    private var _binding: FragmentUserDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserDetailsViewModel by viewModels()
    private lateinit var userPreferences: UserPreferences

    // Localized display names — computed after context is available
    private val assignableRoles: List<String>
        get() = getAssignableRoleValues().map { it.displayName(requireContext()) }

    private var userId: String? = null
    private var callerUserId: String? = null
    private var originalRole: Role = Role.TEAM_MEMBER
    private var selectedRole: Role? = null
    private var callerRole: Role = Role.TEAM_MEMBER
    private var isEditInfoMode = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())

        userId         = arguments?.getString(getString(R.string.user_id))
        val userName   = arguments?.getString(getString(R.string.user_name))  ?: ""
        val userEmail  = arguments?.getString(getString(R.string.user_email)) ?: ""
        val bundleRole = arguments?.getString(getString(R.string.user_role))  ?: "TEAM_MEMBER"

        if (userId == null) {
            Snackbar.make(binding.root, getString(R.string.error_user_not_found), Snackbar.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return
        }

        showBundleData(userName, userEmail, bundleRole)

        lifecycleScope.launch {
            val roleStr = userPreferences.userRole.first() ?: "TEAM_MEMBER"
            callerUserId = userPreferences.userId.first()
            callerRole = Role.fromString(roleStr)
            setupRoleSection(Role.fromString(bundleRole))
            setupEditInfoButton()
            setupListeners()
        }

        observeViewModel()
        viewModel.loadUser(userId!!)
    }

    private fun showBundleData(name: String, email: String, roleStr: String) {
        binding.tvUserName.text  = name
        binding.tvUserEmail.text = email
        originalRole = Role.fromString(roleStr)
        // Use localized displayName for UI display
        binding.tvRoleDisplay.text = originalRole.displayName(requireContext())
        binding.tvJoinedDate.text  = getString(R.string.dash)
    }

    private fun setupRoleSection(targetRole: Role) {
        when (callerRole) {
            Role.OWNER, Role.TEAM_LEAD -> {
                if (callerRole == Role.TEAM_LEAD && targetRole == Role.OWNER) {
                    binding.tvRoleDisplay.visibility = View.VISIBLE
                    binding.tilRole.visibility = View.GONE
                    binding.btnSaveRole.visibility = View.GONE
                    binding.btnRemoveUser.visibility = View.GONE
                    return
                }
                binding.tvRoleDisplay.visibility = View.GONE
                binding.tilRole.visibility       = View.VISIBLE

                val assignableRoleValues = getAssignableRoleValues()
                val spinnerAdapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    assignableRoles  // Already localized
                )
                binding.spinnerRole.setAdapter(spinnerAdapter)

                val idx = assignableRoleValues.indexOf(targetRole)
                if (idx >= 0) {
                    binding.spinnerRole.setText(assignableRoles[idx], false)
                }

                binding.spinnerRole.setOnItemClickListener { _, _, position, _ ->
                    val picked = assignableRoleValues[position]
                    selectedRole = picked
                    binding.btnSaveRole.visibility =
                        if (picked != originalRole) View.VISIBLE else View.GONE
                }

                binding.btnSaveRole.visibility = View.GONE
                binding.btnRemoveUser.visibility = when {
                    callerRole == Role.OWNER && targetRole == Role.OWNER && callerUserId == userId -> View.GONE
                    else -> View.VISIBLE
                }
            }
            Role.TEAM_MEMBER -> {
                binding.tvRoleDisplay.visibility = View.VISIBLE
                binding.tilRole.visibility       = View.GONE
                binding.btnSaveRole.visibility   = View.GONE
                binding.btnRemoveUser.visibility = View.GONE
            }
        }
    }

    private fun setupEditInfoButton() {
        if (callerRole == Role.OWNER) {
            binding.btnEditUserInfo.visibility = View.VISIBLE
            binding.btnEditUserInfo.setOnClickListener { toggleEditInfoMode() }
            binding.btnSaveUserInfo.setOnClickListener { saveUserInfo() }
        }
    }

    private fun toggleEditInfoMode() {
        isEditInfoMode = !isEditInfoMode
        if (isEditInfoMode) {
            binding.btnEditUserInfo.text    = getString(R.string.cancel)
            binding.tvUserName.visibility   = View.GONE
            binding.tilEditName.visibility  = View.VISIBLE
            binding.etEditName.setText(binding.tvUserName.text)
            binding.tvUserEmail.visibility  = View.GONE
            binding.tilEditEmail.visibility = View.VISIBLE
            binding.etEditEmail.setText(binding.tvUserEmail.text)
            binding.btnSaveUserInfo.visibility = View.VISIBLE
        } else {
            binding.btnEditUserInfo.text    = getString(R.string.btn_edit_user_info)
            binding.tvUserName.visibility   = View.VISIBLE
            binding.tilEditName.visibility  = View.GONE
            binding.tvUserEmail.visibility  = View.VISIBLE
            binding.tilEditEmail.visibility = View.GONE
            binding.btnSaveUserInfo.visibility = View.GONE
        }
    }

    private fun saveUserInfo() {
        val newName  = binding.etEditName.text.toString().trim()
        val newEmail = binding.etEditEmail.text.toString().trim()

        if (newName.isEmpty()) {
            binding.tilEditName.error = getString(R.string.error_user_not_found)
            return
        }
        if (newEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
            binding.tilEditEmail.error = getString(R.string.error_invalid_email)
            return
        }

        binding.btnSaveUserInfo.isEnabled = false
        userId?.let { id -> viewModel.updateUserInfo(id, newName, newEmail) }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnSaveRole.setOnClickListener {
            val roleToSave = selectedRole ?: return@setOnClickListener
            // Send Role.name (always English: "TEAM_LEAD" / "TEAM_MEMBER") to API
            userId?.let { id -> viewModel.updateUserRole(id, roleToSave.name) }
        }

        binding.btnRemoveUser.setOnClickListener { showDeleteConfirmationDialog() }
    }

    private fun observeViewModel() {
        viewModel.userState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> { /* keep showing bundle data */ }
                is Resource.Success -> result.data?.let { bindFreshData(it) }
                is Resource.Error -> Snackbar.make(
                    binding.root,
                    result.message ?: getString(R.string.error_loading_data),
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.updateRoleState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.btnSaveRole.isEnabled = false
                is Resource.Success -> {
                    binding.btnSaveRole.isEnabled  = true
                    binding.btnSaveRole.visibility = View.GONE
                    Snackbar.make(binding.root, getString(R.string.success_role_updated), Snackbar.LENGTH_SHORT).show()
                }
                is Resource.Error -> {
                    binding.btnSaveRole.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.deleteState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.btnRemoveUser.isEnabled = false
                is Resource.Success -> {
                    Snackbar.make(binding.root, getString(R.string.success_user_removed), Snackbar.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    binding.btnRemoveUser.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.updateInfoState.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            when (result) {
                is Resource.Loading -> binding.btnSaveUserInfo.isEnabled = false
                is Resource.Success -> {
                    binding.btnSaveUserInfo.isEnabled = true
                    toggleEditInfoMode()
                    Snackbar.make(binding.root, getString(R.string.success_user_info_updated), Snackbar.LENGTH_SHORT).show()
                    viewModel.resetUpdateInfoState()
                }
                is Resource.Error -> {
                    binding.btnSaveUserInfo.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                    viewModel.resetUpdateInfoState()
                }
            }
        }
    }

    private fun bindFreshData(user: UserResponse) {
        binding.tvUserName.text  = user.name
        binding.tvUserEmail.text = user.email

        val freshRole = Role.fromString(user.role)
        // Use localized displayName for UI display
        binding.tvRoleDisplay.text = freshRole.displayName(requireContext())

        if (freshRole != originalRole) {
            originalRole = freshRole
            setupRoleSection(freshRole)
        } else if (callerRole != Role.TEAM_MEMBER && freshRole != Role.OWNER) {
            val assignableRoleValues = getAssignableRoleValues()
            val idx = assignableRoleValues.indexOf(freshRole)
            if (idx >= 0) binding.spinnerRole.setText(assignableRoles[idx], false)
        }

        binding.tvJoinedDate.text = formatJoinedDate(user.joinedAt)
    }

    private fun showDeleteConfirmationDialog() {
        val targetRole = (viewModel.userState.value as? Resource.Success)?.data?.role
            ?.let { Role.fromString(it) } ?: originalRole

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.remove_user_confirmation))
            .setMessage(getString(R.string.remove_user_message_format, binding.tvUserName.text))
            .setPositiveButton(getString(R.string.remove)) { _, _ ->
                userId?.let { id ->
                    if (callerRole == Role.OWNER && targetRole == Role.OWNER) {
                        viewModel.deleteOwnerByOwner(id, callerUserId)
                    } else {
                        viewModel.deleteUser(id, callerRole, targetRole)
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
            .show()
    }

    private fun formatJoinedDate(isoDateTime: String?): String {
        if (isoDateTime.isNullOrBlank()) return getString(R.string.dash)
        // Respect current app locale so Arabic users see Arabic month names
        val locale = if (Locale.getDefault().language == "ar") Locale("ar") else Locale.ENGLISH
        val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy", locale)
        return try {
            LocalDateTime.parse(isoDateTime).format(formatter)
        } catch (e1: Exception) {
            try {
                LocalDate.parse(isoDateTime).format(formatter)
            } catch (e2: Exception) {
                isoDateTime
            }
        }
    }

    private fun getAssignableRoleValues(): List<Role> {
        return if (callerRole == Role.OWNER) {
            listOf(Role.OWNER, Role.TEAM_LEAD, Role.TEAM_MEMBER)
        } else {
            listOf(Role.TEAM_LEAD, Role.TEAM_MEMBER)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}