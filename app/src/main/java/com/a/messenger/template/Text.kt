package com.a.messenger.template

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun CustomTextTitle(
    modifier: Modifier = Modifier,
    text: String,
    isSingleLine: Boolean
) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        maxLines = if (isSingleLine) 1 else 100,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun CustomTextContent(
    modifier: Modifier = Modifier,
    text: String,
    isSingleLine: Boolean
) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = if (isSingleLine) 1 else 100,
        overflow = TextOverflow.Ellipsis
    )
}