package org.fossify.messages.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.value
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.R
import org.fossify.messages.databinding.ActivityTelegramForwardingBinding
import org.fossify.messages.extensions.config
import org.fossify.messages.helpers.TelegramApi
import org.fossify.messages.helpers.TelegramContacts
import org.fossify.messages.helpers.TelegramForwarder

class TelegramForwardingActivity : SimpleActivity() {

    private val binding by viewBinding(ActivityTelegramForwardingBinding::inflate)

    private companion object {
        const val DISABLED_ALPHA = 0.4f
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setupEdgeToEdge(padBottomImeAndSystem = listOf(binding.telegramNestedScrollview))
        setupMaterialScrollListener(
            scrollingView = binding.telegramNestedScrollview,
            topAppBar = binding.telegramAppbar
        )
        setupFields()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.telegramAppbar, NavigationIcon.Arrow)
        updateTextColors(binding.telegramHolder)
        binding.telegramSendTest.setTextColor(getProperPrimaryColor())
        updateSelectedContactsSummary()
    }

    private fun updateSelectedContactsSummary() {
        val count = TelegramContacts.selectedContactCount(config.telegramSelectedContacts)
        binding.telegramSelectedContactsValue.text = if (count == 0) {
            getString(R.string.telegram_selected_contacts_none)
        } else {
            getString(R.string.telegram_selected_contacts_count, count)
        }
    }

    private fun setupFields() = binding.apply {
        telegramEnabledSwitch.isChecked = config.telegramForwardingEnabled
        telegramOnlyCodesSwitch.isChecked = config.telegramOnlyCodes
        telegramOnlySelectedContactsSwitch.isChecked = config.telegramOnlySelectedContacts
        telegramTokenEdittext.setText(config.telegramBotToken)
        telegramChatEdittext.setText(config.telegramChatId)

        telegramEnabledHolder.setOnClickListener {
            telegramEnabledSwitch.toggle()
        }
        telegramEnabledSwitch.setOnCheckedChangeListener { _, isChecked ->
            config.telegramForwardingEnabled = isChecked
            updateActionAvailability()
        }
        telegramOnlyCodesHolder.setOnClickListener {
            telegramOnlyCodesSwitch.toggle()
        }
        telegramOnlyCodesSwitch.setOnCheckedChangeListener { _, isChecked ->
            config.telegramOnlyCodes = isChecked
        }
        telegramOnlySelectedContactsHolder.setOnClickListener {
            telegramOnlySelectedContactsSwitch.toggle()
        }
        telegramOnlySelectedContactsSwitch.setOnCheckedChangeListener { _, isChecked ->
            config.telegramOnlySelectedContacts = isChecked
        }
        telegramSelectedContactsHolder.setOnClickListener {
            startActivity(Intent(this@TelegramForwardingActivity, TelegramContactsActivity::class.java))
        }
        telegramTokenEdittext.addTextChangedListener(simpleTextWatcher {
            config.telegramBotToken = telegramTokenEdittext.value
            updateActionAvailability()
        })
        telegramChatEdittext.addTextChangedListener(simpleTextWatcher {
            config.telegramChatId = telegramChatEdittext.value
            updateActionAvailability()
        })
        telegramChatLayout.setEndIconOnClickListener { detectChat() }
        telegramSendTest.setOnClickListener { sendTestMessage() }
        updateActionAvailability()
    }

    private fun updateActionAvailability() = binding.apply {
        val enabled = config.telegramForwardingEnabled
        val hasToken = config.telegramBotToken.isNotBlank()
        val hasChatId = config.telegramChatId.isNotBlank()
        telegramSendTest.isEnabled = enabled && hasToken && hasChatId
        telegramSendTest.alpha = if (telegramSendTest.isEnabled) 1f else DISABLED_ALPHA
    }

    private fun detectChat() {
        if (!config.telegramForwardingEnabled) {
            toast(R.string.telegram_forwarding_enable_first)
            return
        }
        val token = config.telegramBotToken.trim()
        if (token.isEmpty()) {
            toast(R.string.telegram_chat_id_required)
            return
        }
        ensureBackgroundThread {
            val result = TelegramApi.detectChatId(token)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                val chatId = result.chatId
                when {
                    result.error != null -> showErrorToast(result.error)
                    chatId == null -> toast(R.string.telegram_chat_not_found)
                    binding.telegramChatEdittext.value.isBlank() -> {
                        binding.telegramChatEdittext.setText(chatId)
                        toast(getString(R.string.telegram_chat_detected, chatId))
                    }
                    else -> toast(getString(R.string.telegram_chat_detected_kept, chatId))
                }
            }
        }
    }

    private fun sendTestMessage() {
        val token = config.telegramBotToken.trim()
        val chatId = config.telegramChatId.trim()
        if (token.isEmpty() || chatId.isEmpty()) return
        val appContext = applicationContext
        ensureBackgroundThread {
            val text = TelegramForwarder.composeTestMessage(appContext, chatId)
            val result = TelegramApi.sendMessage(token, chatId, text)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (result.success) {
                    toast(R.string.telegram_test_success)
                } else {
                    showErrorToast(getString(R.string.telegram_test_failed, result.error.orEmpty()))
                }
            }
        }
    }

    private fun simpleTextWatcher(onChanged: () -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: Editable?) = onChanged()
    }
}
