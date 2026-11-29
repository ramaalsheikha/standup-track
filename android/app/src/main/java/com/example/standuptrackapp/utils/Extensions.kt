package com.example.standuptrackapp.utils

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.standuptrackapp.R

// Toast Extensions
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Fragment.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    requireContext().showToast(message, duration)
}

// View Extensions
fun View.visible() {
    visibility = View.VISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.isVisible(): Boolean {
    return visibility == View.VISIBLE
}

// Keyboard Extensions
fun Fragment.hideKeyboard() {
    view?.let { activity?.hideKeyboard(it) }
}

fun Context.hideKeyboard(view: View) {
    val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
}

fun Fragment.showKeyboard(view: View) {
    val inputMethodManager = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
}

// String Extensions
fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.isValidPassword(): Boolean {
    // At least 6 characters, contains letter and number
    if (this.length < 6) return false
    val hasLetter = this.any { it.isLetter() }
    val hasDigit = this.any { it.isDigit() }
    return hasLetter && hasDigit
}

fun String.capitalizeWords(): String {
    return split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

// Resource Extensions
fun <T> Resource<T>.onSuccess(action: (T) -> Unit): Resource<T> {
    if (this is Resource.Success) {
        data?.let(action)
    }
    return this
}

fun <T> Resource<T>.onError(action: (String) -> Unit): Resource<T> {
    if (this is Resource.Error) {
        message?.let(action)
    }
    return this
}

fun <T> Resource<T>.onLoading(action: () -> Unit): Resource<T> {
    if (this is Resource.Loading) {
        action()
    }
    return this
}

// Navigation Extensions
fun Fragment.navigateBack() {
    requireActivity().onBackPressedDispatcher.onBackPressed()
}

// Validation Extensions
fun String.isBlankOrEmpty(): Boolean {
    return this.isBlank() || this.isEmpty()
}

fun String.isNotBlankOrEmpty(): Boolean {
    return !isBlankOrEmpty()
}

// Date Extensions
fun Long.toFormattedDate(resourceProvider: ResourceProvider): String {
    val sdf = java.text.SimpleDateFormat(resourceProvider.getString(R.string.mmm_dd_yyyy), java.util.Locale.getDefault())
    return sdf.format(java.util.Date(this))
}

fun Long.toFormattedDateTime(resourceProvider: ResourceProvider): String {
    val sdf = java.text.SimpleDateFormat(resourceProvider.getString(R.string.mmm_dd_yyyy_hh_mm), java.util.Locale.getDefault())
    return sdf.format(java.util.Date(this))
}

// Collection Extensions
fun <T> List<T>?.orEmpty(): List<T> {
    return this ?: emptyList()
}

fun <K, V> Map<K, V>?.orEmpty(): Map<K, V> {
    return this ?: emptyMap()
}

// Error Handling Extensions
fun Throwable.toErrorMessage(resourceProvider: ResourceProvider): String {
    return when (this) {
        is java.net.UnknownHostException -> resourceProvider.getString(R.string.error_no_internet)
        is java.net.SocketTimeoutException -> resourceProvider.getString(R.string.error_timeout)
        is java.io.IOException -> resourceProvider.getString(R.string.error_network)
        else -> this.localizedMessage ?: resourceProvider.getString(R.string.error_unknown_occurred)
    }
}

// Loading State Extensions
data class LoadingState(
    val isLoading: Boolean = false,
    val message: String? = null
)

fun LoadingState.show(message: String? = null): LoadingState {
    return this.copy(isLoading = true, message = message)
}

fun LoadingState.hide(): LoadingState {
    return this.copy(isLoading = false, message = null)
}

// EditText Extensions
fun android.widget.EditText.trimmedText(): String {
    return this.text.toString().trim()
}

fun com.google.android.material.textfield.TextInputLayout.clearError() {
    this.error = null
    this.isErrorEnabled = false
}

fun com.google.android.material.textfield.TextInputLayout.showError(message: String) {
    this.error = message
    this.isErrorEnabled = true
}

// RecyclerView Extensions
fun androidx.recyclerview.widget.RecyclerView.addItemDecoration(
    spacing: Int,
    includeEdge: Boolean = false
) {
    addItemDecoration(object : androidx.recyclerview.widget.RecyclerView.ItemDecoration() {
        override fun getItemOffsets(
            outRect: android.graphics.Rect,
            view: View,
            parent: androidx.recyclerview.widget.RecyclerView,
            state: androidx.recyclerview.widget.RecyclerView.State
        ) {
            val position = parent.getChildAdapterPosition(view)

            if (includeEdge) {
                if (position == 0) {
                    outRect.top = spacing
                }
                outRect.left = spacing
                outRect.right = spacing
                outRect.bottom = spacing
            } else {
                outRect.left = spacing
                outRect.right = spacing
                if (position > 0) {
                    outRect.top = spacing
                }
            }
        }
    })
}

// Dialog Extensions
fun Fragment.showConfirmationDialog(
    title: String,
    message: String,
    positiveButton: String = getString(R.string.yes),
    negativeButton: String = getString(R.string.no),
    onConfirm: () -> Unit
) {
    androidx.appcompat.app.AlertDialog.Builder(requireContext())
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton(positiveButton) { dialog, _ ->
            onConfirm()
            dialog.dismiss()
        }
        .setNegativeButton(negativeButton) { dialog, _ ->
            dialog.dismiss()
        }
        .show()
}

fun Fragment.showAlertDialog(
    title: String,
    message: String,
    buttonText: String = getString(R.string.ok),
    onDismiss: (() -> Unit)? = null
) {
    androidx.appcompat.app.AlertDialog.Builder(requireContext())
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton(buttonText) { dialog, _ ->
            onDismiss?.invoke()
            dialog.dismiss()
        }
        .show()
}

// Snackbar Extensions
fun View.showSnackbar(
    message: String,
    duration: Int = com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
) {
    com.google.android.material.snackbar.Snackbar.make(this, message, duration).show()
}

fun View.showSnackbarWithAction(
    message: String,
    actionText: String,
    duration: Int = com.google.android.material.snackbar.Snackbar.LENGTH_LONG,
    action: () -> Unit
) {
    com.google.android.material.snackbar.Snackbar.make(this, message, duration)
        .setAction(actionText) { action() }
        .show()
}

// Intent Extensions
fun Context.openUrl(url: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
    startActivity(intent)
}

fun Context.shareText(text: String, title: String = getString(R.string.share_via)) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = getString(R.string.text_plain)
        putExtra(android.content.Intent.EXTRA_TEXT, text)
    }
    startActivity(android.content.Intent.createChooser(intent, title))
}

// Clipboard Extensions
fun Context.copyToClipboard(text: String, label: String = getString(R.string.copied_text)) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
}

// LiveData Extensions
fun <T> androidx.lifecycle.LiveData<T>.observeOnce(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    observer: androidx.lifecycle.Observer<T>
) {
    observe(lifecycleOwner, object : androidx.lifecycle.Observer<T> {
        override fun onChanged(value: T) {
            observer.onChanged(value)
            removeObserver(this)
        }
    })
}