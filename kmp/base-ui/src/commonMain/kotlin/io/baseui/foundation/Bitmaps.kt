package io.baseui.foundation

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Promises that the pixels of this bitmap no longer change, so that drawing it is cheap.
 *
 * On iOS and the desktop, Compose turns the bitmap into a Skia image each time it is drawn. Skia copies the pixels of a
 * bitmap that may still change, and then uploads the copy to the GPU again, every frame. It shares those of a frozen one
 * and keeps it on the GPU.
 */
internal expect fun ImageBitmap.freeze()
