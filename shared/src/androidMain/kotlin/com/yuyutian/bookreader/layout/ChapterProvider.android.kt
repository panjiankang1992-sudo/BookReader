package com.yuyutian.bookreader.layout

/**
 * Android ChapterProvider implementation
 */
actual class ChapterProvider {
    actual var viewWidth: Float = 0f
    actual var viewHeight: Float = 0f
    actual var visibleWidth: Float = 0f
    actual var visibleHeight: Float = 0f
    actual var paddingLeft: Float = 0f
    actual var paddingTop: Float = 0f
    actual var paddingRight: Float = 0f
    actual var paddingBottom: Float = 0f
    actual var lineSpacingExtra: Float = 1.2f
    actual var paragraphSpacing: Int = 8
    actual var titleTopSpacing: Int = 16
    actual var titleBottomSpacing: Int = 8
    actual var indentCharWidth: Float = 16f
    actual var doublePage: Boolean = false

    actual val visibleRight: Float get() = paddingLeft + visibleWidth
    actual val visibleBottom: Float get() = paddingTop + visibleHeight

    actual companion object {
        actual var instance: ChapterProvider = ChapterProvider()

        actual fun init(
            viewWidth: Float,
            viewHeight: Float,
            paddingLeft: Float,
            paddingTop: Float,
            paddingRight: Float,
            paddingBottom: Float
        ) {
            instance = ChapterProvider().apply {
                this.viewWidth = viewWidth
                this.viewHeight = viewHeight
                this.paddingLeft = paddingLeft
                this.paddingTop = paddingTop
                this.paddingRight = paddingRight
                this.paddingBottom = paddingBottom
                this.visibleWidth = viewWidth - paddingLeft - paddingRight
                this.visibleHeight = viewHeight - paddingTop - paddingBottom
            }
        }
    }
}
