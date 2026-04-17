package com.example.rku_studetnt

import android.graphics.Rect
import android.view.View
import android.view.ViewTreeObserver
import android.widget.ScrollView

/**
 * A helper class to handle keyboard-aware scrolling for forms wrapped in a ScrollView.
 */
object KeyboardScrollHelper {

    fun attach(scrollView: ScrollView, contentView: View) {
        // Add a focus change listener to all children to scroll when focused
        attachFocusListeners(contentView, scrollView)

        scrollView.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            private var previousHeight = 0
            private var originalPaddingBottom = contentView.paddingBottom
            private val r = Rect()

            override fun onGlobalLayout() {
                // Use the root view to get the true visible display frame
                scrollView.rootView.getWindowVisibleDisplayFrame(r)
                val screenHeight = scrollView.rootView.height
                
                // Height of keyboard is screenHeight - r.bottom
                val keypadHeight = screenHeight - r.bottom

                if (keypadHeight > screenHeight * 0.15) { // Keyboard is definitely visible
                    if (keypadHeight != previousHeight) {
                        // Dynamically update padding to allow scrolling very high
                        contentView.setPadding(
                            contentView.paddingLeft,
                            contentView.paddingTop,
                            contentView.paddingRight,
                            keypadHeight + (screenHeight * 0.1).toInt() // Extra space
                        )
                        
                        // Small delay to ensure the layout has updated with new padding
                        scrollView.postDelayed({
                            scrollToFocusedView(scrollView)
                        }, 100)
                    }
                } else if (previousHeight > screenHeight * 0.15) {
                    // Keyboard was hidden, reset padding
                    contentView.setPadding(
                        contentView.paddingLeft,
                        contentView.paddingTop,
                        contentView.paddingRight,
                        originalPaddingBottom
                    )
                }
                previousHeight = keypadHeight
            }
        })
    }

    private fun attachFocusListeners(view: View, scrollView: ScrollView) {
        if (view is android.widget.EditText) {
            view.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    scrollView.postDelayed({
                        scrollToFocusedView(scrollView)
                    }, 300) // Slightly longer delay for focus change
                }
            }
        } else if (view is android.view.ViewGroup) {
            for (i in 0 until view.childCount) {
                attachFocusListeners(view.getChildAt(i), scrollView)
            }
        }
    }

    private fun scrollToFocusedView(scrollView: ScrollView) {
        val focusedView = scrollView.findFocus() ?: return
        val rect = Rect()
        // Get bounds of the focused view relative to its parent
        focusedView.getDrawingRect(rect)
        // Offset bounds to be relative to the ScrollView
        scrollView.offsetDescendantRectToMyCoords(focusedView, rect)
        
        // Scroll so the focused view is positioned near the top of the viewport
        // This ensures the field below it (like a password field) is also likely visible
        val scrollTo = rect.top - 100 // 100 pixels from top
        scrollView.smoothScrollTo(0, Math.max(0, scrollTo))
    }
}
