package org.fossify.messages.adapters

import android.text.TextUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import org.fossify.commons.extensions.getProperBackgroundColor
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.setupViewBackground
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.commons.models.SimpleContact
import org.fossify.messages.activities.SimpleActivity
import org.fossify.messages.databinding.ItemTelegramContactBinding

class TelegramContactsAdapter(
    private val activity: SimpleActivity,
    private var contacts: ArrayList<SimpleContact>,
    private val isContactSelected: (SimpleContact) -> Boolean,
    private val onToggle: (SimpleContact) -> Unit
) : RecyclerView.Adapter<TelegramContactsAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemTelegramContactBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTelegramContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val contact = contacts[position]
        with(holder.binding) {
            root.setupViewBackground(activity)
            val textColor = activity.getProperTextColor()
            telegramContactName.text = contact.name
            telegramContactName.setTextColor(textColor)
            telegramContactNumber.text = TextUtils.join(", ", contact.phoneNumbers.map { it.normalizedNumber })
            telegramContactNumber.setTextColor(textColor)
            telegramContactCheckbox.setColors(
                textColor,
                activity.getProperPrimaryColor(),
                activity.getProperBackgroundColor()
            )
            telegramContactCheckbox.isChecked = isContactSelected(contact)
            root.setOnClickListener { onToggle(contact) }
            SimpleContactsHelper(activity).loadContactImage(
                contact.photoUri,
                telegramContactImage,
                contact.name
            )
        }
    }

    override fun getItemCount() = contacts.size

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        if (!activity.isDestroyed && !activity.isFinishing) {
            Glide.with(activity).clear(holder.binding.telegramContactImage)
        }
    }

    fun updateContacts(newContacts: ArrayList<SimpleContact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }
}
