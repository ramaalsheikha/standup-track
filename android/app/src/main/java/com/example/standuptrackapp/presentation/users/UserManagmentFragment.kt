package com.example.standuptrackapp.presentation.users

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.data.remote.dto.UserResponse
import com.example.standuptrackapp.databinding.FragmentUserManagmentBinding
import com.example.standuptrackapp.domain.model.Role
import com.example.standuptrackapp.presentation.users.adapter.UserManagementAdapter
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import com.example.standuptrackapp.utils.ValidationUtils
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class UserManagementFragment : Fragment() {

    private var _binding: FragmentUserManagmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserManagementViewModel by viewModels()
    private lateinit var adapter: UserManagementAdapter
    private lateinit var userPreferences: UserPreferences
    @Inject
    lateinit var resourceProvider: ResourceProvider
    private var callerRole: Role = Role.TEAM_MEMBER

    // Localized display names — built lazily after context is available
    private val roleDisplayNames: List<String>
        get() = if (callerRole == Role.OWNER) {
            listOf(
                Role.OWNER.displayName(requireContext()),
                Role.TEAM_LEAD.displayName(requireContext()),
                Role.TEAM_MEMBER.displayName(requireContext()),
                getString(R.string.trainee)
            )
        } else {
            listOf(
                Role.TEAM_LEAD.displayName(requireContext()),
                Role.TEAM_MEMBER.displayName(requireContext())
            )
        }

    // API values — NEVER localize these, backend expects English constants
    private val roleApiValues: List<String>
        get() = if (callerRole == Role.OWNER) {
            listOf("OWNER", "TEAM_LEAD", "TEAM_MEMBER", "TRAINEE")
        } else {
            listOf("TEAM_LEAD", "TEAM_MEMBER")
        }

    private var selectedNewUserRole: String? = null
    private var selectedTeamLeadId: String?  = null
    // For TEAM_LEAD: their own userId, auto-assigned as teamLeadId for new members
    private var currentUserId: String?        = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserManagmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())
        setupRecyclerView()
        setupSearch()
        setupAddUserButton()
        observeViewModel()
        lifecycleScope.launch {
            callerRole    = Role.fromString(userPreferences.userRole.first())
            currentUserId = userPreferences.userId.first()
            setupRoleSpinner()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadUsers()
    }

    // ─── Spinner setup ────────────────────────────────────────────────────────

    private fun setupRoleSpinner() {
        selectedNewUserRole = null
        binding.spinnerRole.text?.clear()
        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            roleDisplayNames
        )
        binding.spinnerRole.setAdapter(spinnerAdapter)
        binding.spinnerRole.setOnItemClickListener { _, _, position, _ ->
            selectedNewUserRole = roleApiValues[position]
            setupTeamLeadPicker(selectedNewUserRole)
            updateAddButtonState()
        }

        binding.etUserName.addTextChangedListener     { updateAddButtonState() }
        binding.etUserEmail.addTextChangedListener    { updateAddButtonState() }
        binding.etUserPassword.addTextChangedListener { updateAddButtonState() }
    }

    /**
     * Team lead assignment rules:
     * - OWNER adding TEAM_MEMBER or TRAINEE → show dropdown of all team leads
     * - TEAM_LEAD adding TEAM_MEMBER or TRAINEE → auto-assign to themselves (no UI)
     * - All other combinations → hide picker
     */
    private fun setupTeamLeadPicker(selectedRole: String?) {
        val needsPicker = selectedRole == "TEAM_MEMBER" || selectedRole == "TRAINEE"

        if (!needsPicker) {
            binding.layoutAssignTeamLead.visibility = View.GONE
            selectedTeamLeadId = null
            return
        }

        binding.layoutAssignTeamLead.visibility = View.VISIBLE

        val teamLeads = viewModel.getAllUsers().filter {
            it.role.uppercase() == "TEAM_LEAD"
        }
        val teamLeadNames = listOf(getString(R.string.no_team_lead_selected)) +
                teamLeads.map { it.name }
        val teamLeadAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            teamLeadNames
        )
        binding.spinnerTeamLead.setAdapter(teamLeadAdapter)

        // TEAM_LEAD: pre-select themselves
        if (callerRole == Role.TEAM_LEAD) {
            val selfIndex = teamLeads.indexOfFirst { it.id == currentUserId }
            if (selfIndex >= 0) {
                binding.spinnerTeamLead.setText(teamLeads[selfIndex].name, false)
                selectedTeamLeadId = currentUserId
            } else {
                binding.spinnerTeamLead.setText(getString(R.string.no_team_lead_selected), false)
                selectedTeamLeadId = null
            }
        } else {
            binding.spinnerTeamLead.setText(getString(R.string.no_team_lead_selected), false)
            selectedTeamLeadId = null
        }

        binding.spinnerTeamLead.setOnItemClickListener { _, _, position, _ ->
            selectedTeamLeadId = if (position == 0) null else teamLeads[position - 1].id
        }
    }

    private fun updateAddButtonState() {
        val ready = binding.etUserName.text.toString().trim().isNotEmpty() &&
                binding.etUserEmail.text.toString().trim().isNotEmpty() &&
                binding.etUserPassword.text.toString().trim().length >= 6 &&
                selectedNewUserRole != null
        binding.btnAddUser.isEnabled = ready
        binding.btnAddUser.backgroundTintList =
            requireContext().getColorStateList(
                if (ready) R.color.dark_blue else R.color.gray_400
            )
    }

    private fun setupAddUserButton() {
        binding.btnAddUser.isEnabled = false
        binding.btnAddUser.setOnClickListener {
            val name     = binding.etUserName.text.toString().trim()
            val email    = binding.etUserEmail.text.toString().trim()
            val password = binding.etUserPassword.text.toString().trim()
            val role     = selectedNewUserRole ?: return@setOnClickListener

            val nameError = ValidationUtils.validateUserName(name, resourceProvider)
            if (nameError != null) {
                binding.etUserName.error = nameError
                return@setOnClickListener
            }
            if (name.length > 70) {
                binding.etUserName.error = getString(R.string.error_name_too_long)
                return@setOnClickListener
            }
            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etUserEmail.error = getString(R.string.error_invalid_email)
                return@setOnClickListener
            }
            if (email.length > 70) {
                binding.etUserEmail.error = getString(R.string.error_email_too_long)
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.etUserPassword.error = getString(R.string.err_password_short)
                return@setOnClickListener
            }

            viewModel.createUser(name, email, password, role, selectedTeamLeadId)
        }
    }

    // ─── RecyclerView ─────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        adapter = UserManagementAdapter { user ->
            val bundle = Bundle().apply {
                putString(getString(R.string.user_id),    user.id)
                putString(getString(R.string.user_name),  user.name)
                putString(getString(R.string.user_email), user.email)
                putString(getString(R.string.user_role),  user.role)
            }
            findNavController().navigate(R.id.nav_user_details, bundle)
        }
        binding.rvUsersManagement.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@UserManagementFragment.adapter
        }
    }

    private fun setupSearch() {
        binding.etSearchUsers.addTextChangedListener { text ->
            viewModel.searchUsers(text.toString())
        }
    }

    // ─── Observers ────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.usersState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    // Refresh team lead picker if currently selecting a role that needs it
                    val role = selectedNewUserRole
                    if (role == "TEAM_MEMBER" || role == "TRAINEE") {
                        setupTeamLeadPicker(role)
                    }
                }
                is Resource.Error -> {
                    showLoading(false)
                    Snackbar.make(
                        binding.root,
                        result.message ?: getString(R.string.error_loading_data),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }

        viewModel.filteredUsers.observe(viewLifecycleOwner) { users ->
            adapter.submitList(users)
            binding.rvUsersManagement.visibility = if (users.isEmpty()) View.GONE else View.VISIBLE
            binding.tvNoUsersFound.visibility    = if (users.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.createUserState.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            when (result) {
                is Resource.Loading -> {
                    binding.btnAddUser.isEnabled = false
                    binding.btnAddUser.text = getString(R.string.loading)
                }
                is Resource.Success -> {
                    binding.btnAddUser.isEnabled = true
                    binding.btnAddUser.text = getString(R.string.btn_add_user)
                    binding.etUserName.text?.clear()
                    binding.etUserEmail.text?.clear()
                    binding.spinnerRole.text?.clear()
                    binding.layoutAssignTeamLead.visibility = View.GONE
                    selectedNewUserRole = null
                    selectedTeamLeadId  = null
                    updateAddButtonState()
                    Snackbar.make(
                        binding.root,
                        getString(R.string.success_user_created),
                        Snackbar.LENGTH_SHORT
                    ).show()
                    viewModel.loadUsers()
                    viewModel.resetCreateUserState()
                }
                is Resource.Error -> {
                    binding.btnAddUser.isEnabled = true
                    binding.btnAddUser.text = getString(R.string.btn_add_user)
                    Snackbar.make(
                        binding.root,
                        result.message ?: getString(R.string.error_loading_data),
                        Snackbar.LENGTH_LONG
                    ).show()
                    viewModel.resetCreateUserState()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.etSearchUsers.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
