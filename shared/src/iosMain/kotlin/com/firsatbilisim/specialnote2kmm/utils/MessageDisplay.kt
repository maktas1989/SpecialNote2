package com.firsatbilisim.specialnote2kmm.utils

import platform.UIKit.*

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual open class MessageDisplay {
    actual fun showToast(message: String) {
        val alert = UIAlertController.alertControllerWithTitle(
            title = "iOS Dialog",
            message = message,
            preferredStyle = UIAlertControllerStyleAlert
        )
        alert.addAction(
            UIAlertAction.actionWithTitle("OK", UIAlertActionStyleDefault, null)
        )
        val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
        rootViewController?.presentViewController(alert, animated = true, completion = null)
    }
}
