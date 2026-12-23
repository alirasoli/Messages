package org.fossify.messages.extensions

import android.content.Context
import android.telephony.PhoneNumberUtils
import org.fossify.commons.extensions.getBlockedNumbers
import org.fossify.commons.extensions.isNumberBlocked
import org.fossify.commons.extensions.isPhoneNumber
import org.fossify.commons.extensions.trimToComparableNumber
import org.fossify.commons.models.BlockedNumber
import org.fossify.messages.interfaces.SoftBlockedNumbersDao
import org.fossify.messages.models.SoftBlockedNumber

val Context.softBlockedNumbersDB: SoftBlockedNumbersDao
    get() = getMessagesDB().SoftBlockedNumbersDao()

fun String.toComparableBlockedNumber(): String = trimToComparableNumber()

fun Context.getSoftBlockedNumbers(): List<SoftBlockedNumber> {
    return try {
        softBlockedNumbersDB.getAll()
    } catch (_: Exception) {
        emptyList()
    }
}

fun Context.addSoftBlockedNumber(number: String): Boolean {
    val trimmed = number.trim()
    if (trimmed.isEmpty()) {
        return false
    }

    val normalized = if (trimmed.isPhoneNumber()) {
        PhoneNumberUtils.normalizeNumber(trimmed)
    } else {
        trimmed
    }
    val comparable = normalized.toComparableBlockedNumber()
    return try {
        softBlockedNumbersDB.insert(
            SoftBlockedNumber(
                number = trimmed,
                normalizedNumber = normalized,
                numberToCompare = comparable
            )
        ) != -1L
    } catch (_: Exception) {
        false
    }
}

fun Context.removeSoftBlockedNumber(number: String) {
    val normalized = if (number.isPhoneNumber()) {
        PhoneNumberUtils.normalizeNumber(number)
    } else {
        number
    }
    try {
        softBlockedNumbersDB.deleteByComparableNumber(normalized.trimToComparableNumber())
    } catch (_: Exception) {
    }
}

fun Context.removeSoftBlockedNumberById(id: Long) {
    try {
        softBlockedNumbersDB.deleteById(id)
    } catch (_: Exception) {
    }
}

fun Context.isNumberSoftBlocked(
    number: String,
    softBlockedNumbers: List<SoftBlockedNumber> = getSoftBlockedNumbers(),
): Boolean {
    if (softBlockedNumbers.isEmpty()) {
        return false
    }

    val comparable = number.trimToComparableNumber()
    val stripped = PhoneNumberUtils.stripSeparators(number)
    return softBlockedNumbers.any {
        comparable == it.numberToCompare ||
            comparable == it.normalizedNumber ||
            stripped == it.normalizedNumber
    }
}

fun Context.isNumberBlockedForMessages(
    number: String,
    softBlockedNumbers: List<SoftBlockedNumber>,
    systemBlockedNumbers: ArrayList<BlockedNumber>,
): Boolean {
    return isNumberSoftBlocked(number, softBlockedNumbers) ||
        isNumberBlocked(number, systemBlockedNumbers)
}

fun Context.isNumberBlockedForMessages(number: String): Boolean {
    if (isNumberSoftBlocked(number)) {
        return true
    }
    return isNumberBlocked(number)
}

fun Context.isNumberBlockedInAndroid(number: String): Boolean {
    return isNumberBlocked(number, getBlockedNumbers())
}
