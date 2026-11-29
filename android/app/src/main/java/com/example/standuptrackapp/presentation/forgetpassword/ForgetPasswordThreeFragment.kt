package com.example.standuptrackapp.presentation.forgetpassword

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.FragmentForgetPasswordThreeBinding
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ForgetPasswordThreeFragment : Fragment() {

    private var _binding: FragmentForgetPasswordThreeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ForgotPasswordViewModel by activityViewModels()
    private var otp: String? = null

    @Inject
    lateinit var resourceProvider: ResourceProvider

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgetPasswordThreeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // FIX: Use hardcoded key to get OTP from arguments
        otp = arguments?.getString("otp")

        Log.d("ForgetPasswordThree", "Received OTP: $otp")

        if (otp.isNullOrEmpty()) {
            Toast.makeText(requireContext(), resourceProvider.getString(R.string.err_otp_not_found), Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return
        }

        setupTextWatchers()
        observeResetPasswordState()
        setupListeners()
        updateResetButtonState()
    }

    private fun setupListeners() {
        binding.btnResetPassword.setOnClickListener {
            binding.tilNewPassword.error = null
            binding.tilConfirmPassword.error = null

            val newPassword = binding.etNewPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (validatePasswords(newPassword, confirmPassword)) {
                viewModel.resetPassword(otp!!, newPassword)
            }
        }
    }

    private fun validatePasswords(newPassword: String, confirmPassword: String): Boolean {
        var isValid = true

        when {
            newPassword.isEmpty() -> {
                binding.tilNewPassword.error = resourceProvider.getString(R.string.err_password_required)
                isValid = false
            }
            newPassword.length < 6 -> {
                binding.tilNewPassword.error = resourceProvider.getString(R.string.err_password_short)
                isValid = false
            }
            newPassword.length > 50 -> {
                binding.tilNewPassword.error = resourceProvider.getString(R.string.err_password_long)
                isValid = false
            }
            !newPassword.matches(Regex(".*[A-Z].*")) -> {
                binding.tilNewPassword.error = resourceProvider.getString(R.string.err_password_uppercase)
                isValid = false
            }
            !newPassword.matches(Regex(".*[a-z].*")) -> {
                binding.tilNewPassword.error = resourceProvider.getString(R.string.err_password_lowercase)
                isValid = false
            }
            !newPassword.matches(Regex(".*\\d.*")) -> {
                binding.tilNewPassword.error = resourceProvider.getString(R.string.err_password_number)
                isValid = false
            }
            newPassword.contains(" ") -> {
                binding.tilNewPassword.error = resourceProvider.getString(R.string.err_password_spaces)
                isValid = false
            }
            else -> binding.tilNewPassword.error = null
        }

        when {
            confirmPassword.isEmpty() -> {
                binding.tilConfirmPassword.error = resourceProvider.getString(R.string.err_confirm_password_required)
                isValid = false
            }
            confirmPassword != newPassword -> {
                binding.tilConfirmPassword.error = resourceProvider.getString(R.string.err_passwords_mismatch)
                isValid = false
            }
            else -> binding.tilConfirmPassword.error = null
        }

        return isValid
    }

    private fun observeResetPasswordState() {
        viewModel.resetPasswordState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    Toast.makeText(requireContext(), resourceProvider.getString(R.string.toast_password_reset_success), Toast.LENGTH_SHORT).show()
                    try {
                        findNavController().navigate(R.id.nav_success)
                    } catch (e: Exception) {
                        Log.e("ForgetPasswordThree", "Navigation error: ${e.message}", e)
                        findNavController().navigateUp()
                    }
                }
                is Resource.Error -> {
                    showLoading(false)
                    val errorMsg = result.message ?: resourceProvider.getString(R.string.err_server)
                    val msg = when {
                        errorMsg.contains("invalid", ignoreCase = true) ||
                                errorMsg.contains("expired", ignoreCase = true) ->
                            resourceProvider.getString(R.string.err_invalid_otp)
                        errorMsg.contains("network", ignoreCase = true) ->
                            resourceProvider.getString(R.string.err_network)
                        errorMsg.contains("timeout", ignoreCase = true) ->
                            resourceProvider.getString(R.string.err_timeout)
                        else -> errorMsg
                    }
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupTextWatchers() {
        binding.etNewPassword.addTextChangedListener {
            binding.tilNewPassword.error = null
            updateResetButtonState()
        }
        binding.etConfirmPassword.addTextChangedListener {
            binding.tilConfirmPassword.error = null
            updateResetButtonState()
        }
    }

    private fun updateResetButtonState() {
        val enabled = binding.etNewPassword.text.toString().trim().isNotEmpty() &&
                binding.etConfirmPassword.text.toString().trim().isNotEmpty()
        binding.btnResetPassword.isEnabled = enabled
        binding.btnResetPassword.backgroundTintList = try {
            if (enabled) requireContext().getColorStateList(R.color.btn_primary)
            else requireContext().getColorStateList(R.color.disabled_button)
        } catch (e: Exception) {
            null
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.btnResetPassword.isEnabled = !isLoading
        binding.btnResetPassword.text = if (isLoading) {
            resourceProvider.getString(R.string.btn_resetting)
        } else {
            resourceProvider.getString(R.string.btn_reset_password)
        }
        binding.etNewPassword.isEnabled = !isLoading
        binding.etConfirmPassword.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}