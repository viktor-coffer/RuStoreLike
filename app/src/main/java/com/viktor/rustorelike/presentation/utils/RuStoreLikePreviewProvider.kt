package com.viktor.rustorelike.presentation.utils

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.tooling.preview.PreviewWrapperProvider
import com.viktor.rustorelike.presentation.theme.RuStoreTheme

class RuStoreLikePreviewProvider : PreviewWrapperProvider {
    @Composable
    override fun Wrap(content: @Composable (() -> Unit)) {
        RuStoreTheme {
            CoilPreviewColorPlaceholder {
                Surface {
                    content()
                }
            }
        }
    }
}

@PreviewWrapper(RuStoreLikePreviewProvider::class)
@PreviewLightDark
annotation class RuStoreLikePreviewLightDark