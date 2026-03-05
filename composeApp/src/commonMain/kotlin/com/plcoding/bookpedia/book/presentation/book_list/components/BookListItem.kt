package com.plcoding.bookpedia.book.presentation.book_list.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cmp_bookpedia.composeapp.generated.resources.Res
import cmp_bookpedia.composeapp.generated.resources.book_error_2
import coil3.compose.rememberAsyncImagePainter
import com.plcoding.bookpedia.book.domain.Book
import com.plcoding.bookpedia.core.presentation.LightBlue
import com.plcoding.bookpedia.core.presentation.PulseAnimation
import com.plcoding.bookpedia.core.presentation.SandYellow
import org.jetbrains.compose.resources.painterResource
import kotlin.math.round

@Composable
fun BookListItem(
    book: Book,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        modifier = modifier.clickable(onClick = onClick),
        color = LightBlue.copy(alpha = 0.2f)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BookCoverImageLoader(
                imageUrl = book.imageUrl,
                title = book.title,
                modifier = Modifier.height(100.dp)
            )

            BookDetailsColumn(
                book = book,
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
            )

            NavigationArrowIcon()
        }
    }
}

@Composable
private fun BookCoverImageLoader(
    imageUrl: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        var imageLoadResult by remember {
            mutableStateOf<Result<Painter>?>(null)
        }
        
        val painter = rememberAsyncImagePainter(
            model = imageUrl,
            onSuccess = {
                imageLoadResult = if (it.painter.intrinsicSize.width > 1 && it.painter.intrinsicSize.height > 1) {
                    Result.success(it.painter)
                } else {
                    Result.failure(Exception("Invalid Image"))
                }
            },
            onError = {
                it.result.throwable.printStackTrace()
                imageLoadResult = Result.failure(it.result.throwable)
            }
        )

        when (val result = imageLoadResult) {
            null -> ImageLoadingIndicator()
            else -> BookCoverImage(
                painter = painter,
                isSuccess = result.isSuccess,
                title = title
            )
        }
    }
}

@Composable
private fun ImageLoadingIndicator() {
    PulseAnimation(
        modifier = Modifier.size(60.dp)
    )
}

@Composable
private fun BookCoverImage(
    painter: androidx.compose.ui.graphics.painter.Painter,
    isSuccess: Boolean,
    title: String
) {
    Image(
        painter = if (isSuccess) painter else painterResource(Res.drawable.book_error_2),
        contentDescription = title,
        contentScale = if (isSuccess) ContentScale.Crop else ContentScale.Fit,
        modifier = Modifier.aspectRatio(
            ratio = 0.65f,
            matchHeightConstraintsFirst = true
        )
    )
}

@Composable
private fun BookDetailsColumn(
    book: Book,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center
    ) {
        BookTitleText(title = book.title)
        
        book.authors.firstOrNull()?.let { authorName ->
            BookAuthorText(author = authorName)
        }

        book.averageRating?.let { rating ->
            BookRatingDisplay(rating = rating)
        }
    }
}

@Composable
private fun BookTitleText(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun BookAuthorText(author: String) {
    Text(
        text = author,
        style = MaterialTheme.typography.bodyLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun BookRatingDisplay(
    rating: Double,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RatingText(rating = rating)
        RatingStarIcon()
    }
}

@Composable
private fun RatingText(rating: Double) {
    Text(
        text = "${round(rating * 10) / 10}",
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun RatingStarIcon() {
    Icon(
        imageVector = Icons.Default.Star,
        contentDescription = null,
        tint = SandYellow
    )
}

@Composable
private fun NavigationArrowIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        modifier = Modifier.size(36.dp)
    )
}