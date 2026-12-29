package org.fossify.messages.adapters

import android.util.TypedValue
import android.view.Menu
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.SimpleItemAnimator
import org.fossify.commons.adapters.MyRecyclerViewListAdapter
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.commons.extensions.formatDateOrTime
import org.fossify.commons.extensions.getTextSize
import org.fossify.commons.extensions.shareTextIntent
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.views.MyRecyclerView
import org.fossify.messages.R
import org.fossify.messages.activities.SimpleActivity
import org.fossify.messages.databinding.ItemMessageBinding
import org.fossify.messages.databinding.ItemThreadDateTimeBinding
import org.fossify.messages.dialogs.SelectTextDialog
import org.fossify.messages.extensions.deleteBlockedMessages
import org.fossify.messages.extensions.isNumberBlockedInAndroid
import org.fossify.messages.extensions.isNumberSoftBlocked
import org.fossify.messages.extensions.removeSoftBlockedNumber
import org.fossify.messages.extensions.restoreBlockedMessages
import org.fossify.messages.helpers.BLOCK_REASON_KEYWORD
import org.fossify.messages.helpers.BLOCK_REASON_NUMBER
import org.fossify.messages.helpers.setupReceivedMessageBubble
import org.fossify.messages.models.BlockedMessage
import org.fossify.messages.models.BlockedThreadItem
import org.fossify.messages.models.BlockedThreadItem.DateHeader
import org.fossify.messages.models.BlockedThreadItem.MessageItem

