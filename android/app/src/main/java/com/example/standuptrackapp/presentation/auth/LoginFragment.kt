package com.example.standuptrackapp.presentation.auth

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.MainActivity
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.OnboardingPreferences
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentLoginBinding
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()
    private lateinit var userPreferences: UserPreferences
    @Inject
    lateinit var onboardingPreferences: OnboardingPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())
        setupTextWatchers()
        observeLoginState()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnSignIn.setOnClickListener {
            binding.tilEmail.error    = null
            binding.tilPassword.error = null

            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (validateInputs(email, password)) {
                viewModel.login(email, password)
            }
        }

        binding.btnForgotPassword.setOnClickListener {
            findNavController().navigate(R.id.nav_forget_password_one)
        }

        binding.btnCreateOrganization.setOnClickListener {
            findNavController().navigate(R.id.nav_register)
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        var isValid = true

        when {
            email.isEmpty() -> {
                binding.tilEmail.error = getString(R.string.err_email_required)
                isValid = false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = getString(R.string.err_email_invalid)
                isValid = false
            }
            email.length > 100 -> {
                binding.tilEmail.error = getString(R.string.err_email_long)
                isValid = false
            }
            else -> binding.tilEmail.error = null
        }

        when {
            password.isEmpty() -> {
                binding.tilPassword.error = getString(R.string.err_password_required)
                isValid = false
            }
            password.length < 6 -> {
                binding.tilPassword.error = getString(R.string.err_password_short)
                isValid = false
            }
            password.length > 50 -> {
                binding.tilPassword.error = getString(R.string.err_password_long)
                isValid = false
            }
            else -> binding.tilPassword.error = null
        }

        return isValid
    }

    private fun setupTextWatchers() {
        binding.etEmail.addTextChangedListener {
            binding.tilEmail.error = null
            updateSignInButtonState()
        }
        binding.etPassword.addTextChangedListener {
            binding.tilPassword.error = null
            updateSignInButtonState()
        }
    }

    private fun updateSignInButtonState() {
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val enabled  = email.isNotEmpty() && password.isNotEmpty()

        binding.btnSignIn.isEnabled = enabled
        binding.btnSignIn.backgroundTintList =
            if (enabled) requireContext().getColorStateList(R.color.btn_primary)
            else         requireContext().getColorStateList(R.color.disabled_button)
    }

    private fun observeLoginState() {
        viewModel.loginState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    result.data?.let { authResponse ->
                        lifecycleScope.launch {
                            try {
                                userPreferences.saveAuthToken(authResponse.token)
                                userPreferences.saveUserData(
                                    userId         = authResponse.userId,
                                    name           = authResponse.name,
                                    email          = authResponse.email,
                                    role           = authResponse.role,
                                    organizationId = authResponse.organizationId,
                                    organizationName = authResponse.organizationName
                                )
                                Toast.makeText(
                                    requireContext(),
                                    getString(R.string.toast_welcome_format, authResponse.name),
                                    Toast.LENGTH_SHORT
                                ).show()
                                onboardingPreferences.markOnboardingCompleted()
                                (activity as? MainActivity)?.onLoginSuccess()
                            } catch (e: Exception) {
                                Log.e(getString(R.string.loginfragment),
                                    getString(R.string.save_user_data_error), e)
                                Toast.makeText(requireContext(), getString(R.string.err_server), Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    showLoading(false)
                    val msg = when {
                        result.message?.contains(getString(R.string.credentials), ignoreCase = true) == true ->
                            getString(R.string.err_invalid_credentials)
                        result.message?.contains(getString(R.string.network), ignoreCase = true) == true ->
                            getString(R.string.err_network)
                        result.message?.contains(getString(R.string.timeout), ignoreCase = true) == true ->
                            getString(R.string.err_timeout)
                        else -> result.message ?: getString(R.string.err_server)
                    }
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.btnSignIn.isEnabled = !isLoading
        binding.btnSignIn.text = if (isLoading) getString(R.string.btn_signing_in)
        else           getString(R.string.btn_sign_in)
        binding.etEmail.isEnabled            = !isLoading
        binding.etPassword.isEnabled         = !isLoading
        binding.btnForgotPassword.isEnabled  = !isLoading
        binding.btnCreateOrganization.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}