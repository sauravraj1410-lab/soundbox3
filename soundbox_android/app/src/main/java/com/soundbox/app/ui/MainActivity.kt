package com.soundbox.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.soundbox.app.R
import com.soundbox.app.controller.SmsReceiverController
import com.soundbox.app.data.SettingsRepository
import com.soundbox.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var historyAdapter: HistoryAdapter
    private var isBindingUi = true

    private val viewModel: MainViewModel by viewModels()

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grantResults ->
        val allGranted = requiredRuntimePermissions().all { permission ->
            grantResults[permission] == true || hasPermission(permission)
        }

        if (allGranted) {
            enableSoundbox()
            updateStatusText()
        } else {
            binding.switchSoundbox.isChecked = false
            disableSoundbox()
            Toast.makeText(this, R.string.permissions_required, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingsRepository = SettingsRepository(this)
        historyAdapter = HistoryAdapter()

        setupToolbar()
        setupRecyclerView()
        setupLanguageSpinner()
        bindStoredValues()
        setupListeners()
        observeHistory()

        isBindingUi = false
        updateStatusText()
    }

    private fun setupToolbar() {
        binding.toolbar.title = getString(R.string.app_name)
    }

    private fun setupRecyclerView() {
        binding.recyclerHistory.layoutManager = LinearLayoutManager(this)
        binding.recyclerHistory.adapter = historyAdapter
    }

    private fun setupLanguageSpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.language_options,
            android.R.layout.simple_spinner_item,
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = adapter
    }

    private fun bindStoredValues() {
        binding.switchSoundbox.isChecked = settingsRepository.isSoundboxEnabled()
        binding.switchLoudMode.isChecked = settingsRepository.isLoudModeEnabled()
        binding.editBackendUrl.setText(settingsRepository.getBackendUrl())
        binding.editApiKey.setText(settingsRepository.getApiKey())
        binding.spinnerLanguage.setSelection(
            if (settingsRepository.getLanguage() == SettingsRepository.LANGUAGE_HINDI) 1 else 0,
        )
    }

    private fun setupListeners() {
        binding.switchSoundbox.setOnCheckedChangeListener { _, isChecked ->
            if (isBindingUi) {
                return@setOnCheckedChangeListener
            }

            if (isChecked) {
                if (allRuntimePermissionsGranted()) {
                    enableSoundbox()
                } else {
                    requestRequiredPermissions()
                }
            } else {
                disableSoundbox()
            }
            updateStatusText()
        }

        binding.switchLoudMode.setOnCheckedChangeListener { _, isChecked ->
            if (!isBindingUi) {
                settingsRepository.setLoudModeEnabled(isChecked)
            }
        }

        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long,
            ) {
                if (isBindingUi) {
                    return
                }
                val language = if (position == 1) {
                    SettingsRepository.LANGUAGE_HINDI
                } else {
                    SettingsRepository.LANGUAGE_ENGLISH
                }
                settingsRepository.setLanguage(language)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        binding.buttonSaveConfig.setOnClickListener {
            settingsRepository.setBackendUrl(binding.editBackendUrl.text?.toString().orEmpty())
            settingsRepository.setApiKey(binding.editApiKey.text?.toString().orEmpty())
            updateStatusText()
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show()
        }

        binding.buttonGrantPermissions.setOnClickListener {
            requestRequiredPermissions()
        }
    }

    private fun observeHistory() {
        viewModel.history.observe(this) { transactions ->
            historyAdapter.submitList(transactions)
            binding.textEmptyHistory.visibility = if (transactions.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    private fun enableSoundbox() {
        settingsRepository.setSoundboxEnabled(true)
        SmsReceiverController.setEnabled(this, true)
        if (!binding.switchSoundbox.isChecked) {
            binding.switchSoundbox.isChecked = true
        }
    }

    private fun disableSoundbox() {
        settingsRepository.setSoundboxEnabled(false)
        SmsReceiverController.setEnabled(this, false)
    }

    private fun updateStatusText() {
        binding.textStatus.text = when {
            !settingsRepository.isSoundboxEnabled() -> getString(R.string.status_off)
            !allRuntimePermissionsGranted() -> getString(R.string.status_permissions_missing)
            !settingsRepository.hasServerConfiguration() -> getString(R.string.status_local_only)
            else -> getString(R.string.status_on)
        }
    }

    private fun requestRequiredPermissions() {
        val missingPermissions = requiredRuntimePermissions()
            .filterNot(::hasPermission)
            .toTypedArray()

        if (missingPermissions.isEmpty()) {
            enableSoundbox()
            updateStatusText()
            return
        }

        permissionsLauncher.launch(missingPermissions)
    }

    private fun allRuntimePermissionsGranted(): Boolean {
        return requiredRuntimePermissions().all(::hasPermission)
    }

    private fun requiredRuntimePermissions(): List<String> {
        return buildList {
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.READ_SMS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }
}
