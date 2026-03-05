package com.plcoding.bookpedia.book.presentation.book_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cmp_bookpedia.composeapp.generated.resources.Res
import cmp_bookpedia.composeapp.generated.resources.description_unavailable
import cmp_bookpedia.composeapp.generated.resources.languages
import cmp_bookpedia.composeapp.generated.resources.pages
import cmp_bookpedia.composeapp.generated.resources.rating
import cmp_bookpedia.composeapp.generated.resources.synopsis
import com.plcoding.bookpedia.book.presentation.book_detail.components.BlurredImageBackground
import com.plcoding.bookpedia.book.presentation.book_detail.components.BookChip
import com.plcoding.bookpedia.book.presentation.book_detail.components.ChipSize
import com.plcoding.bookpedia.book.presentation.book_detail.components.TitledContent
import com.plcoding.bookpedia.core.presentation.SandYellow
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round

@Composable
fun BookDetailScreenRoot(
    viewModel: BookDetailViewModel,
    onBackClick: (BookDetailAction) -> Unit
) {
    val state: BookDetailState by viewModel.state.collectAsStateWithLifecycle()

    BookDetailScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is BookDetailAction.OnBackClick -> onBackClick(action)
                else -> Unit
            }

            viewModel.onAction(action)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookDetailScreen(
    state: BookDetailState,
    onAction: (BookDetailAction) -> Unit
) {
    BlurredImageBackground(
        imageUrl = state.book?.imageUrl,
        isFavorite = state.isFavorite,
        onFavoriteClick = {
            onAction(BookDetailAction.OnFavoriteClick)
        },
        onBackClick = {
            onAction(BookDetailAction.OnBackClick)
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        if (state.book != null) {
            BookDetailsContent(
                book = state.book,
                isLoading = state.isLoading
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookDetailsContent(
    book: com.plcoding.bookpedia.book.domain.Book,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .widthIn(max = 700.dp)
            .fillMaxWidth()
            .padding(
                vertical = 16.dp,
                horizontal = 24.dp
            )
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BookTitleSection(
            title = book.title,
            authors = book.authors
        )

        BookMetadataRow(
            rating = book.averageRating,
            pageCount = book.numPages
        )

        if (book.languages.isNotEmpty()) {
            BookLanguagesSection(languages = book.languages)
        }

        BookSynopsisSection(
            description = book.description,
            isLoading = isLoading
        )
    }
}

@Composable
private fun BookTitleSection(
    title: String,
    authors: List<String>
) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center
    )

    Text(
        text = authors.joinToString(),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun BookMetadataRow(
    rating: Double?,
    pageCount: Int?
) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        rating?.let {
            BookRatingChip(rating = it)
        }

        pageCount?.let {
            BookPageCountChip(pageCount = it)
        }
    }
}

@Composable
private fun BookRatingChip(rating: Double) {
    TitledContent(
        title = stringResource(Res.string.rating)
    ) {
        BookChip {
            Text(text = "${round((rating * 10) / 10.0)}")
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = SandYellow
            )
        }
    }
}

@Composable
private fun BookPageCountChip(pageCount: Int) {
    TitledContent(
        title = stringResource(Res.string.pages)
    ) {
        BookChip {
            Text(text = pageCount.toString())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookLanguagesSection(languages: List<String>) {
    TitledContent(
        title = stringResource(Res.string.languages),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.wrapContentSize(Alignment.Center)
        ) {
            languages.forEach { language ->
                LanguageChip(language = language)
            }
        }
    }
}

@Composable
private fun LanguageChip(language: String) {
    BookChip(
        size = ChipSize.SMALL,
        modifier = Modifier.padding(2.dp)
    ) {
        Text(
            text = language.uppercase(),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun BookSynopsisSection(
    description: String?,
    isLoading: Boolean
) {
    SynopsisTitle()

    if (isLoading) {
        SynopsisLoadingIndicator()
    } else {
        SynopsisText(description = description)
    }
}

@Composable
private fun SynopsisTitle() {
    Text(
        text = stringResource(Res.string.synopsis),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 24.dp,
                bottom = 8.dp
            )
    )
}

@Composable
private fun SynopsisLoadingIndicator() {
    CircularProgressIndicator()
}

@Composable
private fun SynopsisText(description: String?) {
    Text(
        text = if (description.isNullOrBlank()) {
            stringResource(Res.string.description_unavailable)
        } else {
            description
        },
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Justify,
        color = if (description.isNullOrBlank()) {
            Color.Black.copy(alpha = 0.4f)
        } else {
            Color.Black
        },
        modifier = Modifier.padding(vertical = 8.dp)
    )
}