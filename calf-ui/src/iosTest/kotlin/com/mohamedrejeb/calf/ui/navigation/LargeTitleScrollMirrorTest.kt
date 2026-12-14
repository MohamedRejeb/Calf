@file:OptIn(ExperimentalForeignApi::class, InternalCalfApi::class)

package com.mohamedrejeb.calf.ui.navigation

import com.mohamedrejeb.calf.core.InternalCalfApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIEdgeInsetsMake
import platform.UIKit.UINavigationController
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.additionalSafeAreaInsets
import platform.UIKit.navigationController
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The mirror in a real `UINavigationController` without a bar: which top inset the content gets
 * when the inset above it changes. An additional safe area on the navigation controller stands for
 * what UIKit reports above the content while an iPhone Duo unfolds. Runs on the iOS simulator.
 */
class LargeTitleScrollMirrorTest {
    private val content = UIViewController(nibName = null, bundle = null)
    private val navigationController = UINavigationController(rootViewController = content)
    private val window = UIWindow(frame = CGRectMake(0.0, 0.0, 390.0, 844.0)).apply {
        rootViewController = navigationController
    }
    private val mirror = LargeTitleScrollMirror(density = 1f, onSafeAreaInsetsChange = {})

    /** Lays the content out with [insetAbove] over it, the way its controller's layout pass does. */
    private fun layOut(insetAbove: Double) {
        navigationController.additionalSafeAreaInsets = UIEdgeInsetsMake(insetAbove, 0.0, 0.0, 0.0)
        window.hidden = false
        window.layoutIfNeeded()
        content.view.layoutIfNeeded()
        mirror.layout()
    }

    private fun liveTopInset(): Double = content.view.safeAreaInsets.useContents { top }

    @Test
    fun `without a bar an inset that was there for a moment is not kept`() {
        navigationController.setNavigationBarHidden(true, animated = false)
        mirror.install(content)

        layOut(insetAbove = MOMENTARY_INSET)
        assertEquals(MOMENTARY_INSET, mirror.contentTopInset(liveTopInset()))

        layOut(insetAbove = 0.0)
        assertEquals(0.0, liveTopInset())
        assertEquals(0.0, mirror.contentTopInset(liveTopInset()))
    }
}

private const val MOMENTARY_INSET = 82.0
