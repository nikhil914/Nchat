package com.example.nchat.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.nchat.databinding.ActivityLoginBinding
import com.example.nchat.presentation.common.UiState
import com.example.nchat.presentation.main.MainActivity
import com.example.nchat.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeState()
    }

    private fun setupUI() {
        // Show/hide demo hint
        binding.tvDemoHint.isVisible = Constants.DEMO_MODE

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }
    }

    private fun attemptLogin() {
        val userId = binding.etUserId.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString() ?: ""

        binding.tilUserId.error = null
        binding.tilPassword.error = null
        binding.tvError.visibility = View.GONE

        if (userId.isBlank()) {
            binding.tilUserId.error = getString(com.example.nchat.R.string.login_error_empty_user)
            return
        }
        if (password.isBlank()) {
            binding.tilPassword.error = getString(com.example.nchat.R.string.login_error_empty_password)
            return
        }

        viewModel.login(userId, password)
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginState.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.btnLogin.isVisible = false
                            binding.progressBar.isVisible = true
                            binding.tvError.isVisible = false
                        }
                        is UiState.Success -> {
                            binding.btnLogin.isVisible = true
                            binding.progressBar.isVisible = false
                            if (state.data.userId.isNotBlank()) {
                                navigateToMain()
                            }
                        }
                        is UiState.Error -> {
                            binding.btnLogin.isVisible = true
                            binding.progressBar.isVisible = false
                            binding.tvError.isVisible = true
                            binding.tvError.text = state.message
                        }
                    }
                }
            }
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
