package com.mohamedrejeb.calf.ui.sheet

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalAbsoluteTonalElevation
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.unit.Dp
import com.mohamedrejeb.calf.ui.ForwardedCompositionLocals
import com.mohamedrejeb.calf.ui.navigation.IosBarEdgeInsets
import com.mohamedrejeb.calf.ui.utils.surfaceColorAtElevation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun AdaptiveBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    adaptiveSheetState: AdaptiveSheetState,
    sheetMaxWidth: Dp,
    sheetGesturesEnabled: Boolean,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    tonalElevation: Dp,
    scrimColor: Color,
    dragHandle: @Composable (() -> Unit)?,
    contentWindowInsets: @Composable () -> WindowInsets,
    properties: ModalBottomSheetProperties,
    content: @Composable ColumnScope.() -> Unit,
) {
    val compositionLocalContext = rememberUpdatedState(currentCompositionLocalContext)
    val currentUIViewController = LocalUIViewController.current
    val layoutDirection = LocalLayoutDirection.current

    val modifierState = rememberUpdatedState(modifier)
    val containerColorState = rememberUpdatedState(containerColor)
    val contentColorState = rememberUpdatedState(contentColor)
    val tonalElevationState = rememberUpdatedState(tonalElevation)
    val contentState = rememberUpdatedState(content)
    val onDismissRequestState = rememberUpdatedState(onDismissRequest)
    val sheetStateState = rememberUpdatedState(adaptiveSheetState)

    val presentationOptions = sheetPresentationOptions(
        state = adaptiveSheetState,
        hasDragHandle = dragHandle != null,
        sheetGesturesEnabled = sheetGesturesEnabled,
    )
    val grabberShownState = rememberUpdatedState(presentationOptions.showsGrabber)

    val isDark = isSystemInDarkTheme()

    val absoluteElevation = LocalAbsoluteTonalElevation.current + tonalElevation

    val containerColorAtElevation =
        surfaceColorAtElevation(
            color = containerColor,
            elevation = absoluteElevation
        )

    val sheetSafeArea = remember { mutableStateOf(IosBarEdgeInsets.Zero) }

    val sheetManager = remember(currentUIViewController) {
        BottomSheetManager(
            parentUIViewController = currentUIViewController,
            isDark = isDark,
            containerColor = containerColorAtElevation,
            onDismiss = {
                sheetStateState.value.onSheetGone()
                onDismissRequestState.value.invoke()
            },
            confirmValueChange = {
                sheetStateState.value.confirmValueChange(it)
            },
            onDetentChange = {
                sheetStateState.value.onDetentSelected(it)
            },
            onSafeAreaChange = { sheetSafeArea.value = it },
            content = {
                val sheetCompositionLocalContext = currentCompositionLocalContext

                ForwardedCompositionLocals(compositionLocalContext.value) {
                    CompositionLocalProvider(sheetCompositionLocalContext) {
                        // The surface fills the whole sheet, not just the content's height, so the
                        // sheet is one colour from the grabber to the bottom edge whatever the detent.
                        Surface(
                            color = containerColorState.value,
                            contentColor = contentColorState.value,
                            tonalElevation = tonalElevationState.value,
                            modifier = modifierState.value.fillMaxSize()
                        ) {
                            val insets = sheetContentInsets(
                                sheetSafeArea = sheetSafeArea.value,
                                grabberShown = grabberShownState.value,
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // Below the grabber, and out of what the sheet reaches under
                                    // (an iPhone Duo's vertical bar).
                                    .absolutePadding(left = insets.left, top = insets.top, right = insets.right),
                                content = contentState.value,
                            )
                        }
                    }
                }
            }
        )
    }

    /**
     * Update adaptive sheet state properties
     */

    LaunchedEffect(adaptiveSheetState, sheetManager) {
        adaptiveSheetState.iosSheetManager = sheetManager
    }

    /**
     * Update ios sheet manager properties
     */

    LaunchedEffect(sheetManager, presentationOptions) {
        sheetManager.applyPresentationOptions(presentationOptions)
    }

    LaunchedEffect(sheetManager, layoutDirection) {
        sheetManager.layoutDirection = layoutDirection
    }

    LaunchedEffect(sheetManager, isDark) {
        sheetManager.applyTheme(isDark)
    }

    LaunchedEffect(sheetManager, containerColorAtElevation) {
        sheetManager.applyContainerColor(containerColorAtElevation)
    }

    /**
     * Show sheet on init, at the value the state already holds
     */

    LaunchedEffect(adaptiveSheetState) {
        adaptiveSheetState.presentOnEnter()
    }

    /**
     * Hide sheet on dispose
     */

    DisposableEffect(Unit) {
        onDispose {
            sheetManager.hide()
            adaptiveSheetState.onSheetGone()
        }
    }
}