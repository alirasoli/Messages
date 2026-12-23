package org.fossify.messages.dialogs

import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import org.fossify.commons.activities.BaseSimpleActivity
import org.fossify.commons.extensions.getAlertDialogBuilder
import org.fossify.commons.extensions.setupDialogStuff
import org.fossify.commons.extensions.showKeyboard
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.value
import org.fossify.messages.R
import org.fossify.messages.databinding.DialogAddSoftBlockedNumberBinding
import org.fossify.messages.extensions.addSoftBlockedNumber

class AddSoftBlockedNumberDialog(val activity: BaseSimpleActivity, val callback: (String) -> Unit) {
    init {
        val binding = DialogAddSoftBlockedNumberBinding.inflate(activity.layoutInflater)

        activity.getAlertDialogBuilder()
            .setTitle(R.string.add_blocked_number_in_messages_title)
            .setPositiveButton(org.fossify.commons.R.string.ok, null)
            .setNegativeButton(org.fossify.commons.R.string.cancel, null)
            .apply {
                activity.setupDialogStuff(binding.root, this) { alertDialog ->
                    alertDialog.showKeyboard(binding.addSoftBlockedNumberEdittext)
                    alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val number = binding.addSoftBlockedNumberEdittext.value.trim()
                        if (number.isEmpty()) {
                            activity.toast(R.string.empty_destination_address)
                            return@setOnClickListener
                        }
                        if (!activity.addSoftBlockedNumber(number)) {
                            activity.toast(R.string.blocked_in_messages_add_duplicate, Toast.LENGTH_LONG)
                            return@setOnClickListener
                        }
                        callback(number)
                        alertDialog.dismiss()
                    }
                }
            }
    }
}
