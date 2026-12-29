package org.fossify.messages.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.underlineText
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.value
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.R
import org.fossify.messages.databinding.ActivityTelegramForwardingBinding
import org.fossify.messages.extensions.config
import org.fossify.messages.helpers.TelegramApi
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
        val primaryColor = getProperPrimaryColor()
        binding.telegramDetectChat.apply {
            underlineText()
            setTextColor(primaryColor)
        }
        binding.telegramSendTest.apply {
            underlineText()
            setTextColor(primaryColor)
        }
    }

    private fun setupFields() = binding.apply {
        telegramEnabledSwitch.isChecked = config.telegramForwardingEnabled
        telegramOnlyCodesSwitch.isChecked = config.telegramOnlyCodes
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
        telegramTokenEdittext.addTextChangedListener(simpleTextWatcher {
            config.telegramBotToken = telegramTokenEdittext.value
            updateActionAvailability()
        })
        telegramChatEdittext.addTextChangedListener(simpleTextWatcher {
            config.telegramChatId = telegramChatEdittext.value
            updateActionAvailability()
        })
        telegramDetectChat.setOnClickListener { detectChat() }
        telegramSendTest.setOnClickListener { sendTestMessage() }
        updateActionAvailability()
    }

    private fun updateActionAvailability() = binding.apply {
        val enabled = config.telegramForwardingEnabled
        val hasToken = config.telegramBotToken.isNotBlank()
        val hasChatId = config.telegramChatId.isNotBlank()
        telegramDetectChat.isEnabled = enabled && hasToken
        telegramDetectChat.alpha = if (telegramDetectChat.isEnabled) 1f else DISABLED_ALPHA
        telegramSendTest.isEnabled = enabled && hasToken && hasChatId
        telegramSendTest.alpha = if (telegramSendTest.isEnabled) 1f else DISABLED_ALPHA
    }

    private fun detectChat() {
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
