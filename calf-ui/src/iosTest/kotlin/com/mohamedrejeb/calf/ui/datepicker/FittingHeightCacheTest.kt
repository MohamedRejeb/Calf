@file:OptIn(ExperimentalForeignApi::class)

package com.mohamedrejeb.calf.ui.datepicker

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.UIKit.UICalendarView
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.UIKit.UILayoutPriorityFittingSizeLevel
import platform.UIKit.UILayoutPriorityRequired
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Against real UIKit on the simulator. `UICalendarView` answers a fitting-size question from the
 * width it was last laid out at, not from the width asked for: a calendar laid out at its default
 * 280pt width keeps reporting that layout's height for any width until it is laid out again.
 * The cache has to lay the view out at the requested width before asking.
 */
class FittingHeightCacheTest {

    private val width = 362.0

    /** The height UIKit gives a calendar that was laid out at [width], the reference. */
    private fun referenceHeight(): Double {
        val calendar = UICalendarView()
        calendar.setFrame(CGRectMake(0.0, 0.0, width, 0.0))
        calendar.layoutIfNeeded()
        return calendar.rawFittingHeight()
    }

    /** A calendar laid out at its own default width, the state `sizeToFit()` plus a refresh leaves. */
    private fun calendarLaidOutAtDefaultWidth(): UICalendarView = UICalendarView().apply {
        sizeToFit()
        layoutIfNeeded()
    }

    @Test
    fun `a calendar laid out at another width reports a stale height`() {
        val stale = calendarLaidOutAtDefaultWidth().rawFittingHeight()

        assertNotEquals(referenceHeight(), stale, "UIKit no longer reports a stale height; drop this test")
    }

    @Test
    fun `the cache lays the view out at the requested width before measuring`() {
        val cache = FittingHeightCache(calendarLaidOutAtDefaultWidth())

        assertEquals(referenceHeight(), cache.heightPoints(width.toFloat()))
    }

    @Test
    fun `the cache measures again for a new width`() {
        val calendar = UICalendarView()
        val cache = FittingHeightCache(calendar)
        cache.heightPoints(width.toFloat())

        val widerHeight = cache.heightPoints(WIDER_WIDTH.toFloat())

        assertEquals(WIDER_WIDTH, calendar.frame.useContents { size.width })
        assertEquals(calendar.rawFittingHeight(), widerHeight)
    }

    @Test
    fun `a calendar is laid out no wider than UIKit lays a month out`() {
        val calendar = UICalendarView()
        val month = calendar.sizeThatFits(CGSizeMake(Double.MAX_VALUE, Double.MAX_VALUE)).useContents { width }.toFloat()

        assertTrue(month < WIDE_SCREEN_WIDTH, "UIKit no longer caps a month's width; drop the cap")
        assertEquals(month, calendar.contentWidthPoints(WIDE_SCREEN_WIDTH))
        assertEquals(NARROW_WIDTH, calendar.contentWidthPoints(NARROW_WIDTH))
    }

    @Test
    fun `an inline date picker takes the width on offer and centres its own calendar`() {
        val picker = UIDatePicker().apply {
            datePickerMode = UIDatePickerMode.UIDatePickerModeDate
            preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleInline
        }

        assertEquals(WIDE_SCREEN_WIDTH, picker.contentWidthPoints(WIDE_SCREEN_WIDTH))
    }

    private fun UICalendarView.rawFittingHeight(): Double = systemLayoutSizeFittingSize(
        CGSizeMake(width, 0.0),
        withHorizontalFittingPriority = UILayoutPriorityRequired,
        verticalFittingPriority = UILayoutPriorityFittingSizeLevel,
    ).useContents { height }
}

private const val WIDER_WIDTH = 511.0
private const val WIDE_SCREEN_WIDTH = 800f
private const val NARROW_WIDTH = 300f
