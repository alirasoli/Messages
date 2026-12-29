package org.fossify.messages.activities

import android.content.res.ColorStateList
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.getBottomNavigationBackgroundColor
import org.fossify.commons.extensions.getMyContactsCursor
import org.fossify.commons.extensions.getProperBackgroundColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.R
import org.fossify.messages.adapters.BlockedThreadAdapter
import org.fossify.messages.databinding.ActivityBlockedThreadBinding
import org.fossify.messages.extensions.blockedMessagesDB
import org.fossify.messages.extensions.deleteBlockedMessagesFromAddresses
import org.fossify.messages.extensions.getBlockedMessagesFromAddresses
import org.fossify.messages.extensions.getNameAndPhotoFromPhoneNumber
import org.fossify.messages.extensions.getNameFromAddress
import org.fossify.messages.extensions.isNumberBlockedInAndroid
import org.fossify.messages.extensions.isNumberSoftBlocked
import org.fossify.messages.extensions.onScroll
import org.fossify.messages.extensions.removeSoftBlockedNumber
import org.fossify.messages.extensions.restoreBlockedMessages
import org.fossify.messages.helpers.BLOCKED_ADDRESS
import org.fossify.messages.helpers.MESSAGES_LIMIT
import org.fossify.messages.models.BlockedMessage
import org.fossify.messages.models.BlockedThreadItem
import org.fossify.messages.models.BlockedThreadItem.DateHeader
import org.fossify.messages.models.BlockedThreadItem.MessageItem

@Suppress("TooManyFunctions")
class BlockedThreadActivity : SimpleActivity() {
    private val binding by viewBinding(ActivityBlockedThreadBinding::inflate)
    private var address = ""
    private var senderName = ""
    private var senderPhotoUri = ""
    private var messages = ArrayList<BlockedMessage>()
    private var loadingOlderMessages = false
    private var allMessagesFetched = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        address = intent.getStringExtra(BLOCKED_ADDRESS).orEmpty()
        senderName = address
        binding.blockedThreadToolbar.title = address
        setupOptionsMenu()
        refreshMenuItems()

