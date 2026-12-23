package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp

val LocalImeHeight = compositionLocalOf { 0.dp }

@Composable
fun ImeAwareFieldGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val requester = remember { BringIntoViewRequester() }
    var focused by remember { mutableStateOf(false) }
    val imeHeight = LocalImeHeight.current
    LaunchedEffect(focused, imeHeight) {
        if (focused && imeHeight > 0.dp) {
            withFrameNanos { }
            requester.bringIntoView()
        }
    }
    Box(
        modifier = modifier
            .onFocusChanged { focused = it.hasFocus }
            .bringIntoViewRequester(requester),
    ) {
        content()
    }
}
