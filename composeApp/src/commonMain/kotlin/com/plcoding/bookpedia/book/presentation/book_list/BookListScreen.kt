package com.plcoding.bookpedia.book.presentation.book_list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cmp_bookpedia.composeapp.generated.resources.Res
import cmp_bookpedia.composeapp.generated.resources.favorites
import cmp_bookpedia.composeapp.generated.resources.no_favorite_books
import cmp_bookpedia.composeapp.generated.resources.no_search_results
import cmp_bookpedia.composeapp.generated.resources.search_results
import com.plcoding.bookpedia.book.domain.Book
import com.plcoding.bookpedia.book.presentation.book_list.components.BookList
import com.plcoding.bookpedia.book.presentation.book_list.components.BookSearchBar
import com.plcoding.bookpedia.core.presentation.DarkBlue
import com.plcoding.bookpedia.core.presentation.DesertWhite
import com.plcoding.bookpedia.core.presentation.SandYellow
import com.plcoding.bookpedia.core.presentation.UiText
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BookListScreenRoot(
    viewModel: BookListViewModel = koinViewModel(),
    onBookClick: (Book) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BookListScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is BookListAction.onBookClicked -> onBookClick(action.book)
                else -> Unit
            }
            viewModel.onAction(action)
        }
    )
}


@Composable
fun BookListScreen(
    state: BookListState,
    onAction: (BookListAction) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val pagerState = rememberPagerState { 2 }
    val searchResultListState = rememberLazyListState()
    val favoriteListState = rememberLazyListState()

    LaunchedEffect(state.searchResults) {
        searchResultListState.animateScrollToItem(0)
    }

    LaunchedEffect(state.selectedIndex) {
        pagerState.animateScrollToPage(state.selectedIndex)
    }

    LaunchedEffect(pagerState.currentPage) {
        onAction(BookListAction.onTabSelected(pagerState.currentPage))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBlue)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SearchBarSection(
            searchQuery = state.searchQuery,
            onSearchQueryChanged = { query ->
                onAction(BookListAction.onSearchQueryChanged(query))
            },
            onImeSearch = {
                keyboardController?.hide()
            }
        )

        BookListContentSurface(
            state = state,
            onAction = onAction,
            pagerState = pagerState,
            searchResultListState = searchResultListState,
            favoriteListState = favoriteListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun SearchBarSection(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onImeSearch: () -> Unit
) {
    BookSearchBar(
        searchQuery = searchQuery,
        onSearchQueryChanged = onSearchQueryChanged,
        onImeSearch = onImeSearch,
        modifier = Modifier
            .widthIn(max = 400.dp)
            .fillMaxWidth()
            .padding(16.dp)
    )
}

@Composable
private fun BookListContentSurface(
    state: BookListState,
    onAction: (BookListAction) -> Unit,
    pagerState: androidx.compose.foundation.pager.PagerState,
    searchResultListState: LazyListState,
    favoriteListState: LazyListState,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = DesertWhite,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookListTabRow(
                selectedIndex = state.selectedIndex,
                onTabSelected = { index ->
                    onAction(BookListAction.onTabSelected(index))
                }
            )

            Spacer(Modifier.height(4.dp))

            BookListPager(
                state = state,
                onAction = onAction,
                pagerState = pagerState,
                searchResultListState = searchResultListState,
                favoriteListState = favoriteListState,
                modifier = Modifier.fillMaxHeight().weight(1f)
            )
        }
    }
}

@Composable
private fun BookListTabRow(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = Modifier
            .padding(12.dp)
            .widthIn(700.dp)
            .fillMaxWidth(),
        containerColor = DesertWhite,
        indicator = { tabPosition ->
            TabRowDefaults.SecondaryIndicator(
                color = SandYellow,
                modifier = Modifier.tabIndicatorOffset(tabPosition[selectedIndex])
            )
        }
    ) {
        SearchResultsTab(
            selected = selectedIndex == 0,
            onClick = { onTabSelected(0) }
        )

        FavoritesTab(
            selected = selectedIndex == 1,
            onClick = { onTabSelected(1) }
        )
    }
}

@Composable
private fun SearchResultsTab(
    selected: Boolean,
    onClick: () -> Unit
) {
    Tab(
        selected = selected,
        onClick = onClick,
        selectedContentColor = SandYellow,
        unselectedContentColor = Color.Black.copy(alpha = 0.5f)
    ) {
        Text(
            text = stringResource(Res.string.search_results),
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun FavoritesTab(
    selected: Boolean,
    onClick: () -> Unit
) {
    Tab(
        selected = selected,
        onClick = onClick,
        selectedContentColor = SandYellow,
        unselectedContentColor = Color.Black.copy(alpha = 0.5f)
    ) {
        Text(
            text = stringResource(Res.string.favorites),
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun BookListPager(
    state: BookListState,
    onAction: (BookListAction) -> Unit,
    pagerState: androidx.compose.foundation.pager.PagerState,
    searchResultListState: LazyListState,
    favoriteListState: LazyListState,
    modifier: Modifier = Modifier
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier
    ) { pageIndex ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (pageIndex) {
                0 -> SearchResultsPageContent(
                    state = state,
                    onAction = onAction,
                    scrollState = searchResultListState
                )

                1 -> FavoritesPageContent(
                    state = state,
                    onAction = onAction,
                    scrollState = favoriteListState
                )
            }
        }
    }
}

@Composable
private fun SearchResultsPageContent(
    state: BookListState,
    onAction: (BookListAction) -> Unit,
    scrollState: LazyListState
) {
    when {
        state.isLoading -> LoadingIndicator()
        state.errorMessage != null -> ErrorMessage(errorMessage = state.errorMessage)
        state.searchResults.isEmpty() -> EmptySearchResultsMessage()
        else -> BookListWithResults(
            books = state.searchResults,
            onAction = onAction,
            scrollState = scrollState
        )
    }
}

@Composable
private fun FavoritesPageContent(
    state: BookListState,
    onAction: (BookListAction) -> Unit,
    scrollState: LazyListState
) {
    when {
        state.favoriteBooks.isEmpty() -> EmptyFavoritesMessage()
        else -> BookListWithResults(
            books = state.favoriteBooks,
            onAction = onAction,
            scrollState = scrollState
        )
    }
}

@Composable
private fun LoadingIndicator() {
    CircularProgressIndicator()
}

@Composable
private fun ErrorMessage(errorMessage: UiText) {
    Text(
        text = errorMessage.asString(),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.error
    )
}

@Composable
private fun EmptySearchResultsMessage() {
    Text(
        text = stringResource(Res.string.no_search_results),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmall
    )
}

@Composable
private fun EmptyFavoritesMessage() {
    Text(
        text = stringResource(Res.string.no_favorite_books),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmall
    )
}

@Composable
private fun BookListWithResults(
    books: List<Book>,
    onAction: (BookListAction) -> Unit,
    scrollState: LazyListState
) {
    BookList(
        books = books,
        onBookClicked = { book ->
            onAction(BookListAction.onBookClicked(book))
        },
        modifier = Modifier.fillMaxSize(),
        scrollState = scrollState
    )
}