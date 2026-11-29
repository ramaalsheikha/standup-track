package com.example.standuptrackapp.presentation.auth

import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.text.HtmlCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.ApiService
import com.example.standuptrackapp.data.local.OnboardingPreferences
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.databinding.FragmentRegisterBinding
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegisterViewModel by viewModels()

    @Inject lateinit var authRepository: AuthRepository
    @Inject lateinit var apiService: ApiService
    @Inject lateinit var onboardingPreferences: OnboardingPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSignInText()
        setupListeners()
        observeRegisterState()
        setupTextWatchers()
        updateCreateButtonState()
    }

    private fun setupSignInText() {
        val spanned = HtmlCompat.fromHtml(
            getString(R.string.already_have_account),
            HtmlCompat.FROM_HTML_MODE_COMPACT
        )
        val spannable = SpannableString(spanned)
        val boldSpans = spannable.getSpans(0, spannable.length, StyleSpan::class.java)
        boldSpans.forEach { styleSpan ->
            if (styleSpan.style == android.graphics.Typeface.BOLD) {
                val start = spannable.getSpanStart(styleSpan)
                val end = spannable.getSpanEnd(styleSpan)
                spannable.setSpan(
                    object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            findNavController().navigateUp()
                        }
                    },
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        binding.tvSignIn.text = spannable
        binding.tvSignIn.movementMethod = LinkMovementMethod.getInstance()
        binding.tvSignIn.highlightColor = android.graphics.Color.TRANSPARENT
    }

    private fun setupListeners() {
        binding.btnCreateOrganization.setOnClickListener {
            clearAllErrors()

            val orgName         = binding.etOrganizationName.text.toString().trim()
            val userName        = binding.etUserName.text.toString().trim()
            val email           = binding.etWorkEmail.text.toString().trim()
            val password        = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (!validateAllInputs(orgName, userName, email, password, confirmPassword)) return@setOnClickListener

            if (!binding.cbAgreeTerms.isChecked) {
                Toast.makeText(requireContext(), getString(R.string.err_terms), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.register(email = email, password = password, name = userName, organizationName = orgName)
        }

        binding.tvSignIn.setOnClickListener { findNavController().navigateUp() }
    }

    private fun validateAllInputs(
        orgName: String, userName: String, email: String,
        password: String, confirmPassword: String
    ): Boolean {
        var isValid = true

        when {
            orgName.isEmpty()                               -> { binding.tilOrganizationName.error = getString(R.string.err_org_required);  isValid = false }
            orgName.length < 3                              -> { binding.tilOrganizationName.error = getString(R.string.err_org_short);     isValid = false }
            orgName.length > 50                             -> { binding.tilOrganizationName.error = getString(R.string.err_org_long);      isValid = false }
            !orgName.matches(Regex(getString(R.string.a_za_z0_9_s))) -> { binding.tilOrganizationName.error = getString(R.string.err_org_chars);     isValid = false }
            else                                            ->   binding.tilOrganizationName.error = null
        }

        when {
            userName.isEmpty()    -> { binding.tilUserName.error = getString(R.string.err_name_required); isValid = false }
            userName.length < 2   -> { binding.tilUserName.error = getString(R.string.err_name_short);    isValid = false }
            userName.length > 50  -> { binding.tilUserName.error = getString(R.string.err_name_long);     isValid = false }
            !userName.matches(Regex(getString(R.string.a_za_z_s))) -> { binding.tilUserName.error = getString(R.string.err_name_empty); isValid = false }
            else                  ->   binding.tilUserName.error = null
        }

        when {
            email.isEmpty()                                          -> { binding.tilWorkEmail.error = getString(R.string.err_email_required); isValid = false }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()         -> { binding.tilWorkEmail.error = getString(R.string.err_email_invalid);  isValid = false }
            email.length > 100                                       -> { binding.tilWorkEmail.error = getString(R.string.err_email_long);     isValid = false }
            else                                                     ->   binding.tilWorkEmail.error = null
        }

        when {
            password.isEmpty()                         -> { binding.tilPassword.error = getString(R.string.err_password_required);  isValid = false }
            password.length < 6                        -> { binding.tilPassword.error = getString(R.string.err_password_short);     isValid = false }
            password.length > 50                       -> { binding.tilPassword.error = getString(R.string.err_password_long);      isValid = false }
            !password.matches(Regex(getString(R.string.a_z_capital)))      -> { binding.tilPassword.error = getString(R.string.err_password_uppercase); isValid = false }
            !password.matches(Regex(getString(R.string.a_z)))      -> { binding.tilPassword.error = getString(R.string.err_password_lowercase); isValid = false }
            !password.matches(Regex(getString(R.string.d)))        -> { binding.tilPassword.error = getString(R.string.err_password_number);    isValid = false }
            else                                       ->   binding.tilPassword.error = null
        }

        when {
            confirmPassword.isEmpty()         -> { binding.tilConfirmPassword.error = getString(R.string.err_confirm_password_required); isValid = false }
            confirmPassword != password       -> { binding.tilConfirmPassword.error = getString(R.string.err_passwords_mismatch);        isValid = false }
            else                              ->   binding.tilConfirmPassword.error = null
        }

        return isValid
    }

    private fun setupTextWatchers() {
        binding.etOrganizationName.addTextChangedListener  { binding.tilOrganizationName.error = null; updateCreateButtonState() }
        binding.etUserName.addTextChangedListener          { binding.tilUserName.error = null;          updateCreateButtonState() }
        binding.etWorkEmail.addTextChangedListener         { binding.tilWorkEmail.error = null;         updateCreateButtonState() }
        binding.etPassword.addTextChangedListener          { binding.tilPassword.error = null;          updateCreateButtonState() }
        binding.etConfirmPassword.addTextChangedListener   { binding.tilConfirmPassword.error = null;   updateCreateButtonState() }
        binding.cbAgreeTerms.setOnCheckedChangeListener    { _, _ -> updateCreateButtonState() }
    }

    private fun clearAllErrors() {
        binding.tilOrganizationName.error = null
        binding.tilUserName.error         = null
        binding.tilWorkEmail.error        = null
        binding.tilPassword.error         = null
        binding.tilConfirmPassword.error  = null
    }

    private fun updateCreateButtonState() {
        val enabled = binding.etOrganizationName.text.toString().trim().isNotEmpty() &&
                binding.etUserName.text.toString().trim().isNotEmpty() &&
                binding.etWorkEmail.text.toString().trim().isNotEmpty() &&
                binding.etPassword.text.toString().trim().isNotEmpty() &&
                binding.etConfirmPassword.text.toString().trim().isNotEmpty() &&
                binding.cbAgreeTerms.isChecked

        binding.btnCreateOrganization.isEnabled = enabled
        binding.btnCreateOrganization.backgroundTintList =
            if (enabled) requireContext().getColorStateList(R.color.btn_primary)
            else         requireContext().getColorStateList(R.color.disabled_button)
    }

    private fun observeRegisterState() {
        viewModel.registerState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    onboardingPreferences.markOnboardingCompleted()
                    Toast.makeText(requireContext(), getString(R.string.toast_reg_success), Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    showLoading(false)
                    val msg = when {
                        result.message?.contains(getString(R.string.duplicate), ignoreCase = true) == true ||
                                result.message?.contains(getString(R.string.email),    ignoreCase = true) == true    ->
                            getString(R.string.err_email_invalid)
                        result.message?.contains(getString(R.string.network),   ignoreCase = true) == true    -> getString(R.string.err_network)
                        result.message?.contains(getString(R.string.timeout),    ignoreCase = true) == true    -> getString(R.string.err_timeout)
                        else -> result.message ?: getString(R.string.err_server)
                    }
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.btnCreateOrganization.isEnabled = !isLoading
        binding.btnCreateOrganization.text = if (isLoading) getString(R.string.btn_creating)
        else           getString(R.string.btn_create_org)
        binding.etOrganizationName.isEnabled = !isLoading
        binding.etUserName.isEnabled         = !isLoading
        binding.etWorkEmail.isEnabled        = !isLoading
        binding.etPassword.isEnabled         = !isLoading
        binding.etConfirmPassword.isEnabled  = !isLoading
        binding.cbAgreeTerms.isEnabled       = !isLoading
        binding.tvSignIn.isEnabled           = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}