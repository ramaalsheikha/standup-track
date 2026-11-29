package com.example.standuptrackapp.presentation.forgetpassword

import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.FragmentForgetPasswordTwoBinding
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ForgetPasswordTwoFragment : Fragment() {

    private var _binding: FragmentForgetPasswordTwoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ForgotPasswordViewModel by activityViewModels()
    private var countDownTimer: CountDownTimer? = null
    private val otpFields = mutableListOf<EditText>()
    private var enteredOtp: String = ""

    @Inject
    lateinit var resourceProvider: ResourceProvider

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgetPasswordTwoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupOtpFields()
        observeVerifyOtpState()
        setupListeners()
        startResendTimer()
    }

    private fun setupOtpFields() {
        otpFields.addAll(listOf(
            binding.etOtp1, binding.etOtp2, binding.etOtp3,
            binding.etOtp4, binding.etOtp5
        ))

        otpFields.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && index < otpFields.size - 1) {
                        otpFields[index + 1].requestFocus()
                    }
                    updateVerifyButtonState()
                }
            })

            editText.setOnKeyListener { _, keyCode, _ ->
                if (keyCode == android.view.KeyEvent.KEYCODE_DEL && editText.text.isEmpty() && index > 0) {
                    otpFields[index - 1].requestFocus()
                    return@setOnKeyListener true
                }
                false
            }
        }
    }

    private fun setupListeners() {
        binding.btnResend.setOnClickListener { resendOtp() }

        binding.btnVerify.setOnClickListener {
            val otp = getOtpCode()
            if (otp.length == 5) {
                enteredOtp = otp
                viewModel.verifyOtp(otp)
            } else {
                Toast.makeText(requireContext(), resourceProvider.getString(R.string.err_otp_incomplete), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeVerifyOtpState() {
        viewModel.verifyOtpState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.btnVerify.isEnabled = false
                    binding.btnVerify.text = resourceProvider.getString(R.string.btn_verifying)
                }
                is Resource.Success -> {
                    binding.btnVerify.isEnabled = true
                    binding.btnVerify.text = resourceProvider.getString(R.string.btn_verify_code)
                    Toast.makeText(requireContext(), resourceProvider.getString(R.string.toast_otp_verified), Toast.LENGTH_SHORT).show()

                    // FIX: Safely navigate with bundle
                    try {
                        val bundle = Bundle().apply {
                            putString("otp", enteredOtp) // Use hardcoded key to avoid resource issues
                        }
                        findNavController().navigate(R.id.nav_forget_password_three, bundle)
                    } catch (e: Exception) {
                        Log.e("ForgetPasswordTwo", "Navigation error: ${e.message}", e)
                        Toast.makeText(requireContext(), "Navigation error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
                is Resource.Error -> {
                    binding.btnVerify.isEnabled = true
                    binding.btnVerify.text = resourceProvider.getString(R.string.btn_verify_code)
                    val errorMsg = result.message ?: resourceProvider.getString(R.string.err_invalid_otp)
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun getOtpCode(): String = otpFields.joinToString("") { it.text.toString() }

    private fun updateVerifyButtonState() {
        val enabled = getOtpCode().length == 5
        binding.btnVerify.isEnabled = enabled
        binding.btnVerify.backgroundTintList = try {
            if (enabled) requireContext().getColorStateList(R.color.btn_primary)
            else requireContext().getColorStateList(R.color.disabled_button)
        } catch (e: Exception) {
            null // Fallback if color resources don't exist
        }
    }

    private fun startResendTimer() {
        binding.btnResend.isEnabled = false
        countDownTimer = object : CountDownTimer(60_000, 1_000) {
            override fun onTick(millisUntilFinished: Long) {
                try {
                    binding.tvResendTimer.text = resourceProvider.getString(R.string.resend_in_format, millisUntilFinished / 1_000)
                } catch (e: Exception) {
                    binding.tvResendTimer.text = "${millisUntilFinished / 1_000} seconds"
                }
            }
            override fun onFinish() {
                binding.btnResend.isEnabled = true
                binding.tvResendTimer.text = ""
            }
        }.start()
    }

    private fun resendOtp() {
        Toast.makeText(requireContext(), resourceProvider.getString(R.string.btn_sending), Toast.LENGTH_SHORT).show()
        otpFields.forEach { it.setText("") }
        otpFields[0].requestFocus()
        startResendTimer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        _binding = null
    }
}