package org.fossify.messages.receivers

import android.content.Context
import android.net.Uri
import com.bumptech.glide.Glide
import com.klinker.android.send_message.MmsReceivedReceiver
import org.fossify.commons.extensions.baseConfig
import org.fossify.commons.extensions.getMyContactsCursor
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.helpers.ContactLookupResult
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.R
import org.fossify.messages.extensions.autoCopyVerificationCode
import org.fossify.messages.extensions.config
import org.fossify.messages.extensions.getConversations
import org.fossify.messages.extensions.getMMS
import org.fossify.messages.extensions.getLatestMMS
import org.fossify.messages.extensions.getNameFromAddress
import org.fossify.messages.extensions.insertOrUpdateConversation
import org.fossify.messages.extensions.isNumberBlockedForMessages
import org.fossify.messages.extensions.keepBlockedMessage
import org.fossify.messages.extensions.shouldUnarchive
import org.fossify.messages.extensions.showReceivedMessageNotification
import org.fossify.messages.extensions.updateConversationArchivedStatus
import org.fossify.messages.helpers.BLOCK_REASON_KEYWORD
import org.fossify.messages.helpers.BLOCK_REASON_NUMBER
import org.fossify.messages.helpers.BLOCK_REASON_UNKNOWN
import org.fossify.messages.helpers.ReceiverUtils.findBlockedKeyword
import org.fossify.messages.helpers.refreshConversations
import org.fossify.messages.helpers.refreshMessages
import org.fossify.messages.models.Message

class MmsReceiver : MmsReceivedReceiver() {

    private var blockedAddress: String? = null
    private var blockedReason: Int? = null

    override fun isAddressBlocked(context: Context, address: String): Boolean {
        blockedAddress = address
        val reason = getAddressBlockReason(context, address) ?: return false
        if (!context.config.keepBlockedMessages) return true

        blockedReason = reason
        return false
    }

    override fun isContentBlocked(context: Context, content: String): Boolean {
        val keyword = findBlockedKeyword(context, content, blockedAddress)
        val reason = blockedReason ?: if (keyword != null) BLOCK_REASON_KEYWORD else null
        if (reason == null) return false

        if (reason == BLOCK_REASON_KEYWORD && keyword != null) {
            // the message stays blocked, but its verification code is still copied
            context.autoCopyVerificationCode(content)
        }

        blockedAddress?.let { address ->
            context.keepBlockedMessage(address, content, System.currentTimeMillis(), -1, reason, keyword)
        }
        return true
    }

    private fun getAddressBlockReason(context: Context, address: String): Int? {
        if (context.isNumberBlockedForMessages(address)) return BLOCK_REASON_NUMBER
        if (context.baseConfig.blockUnknownNumbers) {
            val privateCursor = context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
            val result = SimpleContactsHelper(context).existsSync(address, privateCursor)
            if (result == ContactLookupResult.NotFound) return BLOCK_REASON_UNKNOWN
        }

        return null
    }

    override fun onMessageReceived(context: Context, messageUri: Uri?) {
        val mms = if (messageUri != null) {
            context.getMMS(messageUri)
        } else {
            context.getLatestMMS()
        } ?: return

        val address = mms.getSender()?.phoneNumbers?.firstOrNull()?.normalizedNumber ?: mms.senderPhoneNumber
        val size = context.resources.getDimension(R.dimen.notification_large_icon_size).toInt()
        ensureBackgroundThread {
            handleMmsMessage(context, mms, size, address)
        }
    }

    override fun onError(context: Context, error: String) {
        context.showErrorToast(context.getString(R.string.couldnt_download_mms))
    }

    private fun handleMmsMessage(
        context: Context,
        mms: Message,
        size: Int,
        address: String
    ) {
        val glideBitmap = try {
            Glide.with(context)
                .asBitmap()
                .load(mms.attachment!!.attachments.first().getUri())
                .centerCrop()
                .into(size, size)
                .get()
        } catch (e: Exception) {
            null
        }


        val senderName = context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true).use {
            context.getNameFromAddress(address, it)
        }

        context.showReceivedMessageNotification(
            messageId = mms.id,
            isMms = true,
            address = address,
            senderName = senderName,
            body = mms.body,
            threadId = mms.threadId,
            bitmap = glideBitmap
        )

        val conversation = context.getConversations(mms.threadId).firstOrNull() ?: return
        runCatching { context.insertOrUpdateConversation(conversation) }
        if (context.shouldUnarchive()) {
            context.updateConversationArchivedStatus(mms.threadId, false)
        }
        refreshMessages()
        refreshConversations()
    }
}
