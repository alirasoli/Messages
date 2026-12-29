package org.fossify.messages.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.normalizeString
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.PERMISSION_READ_CONTACTS
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.commons.models.SimpleContact
import org.fossify.messages.R
import org.fossify.messages.adapters.TelegramContactsAdapter
import org.fossify.messages.databinding.ActivityTelegramContactsBinding
import org.fossify.messages.extensions.config
import org.fossify.messages.helpers.TelegramContacts

class TelegramContactsActivity : SimpleActivity() {

    private val binding by viewBinding(ActivityTelegramContactsBinding::inflate)
    private var allContacts = ArrayList<SimpleContact>()
    private var hasContactsPermission = false
    private lateinit var adapter: TelegramContactsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setupEdgeToEdge(padBottomImeAndSystem = listOf(binding.telegramContactsList))
        setupMaterialScrollListener(
            scrollingView = binding.telegramContactsList,
            topAppBar = binding.telegramContactsAppbar
        )
        setupAdapter()
        setupSearch()
        requestContacts()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.telegramContactsAppbar, NavigationIcon.Arrow)
        updateTextColors(binding.telegramContactsWrapper)
        binding.telegramContactsPermission.setTextColor(getProperPrimaryColor())
    }

    private fun setupAdapter() {
        adapter = TelegramContactsAdapter(
            activity = this,
            contacts = ArrayList(),
            isContactSelected = { contact ->
                TelegramContacts.isContactSelected(config.telegramSelectedContacts, contact)
            },
            onToggle = { contact ->
                toggleContact(contact)
            }
        )
        binding.telegramContactsList.adapter = adapter
    }

    private fun setupSearch() {
        binding.telegramContactsSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = filterContacts()
        })
        binding.telegramContactsPermission.setOnClickListener {
            requestContacts()
        }
    }

    private fun requestContacts() {
        handlePermission(PERMISSION_READ_CONTACTS) { granted ->
            hasContactsPermission = granted
            if (granted) {
                loadContacts()
            } else {
                showPermissionPlaceholder()
            }
        }
    }

    private fun loadContacts() {
        binding.telegramContactsPermission.beGone()
        SimpleContactsHelper(this).getAvailableContacts(false) { contacts ->
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                allContacts = contacts
                filterContacts()
            }
        }
    }

    private fun filterContacts() {
        val query = binding.telegramContactsSearch.text?.toString().orEmpty().trim()
        val normalizedQuery = query.normalizeString()
        val filtered = if (query.isEmpty()) {
            allContacts
        } else {
            ArrayList(allContacts.filter { contact ->
                contact.name.contains(query, true) ||
                    contact.name.normalizeString().contains(normalizedQuery, true) ||
                    contact.phoneNumbers.any { it.normalizedNumber.contains(query, true) }
            })
        }
        adapter.updateContacts(filtered)
        updatePlaceholder(filtered.isEmpty())
    }

    private fun updatePlaceholder(show: Boolean) {
        binding.telegramContactsPlaceholder.beVisibleIf(show)
        binding.telegramContactsPlaceholder.text = getString(
            if (hasContactsPermission) {
                org.fossify.commons.R.string.no_contacts_found
            } else {
                org.fossify.commons.R.string.no_access_to_contacts
            }
        )
        binding.telegramContactsList.beVisibleIf(!show)
        binding.telegramContactsPermission.beVisibleIf(show && !hasContactsPermission)
    }

    private fun showPermissionPlaceholder() {
        allContacts = ArrayList()
        adapter.updateContacts(ArrayList())
        updatePlaceholder(true)
    }

    private fun toggleContact(contact: SimpleContact) {
        val entries = config.telegramSelectedContacts
        val selected = TelegramContacts.isContactSelected(entries, contact)
        config.telegramSelectedContacts = TelegramContacts.setContactSelected(entries, contact, !selected)
        adapter.notifyDataSetChanged()
    }
}
