package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.common

import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

internal fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}
