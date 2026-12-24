@file:OptIn(ExperimentalForeignApi::class, InternalCalfApi::class)

package com.mohamedrejeb.calf.ui.navigation

import com.mohamedrejeb.calf.core.InternalCalfApi
import com.mohamedrejeb.calf.ui.utils.isIOSVersionAtLeast
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGRectZero
import platform.UIKit.UIEdgeInsetsMake
import platform.UIKit.UINavigationController
import platform.UIKit.UIView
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

    @Test
    fun `the content stays in place with its safe area while the bar follows the scroll`() {
        val contentView = UIView(frame = CGRectZero.readValue())
        navigationController.navigationBar.prefersLargeTitles = true
        content.view.addSubview(contentView)
        contentView.setFrame(content.view.bounds)
        mirror.install(content)
        mirror.holdContent(contentView)

        // iOS 26 needs the content inside the scroll view for its scroll-edge effect.
        val container = if (isIOSVersionAtLeast(26)) mirror.scrollView else content.view
        assertEquals<UIView?>(container, contentView.superview)

        listOf(0f, 40f, 400f, 0f).forEach { scrolled ->
            layOut(insetAbove = 0.0)
            mirror.reportScrollOffset(scrolled)

            assertEquals(content.view.screenFrame(), contentView.screenFrame(), "scrolled by $scrolled")
            assertEquals(liveTopInset(), contentView.safeAreaInsets.useContents { top }, "scrolled by $scrolled")
        }
    }

    @Test
    fun `content taken in after a scroll stays in place`() {
        val contentView = UIView(frame = CGRectZero.readValue())
        navigationController.setNavigationBarHidden(true, animated = false)
        content.view.addSubview(contentView)
        contentView.setFrame(content.view.bounds)
        mirror.install(content)
        layOut(insetAbove = 0.0)
        mirror.reportScrollOffset(400f)
        assertEquals<UIView?>(content.view, contentView.superview)

        navigationController.setNavigationBarHidden(false, animated = false)
        mirror.holdContent(contentView)
        layOut(insetAbove = 0.0)

        assertEquals(content.view.screenFrame(), contentView.screenFrame())
        assertEquals(liveTopInset(), contentView.safeAreaInsets.useContents { top })
    }

    private fun UIView.screenFrame(): List<Double> =
        convertRect(bounds, toView = null).useContents { listOf(origin.x, origin.y, size.width, size.height) }
}

private const val MOMENTARY_INSET = 82.0
