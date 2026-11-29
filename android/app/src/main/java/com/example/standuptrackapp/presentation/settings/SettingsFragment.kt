package com.example.standuptrackapp.presentation.settings

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.LanguagePreferences
import com.example.standuptrackapp.data.local.ThemePreferences
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentSettingsBinding
import com.example.standuptrackapp.domain.model.Role
import com.example.standuptrackapp.utils.LanguageManager
import com.example.standuptrackapp.utils.Resource
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels()
    @Inject
    lateinit var themePreferences: ThemePreferences
    private var isEditMode = false
    private var currentUserId: String? = null
    private var currentUserRole: String = "TEAM_MEMBER"
    private lateinit var userPreferences: UserPreferences

    // ── Language state ─────────────────────────────────────────────────────────
    // Current language code shown in the UI ("en" or "ar").
    private var currentLangCode: String = LanguagePreferences.DEFAULT_LANG

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())

        // Read the persisted language so the picker shows the right selection
        currentLangCode = LanguageManager.getPersistedLanguage(requireContext())
        updateLanguageLabel()
        binding.tvTheme.text = when (themePreferences.getPersistedThemeSync()) {
            ThemePreferences.THEME_DARK -> getString(R.string.option_dark)
            ThemePreferences.THEME_AUTO -> getString(R.string.option_auto)
            else -> getString(R.string.option_light)
        }

        setupClickListeners()
        setupNameValidation()
        observeLogoutState()
        observeDeleteAccountState()
        observeUpdateProfileState()
        // ✅ REMOVED: observeLanguageChange()
    }

    override fun onResume() {
        super.onResume()
        loadUserInfo()
    }

    // ── Data loading ───────────────────────────────────────────────────────────

    private fun loadUserInfo() {
        lifecycleScope.launch {
            currentUserId    = userPreferences.userId.first()
            val userName     = userPreferences.userName.first()  ?: getString(R.string.placeholder_user)
            val userEmail    = userPreferences.userEmail.first() ?: ""
            val userRole     = userPreferences.userRole.first()  ?: "TEAM_MEMBER"
            val orgName      = userPreferences.organizationName.first() ?: getString(R.string.placeholder_org)
            currentUserRole  = userRole

            binding.tvName.text         = userName
            binding.tvEmail.text        = userEmail
            binding.tvRole.text         = Role.fromString(userRole).displayName(requireContext())
            binding.tvOrganization.text = orgName
            val role = Role.fromString(userRole)
            binding.cvNotificationSettings.visibility =
                if (role == Role.OWNER) View.GONE else View.VISIBLE
        }
    }

    // ── Listeners ──────────────────────────────────────────────────────────────

    private fun setupClickListeners() {
        binding.btnEdit.setOnClickListener       { toggleEditMode() }
        binding.btnSave.setOnClickListener       { saveChanges() }
        binding.llReminderTime.setOnClickListener { showTimePicker() }
        binding.llTheme.setOnClickListener       { showThemePicker() }
        // Language row now opens the real language picker
        binding.llLanguage.setOnClickListener    { showLanguagePicker() }
        binding.btnHelpSupport.setOnClickListener {
            findNavController().navigate(R.id.nav_help_support)
        }
        binding.btnDeleteAccount.setOnClickListener { showDeleteAccountDialog() }
        binding.btnLogOut.setOnClickListener        { showLogoutDialog() }
    }

    private fun setupNameValidation() {
        binding.etName.addTextChangedListener { text -> validateName(text.toString()) }
    }

    private fun validateName(name: String): Boolean {
        return when {
            name.trim().isEmpty() -> {
                binding.tilName.error   = getString(R.string.err_name_empty)
                binding.btnSave.isEnabled = false
                false
            }
            name.trim().length < 2 -> {
                binding.tilName.error   = getString(R.string.err_name_short)
                binding.btnSave.isEnabled = false
                false
            }
            name.trim().length > 50 -> {
                binding.tilName.error   = getString(R.string.err_name_long)
                binding.btnSave.isEnabled = false
                false
            }
            else -> {
                binding.tilName.error   = null
                binding.btnSave.isEnabled = true
                true
            }
        }
    }

    // ── Edit mode ──────────────────────────────────────────────────────────────

    private fun toggleEditMode() {
        isEditMode = !isEditMode
        val isOwner = currentUserRole == "OWNER"
        if (isEditMode) {
            binding.btnEdit.text       = getString(R.string.cancel)
            binding.tvName.visibility  = View.GONE
            binding.tilName.visibility = View.VISIBLE
            binding.btnSave.visibility = View.VISIBLE
            binding.etName.setText(binding.tvName.text)
            if (isOwner) {
                binding.tvOrganization.visibility = View.GONE
                binding.tilOrgName.visibility     = View.VISIBLE
                binding.etOrgName.setText(binding.tvOrganization.text)
            }
            binding.etName.requestFocus()
            showKeyboard(binding.etName)
        } else {
            binding.btnEdit.text              = getString(R.string.btn_edit)
            binding.tvName.visibility         = View.VISIBLE
            binding.tilName.visibility        = View.GONE
            binding.btnSave.visibility        = View.GONE
            binding.tilName.error             = null
            if (isOwner) {
                binding.tvOrganization.visibility = View.VISIBLE
                binding.tilOrgName.visibility     = View.GONE
            }
            hideKeyboard(binding.etName)
        }
    }

    private fun saveChanges() {
        val newName = binding.etName.text.toString().trim()
        if (!validateName(newName)) return

        val isOwner = currentUserRole == "OWNER"
        val newOrgName = if (isOwner) binding.etOrgName.text.toString().trim() else null

        val nameUnchanged = newName == binding.tvName.text.toString().trim()
        val orgUnchanged  = newOrgName == null || newOrgName == binding.tvOrganization.text.toString().trim()
        if (nameUnchanged && orgUnchanged) {
            Snackbar.make(binding.root, getString(R.string.err_no_changes), Snackbar.LENGTH_SHORT).show()
            toggleEditMode()
            return
        }

        binding.btnSave.isEnabled = false
        viewModel.updateProfile(
            name             = if (!nameUnchanged) newName else null,
            organizationName = if (!orgUnchanged) newOrgName else null
        )
    }

    // ── Language picker ────────────────────────────────────────────────────────

    /**
     * Show a single-choice dialog (matching the screenshot) with English / العربية.
     * On selection the language is persisted and the Activity is recreated so all
     * strings and RTL direction are refreshed immediately.
     */
    private fun showLanguagePicker() {
        val options   = arrayOf(getString(R.string.option_english), getString(R.string.option_arabic))
        val langCodes = arrayOf(LanguagePreferences.LANG_ENGLISH, LanguagePreferences.LANG_ARABIC)
        val current   = langCodes.indexOf(currentLangCode).coerceAtLeast(0)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.label_language))
            .setSingleChoiceItems(options, current) { dialog, which ->
                val chosen = langCodes[which]
                dialog.dismiss()
                if (chosen != currentLangCode) {
                    currentLangCode = chosen
                    updateLanguageLabel()
                    // ✅ Write to SharedPreferences cache SYNCHRONOUSLY first,
                    // THEN recreate. No coroutine delay.
                    LanguageManager.persistLanguageSync(requireContext(), chosen)
                    // Persist to DataStore in background (non-blocking)
                    lifecycleScope.launch {
                        viewModel.changeLanguage(chosen)
                    }
                    // Recreate immediately after sync write — no crash
                    requireActivity().recreate()
                }
            }
            .show()
    }

    /** Keep the tvLanguage TextView in sync with the current selection. */
    private fun updateLanguageLabel() {
        binding.tvLanguage.text = if (currentLangCode == LanguagePreferences.LANG_ARABIC)
            getString(R.string.option_arabic)
        else
            getString(R.string.option_english)
    }

    // ── Theme picker ───────────────────────────────────────────────────────────

    private fun showThemePicker() {
        val options = arrayOf(
            getString(R.string.option_light),
            getString(R.string.option_dark),
            getString(R.string.option_auto)
        )
        val themeValues = arrayOf(
            ThemePreferences.THEME_LIGHT,
            ThemePreferences.THEME_DARK,
            ThemePreferences.THEME_AUTO
        )
        val current = themeValues.indexOf(
            themePreferences.getPersistedThemeSync()
        ).coerceAtLeast(0)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.label_theme))
            .setSingleChoiceItems(options, current) { dialog, which ->
                val chosen = themeValues[which]
                binding.tvTheme.text = options[which]
                dialog.dismiss()
                viewModel.changeTheme(chosen)
                requireActivity().recreate()
            }.show()
    }

    // ── Time picker ────────────────────────────────────────────────────────────

    private fun showTimePicker() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_time_picker, null)
        val dialog = MaterialAlertDialogBuilder(requireContext()).setView(dialogView).create()

        val hourPicker   = dialogView.findViewById<android.widget.NumberPicker>(R.id.hourPicker)
        val minutePicker = dialogView.findViewById<android.widget.NumberPicker>(R.id.minutePicker)
        val periodPicker = dialogView.findViewById<android.widget.NumberPicker>(R.id.periodPicker)
        val btnConfirm   = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnConfirm)
        val btnCancel    = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)

        val parts          = binding.tvReminderTime.text.toString().split(":")
        val hourPart       = parts[0].toIntOrNull() ?: 9
        val minAndPeriod   = parts.getOrNull(1)?.split(" ") ?: listOf(getString(R.string._00), getString(R.string.pm))
        val minutePart     = minAndPeriod[0].toIntOrNull() ?: 0
        val periodPart     = minAndPeriod.getOrNull(1) ?: getString(R.string.pm)

        hourPicker.minValue   = 1;  hourPicker.maxValue   = 12; hourPicker.value   = hourPart
        minutePicker.minValue = 0;  minutePicker.maxValue = 59; minutePicker.value = minutePart
        minutePicker.setFormatter { String.format(getString(R.string._02d), it) }
        periodPicker.minValue = 0;  periodPicker.maxValue = 1
        periodPicker.displayedValues = arrayOf(getString(R.string.am), getString(R.string.pm))
        periodPicker.value = if (periodPart == getString(R.string.am)) 0 else 1

        btnConfirm.setOnClickListener {
            val period = if (periodPicker.value == 0) getString(R.string.am) else getString(R.string.pm)
            binding.tvReminderTime.text =
                String.format(getString(R.string._02d_02d_s), hourPicker.value, minutePicker.value, period)
            dialog.dismiss()
        }
        btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    // ── Account dialogs ────────────────────────────────────────────────────────

    private fun showDeleteAccountDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_delete, null)
        val etConfirm = dialogView.findViewById<TextInputEditText>(R.id.etConfirmDelete)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.dialog_delete_account_title))
            .setMessage(getString(R.string.dialog_delete_owner_account_msg))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.btn_delete), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        dialog.setOnShowListener {
            val btn = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btn.isEnabled = false
            etConfirm.addTextChangedListener { text ->
                btn.isEnabled = text.toString() == "DELETE"
            }
            btn.setOnClickListener {
                currentUserId?.let { viewModel.deleteAccount(it) }
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.dialog_logout_title))
            .setMessage(getString(R.string.dialog_logout_msg))
            .setPositiveButton(getString(R.string.btn_logout)) { _, _ -> viewModel.logout() }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    // ── Observers ──────────────────────────────────────────────────────────────

    private fun observeLogoutState() {
        viewModel.logoutState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.btnLogOut.isEnabled = false
                    binding.btnLogOut.text      = getString(R.string.loading)
                }
                is Resource.Success, is Resource.Error -> {
                    binding.btnLogOut.isEnabled = true
                    binding.btnLogOut.text      = getString(R.string.btn_logout)
                    lifecycleScope.launch { userPreferences.clearUserData() }
                    val msg = if (result is Resource.Success)
                        getString(R.string.success_logged_out)
                    else
                        getString(R.string.success_logged_out_fallback)
                    Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.nav_login)
                }
            }
        }
    }

    private fun observeUpdateProfileState() {
        viewModel.updateProfileState.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            when (result) {
                is Resource.Loading -> {
                    binding.btnSave.isEnabled = false
                }
                is Resource.Success -> {
                    binding.btnSave.isEnabled = true
                    val newName = result.data?.name
                    if (newName != null) binding.tvName.text = newName
                    val profile = result.data
                    lifecycleScope.launch {
                        val uid    = userPreferences.userId.first()             ?: currentUserId ?: ""
                        val email  = userPreferences.userEmail.first()          ?: ""
                        val role   = userPreferences.userRole.first()           ?: ""
                        val orgId  = userPreferences.organizationId.first()     ?: ""
                        val orgName = userPreferences.organizationName.first()  ?: ""
                        val savedName = newName ?: binding.tvName.text.toString()
                        userPreferences.saveUserData(
                            userId = uid, name = savedName, email = email,
                            role = role, organizationId = orgId,
                            organizationName = if (!binding.etOrgName.text.isNullOrBlank()) binding.etOrgName.text.toString().trim() else orgName
                        )
                        binding.tvOrganization.text = if (!binding.etOrgName.text.isNullOrBlank())
                            binding.etOrgName.text.toString().trim() else orgName
                    }
                    toggleEditMode()
                    Snackbar.make(binding.root, getString(R.string.success_name_updated), Snackbar.LENGTH_SHORT).show()
                    viewModel.resetUpdateProfileState()
                }
                is Resource.Error -> {
                    binding.btnSave.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.err_server), Snackbar.LENGTH_LONG).show()
                    viewModel.resetUpdateProfileState()
                }
            }
        }
    }

    private fun observeDeleteAccountState() {
        viewModel.deleteAccountState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.btnDeleteAccount.isEnabled = false
                    binding.btnDeleteAccount.text      = getString(R.string.loading)
                }
                is Resource.Success -> {
                    binding.btnDeleteAccount.isEnabled = true
                    binding.btnDeleteAccount.text      = getString(R.string.btn_delete_account)
                    lifecycleScope.launch { userPreferences.clearUserData() }
                    Snackbar.make(binding.root, getString(R.string.success_account_deleted), Snackbar.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.nav_login)
                }
                is Resource.Error -> {
                    binding.btnDeleteAccount.isEnabled = true
                    binding.btnDeleteAccount.text      = getString(R.string.btn_delete_account)
                    Snackbar.make(binding.root, result.message ?: getString(R.string.err_server), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    // ── Keyboard helpers ───────────────────────────────────────────────────────

    private fun showKeyboard(view: View) {
        val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as android.view.inputmethod.InputMethodManager
        imm.showSoftInput(view, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
    }

    private fun hideKeyboard(view: View) {
        val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as android.view.inputmethod.InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}