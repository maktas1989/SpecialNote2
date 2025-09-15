package com.firsatbilisim.specialnote2kmm.utils

import android.content.Context
import android.widget.Toast

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual open class MessageDisplay(
    private val context: Context
) {
    actual fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
}