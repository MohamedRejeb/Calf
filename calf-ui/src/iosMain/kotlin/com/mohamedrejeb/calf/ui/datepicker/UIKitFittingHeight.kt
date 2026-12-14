@file:OptIn(ExperimentalForeignApi::class)

package com.mohamedrejeb.calf.ui.datepicker

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.UIKit.UICalendarView
import platform.UIKit.UILayoutPriorityFittingSizeLevel
import platform.UIKit.UILayoutPriorityRequired
import platform.UIKit.UIView
import kotlin.math.roundToInt

/**
 * Sizes an embedded UIKit [view] the way UIKit would: the width Compose gives it, and the height
 * the view needs at that width. A calendar does not grow taller when it gets wider (UIKit keeps an
 * inline calendar about 480pt tall on an iPhone and 490pt in regular width); scaling its height
 * with its width spread the day rows apart on a wide screen (an iPad, an open iPhone Duo: 644pt
 * instead of 490pt).
 *
 * A view that has a widest layout ([contentWidthPoints]) gets no more than that and is centred in
 * the width Compose gives. Without a bounded width the view gets its own preferred width.
 */
internal fun Modifier.uikitFittingHeight(view: UIView): Modifier {
    val fitting = FittingHeightCache(view)
    return layout { measurable, constraints ->
        val available = if (constraints.hasBoundedWidth)
            constraints.maxWidth
        else
            (view.preferredWidthPoints() * density).roundToInt().coerceAtLeast(constraints.minWidth)
        val width = (view.contentWidthPoints(available / density) * density).roundToInt()
        val height = (fitting.heightPoints(width / density) * density).roundToInt()
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        val placeable = measurable.measure(Constraints.fixed(width, height))
        layout(available, height) { placeable.place((available - width) / 2, 0) }
    }
}

/**
 * The width to lay this view out at when [availablePoints] are on offer. A `UICalendarView` lays a
 * month out no wider than its fitting width; in a wider frame it centres the month, and as its
 * pages are not clipped, the edge columns of the months beside it show next to it. `UIDatePicker`
 * keeps the calendar inside an inline picker at that width for the same reason.
 */
internal fun UIView.contentWidthPoints(availablePoints: Float): Float =
    if (this is UICalendarView) minOf(availablePoints, preferredWidthPoints().toFloat()) else availablePoints

/**
 * The fitting height of the last width asked for; UIKit's fitting pass is not free.
 *
 * The view is laid out at the requested width before it is asked. `UICalendarView` answers from
 * the width it was last laid out at, not from the width in the question: a calendar that was
 * laid out at its default 280pt width (after a `sizeToFit()` and a refresh, say) keeps reporting
 * that layout's height for every width until it is laid out again. The frame set here is
 * provisional, the host view gives the content its final frame when Compose places it.
 */
internal class FittingHeightCache(private val view: UIView) {
    private var width = Double.NaN
    private var height = 0.0

    fun heightPoints(widthPoints: Float): Double {
        val requested = widthPoints.toDouble()
        if (requested != width) {
            width = requested
            view.layOutAtWidth(requested)
            height = view.systemLayoutSizeFittingSize(
                // UILayoutFittingCompressedSize's height: the smallest height the view accepts.
                CGSizeMake(requested, 0.0),
                withHorizontalFittingPriority = UILayoutPriorityRequired,
                verticalFittingPriority = UILayoutPriorityFittingSizeLevel,
            ).useContents { height }
        }
        return height
    }
}

/** Lays the view out at [widthPoints], keeping its position and height, so it measures for that width. */
private fun UIView.layOutAtWidth(widthPoints: Double) {
    setFrame(frame.useContents { CGRectMake(origin.x, origin.y, widthPoints, size.height) })
    layoutIfNeeded()
}

private fun UIView.preferredWidthPoints(): Double =
    sizeThatFits(CGSizeMake(Double.MAX_VALUE, Double.MAX_VALUE)).useContents { width }
