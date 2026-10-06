package com.aleksekhhin.lovence.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp

/** Watercolour art from the design; always decorative. */
@Composable
fun Sticker(resId: Int, size: Dp, modifier: Modifier = Modifier) =
    Image(painterResource(resId), contentDescription = null, modifier = modifier.size(size))
