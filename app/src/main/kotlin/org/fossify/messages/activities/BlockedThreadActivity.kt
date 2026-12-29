package org.fossify.messages.activities

import android.content.res.ColorStateList
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.getBottomNavigationBackgroundColor
import org.fossify.commons.extensions.getMyContactsCursor
import org.fossify.commons.extensions.getProperBackgroundColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.adapters.BlockedThreadAdapter
import org.fossify.messages.databinding.ActivityBlockedThreadBinding
import org.fossify.messages.extensions.blockedMessagesDB
import org.fossify.messages.extensions.getNameAndPhotoFromPhoneNumber
import org.fossify.messages.extensions.getNameFromAddress
import org.fossify.messages.extensions.onScroll
import org.fossify.messages.helpers.BLOCKED_ADDRESS
import org.fossify.messages.helpers.MESSAGES_LIMIT
import org.fossify.messages.models.BlockedMessage
import org.fossify.messages.models.BlockedThreadItem
import org.fossify.messages.models.BlockedThreadItem.DateHeader
import org.fossify.messages.models.BlockedThreadItem.MessageItem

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
                updateThreadItems(scrollToBottom = true)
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