        setupEdgeToEdge(padBottomImeAndSystem = listOf(binding.blockedThreadMessagesList))
        setupMaterialScrollListener(
            scrollingView = binding.blockedThreadMessagesList,
            topAppBar = binding.blockedThreadAppbar
        )
        setupScrollListener()
        setupScrollToBottomFab()
        loadLatestMessages()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(
            topAppBar = binding.blockedThreadAppbar,
            navigationIcon = NavigationIcon.Arrow,
            topBarColor = getProperBackgroundColor()
        )
    }

    private fun setupOptionsMenu() {
        binding.blockedThreadToolbar.inflateMenu(R.menu.menu_blocked_thread)
        binding.blockedThreadToolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.blocked_thread_delete -> askConfirmDelete()
                R.id.blocked_thread_restore -> askConfirmRestore()
                else -> return@setOnMenuItemClickListener false
            }
            return@setOnMenuItemClickListener true
        }
    }

    private fun refreshMenuItems() {
        binding.blockedThreadToolbar.menu.apply {
            findItem(R.id.blocked_thread_delete).isVisible = messages.isNotEmpty()
            findItem(R.id.blocked_thread_restore).isVisible = messages.isNotEmpty()
        }
    }

    private fun setupScrollListener() {
        binding.blockedThreadMessagesList.onScroll(
            onScrolled = { _, _ ->
                tryLoadOlderMessages()
                val layoutManager =
                    binding.blockedThreadMessagesList.layoutManager as? LinearLayoutManager ?: return@onScroll
                val lastVisibleItemPosition = layoutManager.findLastCompletelyVisibleItemPosition()
                val itemCount = binding.blockedThreadMessagesList.adapter?.itemCount ?: 0
                val isCloseToBottom = lastVisibleItemPosition >= itemCount - SCROLL_TO_BOTTOM_FAB_LIMIT
                if (isCloseToBottom) {
                    binding.blockedScrollToBottomFab.hide()
                } else {
                    binding.blockedScrollToBottomFab.show()
                }
            },
            onScrollStateChanged = { newState ->
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    tryLoadOlderMessages()
                }
            }
        )
    }

    private fun setupScrollToBottomFab() {
        binding.blockedScrollToBottomFab.apply {
            backgroundTintList = ColorStateList.valueOf(getBottomNavigationBackgroundColor())
            applyColorFilter(getProperTextColor())
            setOnClickListener {
                val lastPosition = (binding.blockedThreadMessagesList.adapter?.itemCount ?: 0) - 1
                if (lastPosition >= 0) {
                    binding.blockedThreadMessagesList.smoothScrollToPosition(lastPosition)
                }
            }
        }
    }

    private fun loadLatestMessages() {
        ensureBackgroundThread {
            val name = getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true).use {
                getNameFromAddress(address, it)
            }
            val photoUri = getNameAndPhotoFromPhoneNumber(address).photoUri.orEmpty()
            val latestMessages = try {
                blockedMessagesDB.markSeen(address)
                blockedMessagesDB.getLatestForAddress(address, MESSAGES_LIMIT).reversed()
            } catch (_: RuntimeException) {
                emptyList()
            }

            runOnUiThread {
                senderName = name
                senderPhotoUri = photoUri
                binding.blockedThreadToolbar.title = name
                if (latestMessages.isEmpty()) {
                    finish()
                    return@runOnUiThread
                }

                messages = ArrayList(latestMessages)
                allMessagesFetched = latestMessages.size < MESSAGES_LIMIT
                loadingOlderMessages = false
                refreshMenuItems()
                updateThreadItems(scrollToBottom = true)
            }
        }
    }

    private fun askConfirmDelete() {
        ConfirmationDialog(this, getString(R.string.delete_whole_conversation_confirmation)) {
            ensureBackgroundThread {
                try {
                    deleteBlockedMessagesFromAddresses(listOf(address))
                } catch (_: RuntimeException) {
                }
                runOnUiThread { finish() }
            }
        }
    }

    private fun askConfirmRestore() {
        ensureBackgroundThread {
            val blockedMessages = try {
                getBlockedMessagesFromAddresses(listOf(address))
            } catch (_: RuntimeException) {
                emptyList()
            }
            if (blockedMessages.isEmpty()) {
                return@ensureBackgroundThread
            }

            runOnUiThread {
                if (isNumberSoftBlocked(address)) {
                    ConfirmationDialog(
                        activity = this,
                        message = getString(R.string.unblock_restore_confirmation),
                        positive = R.string.unblock_and_restore,
                        negative = org.fossify.commons.R.string.cancel
                    ) {
                        restoreConversation(blockedMessages) { removeSoftBlockedNumber(address) }
                    }
                } else if (isNumberBlockedInAndroid(address)) {
                    toast(R.string.blocked_number_android_restore)
                } else {
                    restoreConversation(blockedMessages) {}
                }
            }
        }
    }

    private fun restoreConversation(blockedMessages: List<BlockedMessage>, beforeRestore: () -> Unit) {
        ensureBackgroundThread {
            beforeRestore()
            val restored = try {
                restoreBlockedMessages(blockedMessages)
            } catch (_: RuntimeException) {
                0
            }
            runOnUiThread {
                val toastText = if (restored > 0) {
                    R.string.blocked_restored
                } else {
                    org.fossify.commons.R.string.unknown_error_occurred
                }
                toast(toastText)
                finish()
            }
        }
    }

    private fun loadOlderMessages() {
        if (messages.isEmpty() || allMessagesFetched || loadingOlderMessages) {
            return
        }
        loadingOlderMessages = true
        val oldest = messages.first()
        ensureBackgroundThread {
            val olderMessages = try {
                blockedMessagesDB.getForAddressBefore(address, oldest.date, oldest.id, MESSAGES_LIMIT)
            } catch (_: RuntimeException) {
                emptyList()
            }

            runOnUiThread {
                loadingOlderMessages = false
                if (olderMessages.isEmpty()) {
                    allMessagesFetched = true
                    return@runOnUiThread
                }

                val combined = ArrayList<BlockedMessage>(olderMessages.size + messages.size)
                combined.addAll(olderMessages.reversed())
                combined.addAll(messages)
                messages = combined
                updateThreadItems(scrollToBottom = false)
            }
        }
    }

    private fun tryLoadOlderMessages() {
        val layoutManager =
            binding.blockedThreadMessagesList.layoutManager as? LinearLayoutManager ?: return
        if (layoutManager.findFirstVisibleItemPosition() <= PREFETCH_THRESHOLD) {
            loadOlderMessages()
        }
    }

    private fun getOrCreateAdapter(): BlockedThreadAdapter {
        var adapter = binding.blockedThreadMessagesList.adapter as? BlockedThreadAdapter
        if (adapter == null) {
            adapter = BlockedThreadAdapter(
                activity = this,
                recyclerView = binding.blockedThreadMessagesList,
                senderName = { senderName },
                senderPhotoUri = { senderPhotoUri },
                onChanged = { loadLatestMessages() },
                itemClick = {}
            )
            binding.blockedThreadMessagesList.adapter = adapter
        }
        return adapter
    }

    private fun updateThreadItems(scrollToBottom: Boolean) {
        val items = buildThreadItems()
        val scrollPosition = if (scrollToBottom) items.lastIndex else -1
        getOrCreateAdapter().updateItems(items, scrollPosition)
    }

    private fun buildThreadItems(): List<BlockedThreadItem> {
        val items = ArrayList<BlockedThreadItem>()
        var prevDateTime = 0
        messages.forEach { message ->
            val date = (message.date / 1000).toInt()
            if (date - prevDateTime > MIN_DATE_TIME_DIFF_SECS) {
                items.add(DateHeader(date))
                prevDateTime = date
            }
            items.add(MessageItem(message))
        }
        return items
    }

    companion object {
        private const val MIN_DATE_TIME_DIFF_SECS = 300
        private const val PREFETCH_THRESHOLD = 45
        private const val SCROLL_TO_BOTTOM_FAB_LIMIT = 20
    }
}
