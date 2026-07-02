package com.viktor.rustorelike.presentation.screens.search.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import com.viktor.rustorelike.R
import com.viktor.rustorelike.presentation.utils.RuStoreLikePreviewProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    query: String,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onQueryChange: (String) -> Unit = {},
    onSearch: () -> Unit = {},
    onFocusChanged: (FocusState) -> Unit = {},
    onBack: () -> Unit = {},
) {
    // TODO: Подумать над тем, стоит ли заменить TopAppBar на обычный Column, потому что он якобы нарушает семантику
    TopAppBar(
        title = {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    onQueryChange(it)
                },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                placeholder = { Text("Поиск приложений") },
                leadingIcon = { Icon(painterResource(R.drawable.search_24), null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(painterResource(R.drawable.rounded_cancel_24), null)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions {
                    onSearch()
                    defaultKeyboardAction(ImeAction.Search)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged(onFocusChanged),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                shape = MaterialTheme.shapes.medium,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    painterResource(R.drawable.rounded_arrow_back_24),
                    contentDescription = "Назад",
                )
            }
        },
    )
}

@PreviewWrapper(RuStoreLikePreviewProvider::class)
@Preview(uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SearchBarPreview() {
    SearchBar(query = "Банк")
}