@Suppress("TooManyFunctions")
class BlockedThreadAdapter(
    activity: SimpleActivity,
    recyclerView: MyRecyclerView,
    private val senderName: () -> String,
    private val senderPhotoUri: () -> String,
    private val onChanged: () -> Unit,
    itemClick: (Any) -> Unit,
) : MyRecyclerViewListAdapter<BlockedThreadItem>(
    activity = activity,
    recyclerView = recyclerView,
    diffUtil = BlockedThreadItemDiffCallback(),
    itemClick = itemClick
) {
    private var fontSize = activity.getTextSize()

    init {
        setupDragListener(true)
        setHasStableIds(true)
        (recyclerView.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
    }

    override fun getActionMenuId() = R.menu.cab_blocked_messages

    override fun prepareActionMode(menu: Menu) {
        val hasText = getSelectedItems().any { it.body.isNotEmpty() }
        menu.apply {
            findItem(R.id.cab_blocked_copy).isVisible = hasText
            findItem(R.id.cab_blocked_share).isVisible = isOneItemSelected() && hasText
            findItem(R.id.cab_blocked_select_text).isVisible = isOneItemSelected() && hasText
        }
    }

    override fun actionItemPressed(id: Int) {
        if (selectedKeys.isEmpty()) {
            return
        }

        when (id) {
            R.id.cab_blocked_copy -> copyText()
            R.id.cab_blocked_share -> shareText()
            R.id.cab_blocked_select_text -> selectText()
            R.id.cab_blocked_restore -> restoreSelected()
            R.id.cab_blocked_delete -> askConfirmDelete()
            R.id.cab_blocked_select_all -> selectAll()
        }
    }

    override fun getSelectableItemCount() = currentList.count { it is MessageItem }

    override fun getIsItemSelectable(position: Int) = currentList.getOrNull(position) is MessageItem

    override fun getItemSelectionKey(position: Int): Int? =
        (currentList.getOrNull(position) as? MessageItem)?.message?.id?.hashCode()

    override fun getItemKeyPosition(key: Int): Int =
        currentList.indexOfFirst { (it as? MessageItem)?.message?.id?.hashCode() == key }

    override fun onActionModeCreated() = Unit

    override fun onActionModeDestroyed() = Unit

    override fun getItemViewType(position: Int): Int =
        if (getItem(position) is DateHeader) VIEW_TYPE_DATE else VIEW_TYPE_MESSAGE

    override fun getItemId(position: Int): Long = when (val item = getItem(position)) {
        is MessageItem -> item.message.id
        is DateHeader -> -item.date.toLong()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = if (viewType == VIEW_TYPE_DATE) {
            ItemThreadDateTimeBinding.inflate(layoutInflater, parent, false)
        } else {
            ItemMessageBinding.inflate(layoutInflater, parent, false)
        }
        return BlockedThreadViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is DateHeader -> holder.bindView(item, allowSingleClick = false, allowLongClick = false) { itemView, _ ->
                ItemThreadDateTimeBinding.bind(itemView).apply {
                    threadDateTime.apply {
                        text = (item.date * 1000L).formatDateOrTime(
                            context = context,
                            hideTimeOnOtherDays = false,
                            showCurrentYear = false
                        )
                        setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
                        setTextColor(textColor)
                    }
                    threadSimIcon.beGone()
                    threadSimNumber.beGone()
                }
            }

            is MessageItem -> {
                val message = item.message
                holder.bindView(item, allowSingleClick = true, allowLongClick = true) { itemView, _ ->
                    ItemMessageBinding.bind(itemView).apply {
                        threadMessageHolder.isSelected = selectedKeys.contains(message.id.hashCode())
                        threadMessageBody.apply {
                            text = message.body.ifEmpty { "…" }
                            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
                            setOnClickListener { holder.viewClicked(item) }
                            setOnLongClickListener {
                                holder.viewLongClicked()
                                true
                            }
                        }
                        setupReceivedMessageBubble(
                            activity = activity,
                            senderName = senderName(),
                            senderPhotoUri = senderPhotoUri()
                        )
                        threadMessageMeta.apply {
                            beVisible()
                            text = getReasonText(message)
                            setTextColor(textColor)
                        }
                    }
                }
            }
        }
        bindViewHolder(holder)
    }

    fun updateItems(newItems: List<BlockedThreadItem>, scrollPosition: Int = -1) {
        val items = newItems.toMutableList()
        submitList(items) {
            if (scrollPosition != -1) {
                recyclerView.scrollToPosition(scrollPosition)
            }
        }
    }

    private fun getReasonText(message: BlockedMessage) = when (message.reason) {
        BLOCK_REASON_KEYWORD -> activity.getString(R.string.blocked_reason_keyword, message.matchedKeyword.orEmpty())
        BLOCK_REASON_NUMBER -> activity.getString(R.string.blocked_reason_number)
        else -> activity.getString(R.string.blocked_reason_unknown)
    }

    private fun getSelectedItems(): List<BlockedMessage> {
        return currentList.filterIsInstance<MessageItem>()
            .map { it.message }
            .filter { selectedKeys.contains(it.id.hashCode()) }
    }

    private fun copyText() {
        val text = getSelectedItems().map { it.body }.filter { it.isNotEmpty() }.joinToString("\n\n")
        if (text.isEmpty()) {
            return
        }
        activity.copyToClipboard(text)
        finishActMode()
    }

    private fun shareText() {
        val message = getSelectedItems().firstOrNull() ?: return
        if (message.body.isNotEmpty()) {
            activity.shareTextIntent(message.body)
        }
    }

    private fun selectText() {
        val message = getSelectedItems().firstOrNull() ?: return
        if (message.body.trim().isNotEmpty()) {
            SelectTextDialog(activity, message.body)
        }
    }

    private fun askConfirmDelete() {
        val itemsCnt = selectedKeys.size
        val items = resources.getQuantityString(R.plurals.delete_messages, itemsCnt, itemsCnt)
        val baseString = org.fossify.commons.R.string.deletion_confirmation
        val question = String.format(resources.getString(baseString), items)

        ConfirmationDialog(activity, question) {
            deleteSelected()
        }
    }

    private fun restoreSelected() {
        val selected = getSelectedItems()
        val restoreMessages = { beforeRestore: () -> Unit ->
            ensureBackgroundThread {
                beforeRestore()
                val restored = activity.restoreBlockedMessages(selected)
                activity.runOnUiThread {
                    val toastText = if (restored > 0) {
                        R.string.blocked_restored
                    } else {
                        org.fossify.commons.R.string.unknown_error_occurred
                    }
                    activity.toast(toastText)
                    finishAndReload()
                }
            }
        }

        val softBlockedAddresses = selected.map { it.address }.distinct().filter { activity.isNumberSoftBlocked(it) }
        if (softBlockedAddresses.isNotEmpty()) {
            ConfirmationDialog(
                activity = activity,
                message = activity.getString(R.string.unblock_restore_confirmation),
                positive = R.string.unblock_and_restore,
                negative = org.fossify.commons.R.string.cancel
            ) {
                restoreMessages {
                    softBlockedAddresses.forEach { activity.removeSoftBlockedNumber(it) }
                }
            }
            return
        }

        if (selected.any { activity.isNumberBlockedInAndroid(it.address) }) {
            activity.toast(R.string.blocked_number_android_restore)
            return
        }

        restoreMessages {}
    }

    private fun deleteSelected() {
        val ids = getSelectedItems().map { it.id }
        ensureBackgroundThread {
            activity.deleteBlockedMessages(ids)
            activity.runOnUiThread { finishAndReload() }
        }
    }

    private fun finishAndReload() {
        finishActMode()
        onChanged()
    }

    inner class BlockedThreadViewHolder(binding: androidx.viewbinding.ViewBinding) : ViewHolder(binding.root)

    companion object {
        private const val VIEW_TYPE_MESSAGE = 0
        private const val VIEW_TYPE_DATE = 1
    }
}

private class BlockedThreadItemDiffCallback : DiffUtil.ItemCallback<BlockedThreadItem>() {
    override fun areItemsTheSame(oldItem: BlockedThreadItem, newItem: BlockedThreadItem): Boolean {
        if (oldItem::class.java != newItem::class.java) return false
        return when (oldItem) {
            is MessageItem -> oldItem.message.id == (newItem as MessageItem).message.id
            is DateHeader -> oldItem.date == (newItem as DateHeader).date
        }
    }

    override fun areContentsTheSame(oldItem: BlockedThreadItem, newItem: BlockedThreadItem): Boolean {
        if (oldItem::class.java != newItem::class.java) return false
        return when (oldItem) {
            is MessageItem -> oldItem.message == (newItem as MessageItem).message
            is DateHeader -> true
        }
    }
}
