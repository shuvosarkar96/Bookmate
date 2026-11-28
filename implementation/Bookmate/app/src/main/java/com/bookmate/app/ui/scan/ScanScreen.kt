package com.bookmate.app.ui.scan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.bookmate.app.R
import com.bookmate.app.domain.model.BookInfo
import com.bookmate.app.domain.model.IsbnLookupResult
import com.bookmate.app.ui.components.BookmateTextField
import com.bookmate.app.ui.theme.CardSurface
import com.bookmate.app.ui.theme.Cream
import com.bookmate.app.ui.theme.DarkGreen
import com.bookmate.app.ui.theme.Dimens
import com.bookmate.app.ui.theme.TextSecondary

/** SCR-14 ISBN Scan. The scanner itself is the ML Kit code scanner; the screen around it is ours. */
@Composable
fun ScanScreen(
    onBack: () -> Unit,
    onOpenBook: (String) -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val backLabel = stringResource(R.string.action_back)
    var started by rememberSaveable { mutableStateOf(false) }
    val scan: () -> Unit = { startIsbnScan(context, viewModel::onScanned, viewModel::onScannerFailed) }

    LaunchedEffect(Unit) {
        if (!started) {
            started = true
            scan()
        }
    }
    LaunchedEffect(state.openBookId) {
        state.openBookId?.let {
            onOpenBook(it)
            viewModel.onOpened()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = Dimens.SideMargin)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = backLabel }
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "\u2190",
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = stringResource(R.string.scan_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        ScannerPanel(isLooking = state.isLooking, onClick = scan)
        Spacer(modifier = Modifier.height(16.dp))

        val result = state.result
        when {
            state.isLooking -> Text(
                text = stringResource(R.string.scan_looking),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            state.errorRes != null -> Text(
                text = stringResource(state.errorRes!!),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )

            result is IsbnLookupResult.Online -> OnlineCard(result.info) {
                viewModel.onScanAgain()
                scan()
            }

            result is IsbnLookupResult.NotFound -> Text(
                text = stringResource(R.string.scan_not_found),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )

            else -> InfoCard()
        }

        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = viewModel::onTypeClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Cream
            )
        ) {
            Text(text = stringResource(R.string.scan_type), fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (state.showTypeDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onTypeDismiss,
            title = { Text(stringResource(R.string.scan_dialog_title)) },
            text = {
                Column {
                    BookmateTextField(
                        value = state.typed,
                        onValueChange = viewModel::onTypedChange,
                        placeholder = stringResource(R.string.scan_dialog_hint)
                    )
                    state.typedErrorRes?.let {
                        Text(
                            text = stringResource(it),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::onTypeConfirm) {
                    Text(stringResource(R.string.scan_dialog_find))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onTypeDismiss) {
                    Text(stringResource(R.string.add_book_cancel))
                }
            }
        )
    }
}

@Composable
private fun ScannerPanel(isLooking: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF0F1909).copy(alpha = 0.88f))
            .clickable(enabled = !isLooking, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(width = 220.dp, height = 130.dp)) {
            val length = 28.dp.toPx()
            val stroke = 4.dp.toPx()
            fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                drawLine(Cream, Offset(x, y), Offset(x + dx * length, y), stroke, StrokeCap.Round)
                drawLine(Cream, Offset(x, y), Offset(x, y + dy * length), stroke, StrokeCap.Round)
            }
            corner(0f, 0f, 1f, 1f)
            corner(size.width, 0f, -1f, 1f)
            corner(0f, size.height, 1f, -1f)
            corner(size.width, size.height, -1f, -1f)
            drawLine(
                Color(0xFFACBDA1),
                Offset(10.dp.toPx(), size.height / 2),
                Offset(size.width - 10.dp.toPx(), size.height / 2),
                2.dp.toPx()
            )
        }
        if (isLooking) CircularProgressIndicator(color = Cream)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.scan_point),
                fontSize = 15.sp,
                color = Cream
            )
            Text(
                text = stringResource(R.string.scan_hint),
                fontSize = 13.sp,
                color = Color(0xFFE3E3D9),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun InfoCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardSurface)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.scan_card_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )
        Text(
            text = stringResource(R.string.scan_card_text),
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun OnlineCard(info: BookInfo, onScanAgain: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardSurface)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            info.coverUrl?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = info.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 56.dp, height = 84.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.size(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )
                if (info.author.isNotBlank()) {
                    Text(
                        text = info.author,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.scan_online_note),
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        Text(
            text = stringResource(R.string.scan_again),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = DarkGreen,
            modifier = Modifier
                .align(Alignment.End)
                .clickable(onClick = onScanAgain)
                .padding(vertical = 10.dp, horizontal = 8.dp)
        )
    }
}