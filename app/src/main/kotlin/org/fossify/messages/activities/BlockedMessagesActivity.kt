package org.fossify.messages.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.extensions.areSystemAnimationsEnabled
import org.fossify.commons.extensions.beGoneIf
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.normalizeString
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.R
import org.fossify.messages.adapters.BlockedConversationsAdapter
import org.fossify.messages.databinding.ActivityBlockedMessagesBinding
import org.fossify.messages.extensions.blockedMessagesDB
import org.fossify.messages.extensions.getBlockedConversations
import org.fossify.messages.extensions.purgeExpiredBlockedMessages
import org.fossify.messages.helpers.BLOCKED_ADDRESS
import org.fossify.messages.models.Conversation

@Suppress("TooManyFunctions")
class BlockedMessagesActivity : SimpleActivity() {
    override var isSearchBarEnabled = true

    private val binding by viewBinding(ActivityBlockedMessagesBinding::inflate)
    private var allConversations = ArrayList<Conversation>()
    private var lastSearchedText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupOptionsMenu()
        setupSearch()
        setupEdgeToEdge(padBottomImeAndSystem = listOf(binding.blockedList))
        setupMaterialScrollListener(
            scrollingView = binding.blockedList,
            topAppBar = binding.blockedMenu
        )
    }

    override fun onResume() {
        super.onResume()
        binding.blockedMenu.updateColors()
        binding.blockedPlaceholder.setTextColor(getProperTextColor())
        loadBlockedConversations()
    }

    private fun setupOptionsMenu() {
        binding.blockedMenu.requireToolbar().inflateMenu(R.menu.blocked_messages_menu)
        binding.blockedMenu.requireToolbar().setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.blocked_mark_all_read -> markAllAsRead()
                R.id.blocked_delete_all -> deleteAll()
                else -> return@setOnMenuItemClickListener false
            }
            return@setOnMenuItemClickListener true
        }
    }

    private fun setupSearch() {
        binding.blockedMenu.apply {
            toggleForceArrowBackIcon(true)
            onNavigateBackClickListener = { finish() }
            onSearchClosedListener = { searchTextChanged("") }
            onSearchTextChangedListener = { text -> searchTextChanged(text) }
            setupMenu()
        }
    }

    private fun loadBlockedConversations() {
        ensureBackgroundThread {
            val conversations = try {
                purgeExpiredBlockedMessages()
                getBlockedConversations()
            } catch (_: RuntimeException) {
                ArrayList()
            }

            runOnUiThread {
                allConversations = conversations
                updateOptionsMenu()
                applySearch(lastSearchedText)
            }
        }
    }

    private fun searchTextChanged(text: String) {
        if (text == lastSearchedText) {
            return
        }
        lastSearchedText = text
        applySearch(text)
    }

    private fun applySearch(text: String) {
        if (text.isEmpty()) {
            setupConversations(allConversations, searching = false)
            return
        }

        val source = allConversations
        ensureBackgroundThread {
            val matchingAddresses = try {
                blockedMessagesDB.getAddressesMatching("%$text%").toHashSet()
            } catch (_: RuntimeException) {
                HashSet()
            }
            val normalizedQuery = text.normalizeString()
            val filtered = source.filter { conversation ->
                matchingAddresses.contains(conversation.phoneNumber) ||
                    conversation.title.contains(text, true) ||
                    conversation.title.normalizeString().contains(normalizedQuery, true) ||
                    conversation.phoneNumber.contains(text, true) ||
                    conversation.snippet.contains(text, true)
            }

            runOnUiThread {
                if (text == lastSearchedText) {
                    setupConversations(ArrayList(filtered), searching = true)
                }
            }
        }
    }

    private fun updateOptionsMenu() {
        binding.blockedMenu.requireToolbar().menu.apply {
            findItem(R.id.blocked_delete_all).isVisible = allConversations.isNotEmpty()
            findItem(R.id.blocked_mark_all_read).isVisible = allConversations.any { !it.read }
        }
    }

    private fun markAllAsRead() {
        ensureBackgroundThread {
            try {
                blockedMessagesDB.markAllSeen()
            } catch (_: RuntimeException) {
            }
            runOnUiThread {
                loadBlockedConversations()
            }
        }
    }

    private fun deleteAll() {
        ConfirmationDialog(
            activity = this,
            message = "",
            messageId = R.string.blocked_delete_all_confirmation,
            positive = org.fossify.commons.R.string.yes,
            negative = org.fossify.commons.R.string.no
        ) {
            ensureBackgroundThread {
                try {
                    blockedMessagesDB.deleteAll()
                } catch (_: RuntimeException) {
                }
                runOnUiThread {
                    loadBlockedConversations()
                }
            }
        }
    }

    private fun getOrCreateConversationsAdapter(): BlockedConversationsAdapter {
        var currAdapter = binding.blockedList.adapter
        if (currAdapter == null) {
            currAdapter = BlockedConversationsAdapter(
                activity = this,
                recyclerView = binding.blockedList,
                onRefresh = { notifyDatasetChanged() },
                onChanged = { loadBlockedConversations() },
                itemClick = { handleConversationClick(it) }
            )

            binding.blockedList.adapter = currAdapter
            if (areSystemAnimationsEnabled) {
                binding.blockedList.scheduleLayoutAnimation()
            }
        }
        return currAdapter as BlockedConversationsAdapter
    }

    private fun setupConversations(conversations: ArrayList<Conversation>, searching: Boolean) {
        showOrHidePlaceholder(conversations.isEmpty(), searching)

        try {
            getOrCreateConversationsAdapter().updateConversations(conversations)
        } catch (_: RuntimeException) {
        }
    }

    private fun showOrHidePlaceholder(show: Boolean, searching: Boolean) {
        binding.blockedFastscroller.beGoneIf(show)
        binding.blockedPlaceholder.beVisibleIf(show)
        binding.blockedPlaceholder.setTextColor(getProperTextColor())
        binding.blockedPlaceholder.text = getString(
            if (searching) org.fossify.commons.R.string.no_items_found else R.string.blocked_no_messages
        )
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun notifyDatasetChanged() {
        getOrCreateConversationsAdapter().notifyDataSetChanged()
    }

    private fun handleConversationClick(any: Any) {
        Intent(this, BlockedThreadActivity::class.java).apply {
            val conversation = any as Conversation
            putExtra(BLOCKED_ADDRESS, conversation.phoneNumber)
            startActivity(this)
        }
    }
}
