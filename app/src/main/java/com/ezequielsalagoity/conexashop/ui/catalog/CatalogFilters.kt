package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ezequielsalagoity.conexashop.R
import com.ezequielsalagoity.conexashop.domain.model.ProductSort

@Composable
fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val keyboardController = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(text = stringResource(R.string.search_placeholder)) },
        leadingIcon = { Icon(painter = painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.search_clear)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // Filtra mientras se escribe: el botón del teclado solo lo cierra.
        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
    )
}

@Composable
fun CategoryChips(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all") {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelect(null) },
                label = { Text(text = stringResource(R.string.category_all)) }
            )
        }
        items(items = categories, key = { it }) { category ->
            FilterChip(
                selected = category == selectedCategory,
                onClick = { onCategorySelect(category) },
                label = { Text(text = categoryLabel(category)) }
            )
        }
    }
}

@Composable
fun SortMenuButton(selectedSort: ProductSort?, onSortSelect: (ProductSort?) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_sort),
                contentDescription = stringResource(R.string.sort_title)
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            // null es "Destacados": el orden en que la API devuelve los productos.
            (listOf(null) + ProductSort.entries).forEach { sort ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(sort.labelRes())) },
                    onClick = {
                        onSortSelect(sort)
                        expanded = false
                    },
                    trailingIcon = {
                        if (sort == selectedSort) {
                            Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null)
                        }
                    }
                )
            }
        }
    }
}

@StringRes
private fun ProductSort?.labelRes(): Int = when (this) {
    null -> R.string.sort_featured
    ProductSort.NAME_ASC -> R.string.sort_name_asc
    ProductSort.NAME_DESC -> R.string.sort_name_desc
    ProductSort.PRICE_ASC -> R.string.sort_price_asc
    ProductSort.PRICE_DESC -> R.string.sort_price_desc
}

/**
 * Las categorías vienen de la API y no se traducen (solo se traducen los textos fijos de la app).
 * Solo se capitaliza la primera letra para que se vean prolijas junto a "Todas".
 */
@Composable
private fun categoryLabel(category: String): String {
    val locale = LocalConfiguration.current.locales[0]
    return category.replaceFirstChar { it.titlecase(locale) }
}
