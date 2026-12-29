package org.fossify.messages.helpers

import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.graphics.drawable.toDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.messages.R
import org.fossify.messages.databinding.ItemMessageBinding

fun ItemMessageBinding.setupReceivedMessageBubble(
    activity: BaseSimpleActivity,
    senderName: String,
    senderPhotoUri: String,
    onPhotoClick: (() -> Unit)? = null,
) {
    with(ConstraintSet()) {
        clone(threadMessageHolder)
        clear(threadMessageWrapper.id, ConstraintSet.END)
        connect(threadMessageWrapper.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
        applyTo(threadMessageHolder)
    }

    threadMessageSenderPhoto.apply {
        beVisible()
        isClickable = onPhotoClick != null
        setOnClickListener { onPhotoClick?.invoke() }
    }
    threadMessageMeta.beGone()

    threadMessageBody.apply {
        background = AppCompatResources.getDrawable(activity, R.drawable.item_received_background)
        setTextColor(activity.getProperTextColor())
        setLinkTextColor(activity.getProperPrimaryColor())
    }

    if (!activity.isFinishing && !activity.isDestroyed) {
        val contactLetterIcon = SimpleContactsHelper(activity).getContactLetterIcon(senderName)
        val placeholder = contactLetterIcon.toDrawable(activity.resources)

        val options = RequestOptions()
            .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
            .error(placeholder)
            .centerCrop()

        Glide.with(activity)
            .load(senderPhotoUri)
            .placeholder(placeholder)
            .apply(options)
            .apply(RequestOptions.circleCropTransform())
            .into(threadMessageSenderPhoto)
    }
}
