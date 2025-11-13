package edu.farmingdale.emoji

import android.app.Application
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import edu.farmingdale.emoji.data.SettingsRepository
import edu.farmingdale.emoji.model.Emoji
import edu.farmingdale.emoji.model.EmojiCatalog
import edu.farmingdale.emoji.ui.theme.AppTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val vm by viewModels<MainViewModel> {
        MainViewModel.factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dark by vm.darkMode.collectAsState()
            AppTheme(darkTheme = dark) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppScaffold(
                        dark = dark,
                        onToggleDark = vm::setDarkMode
                    )
                }
            }
        }
    }
}

/** Holds theme preference from DataStore and exposes setter. */
class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepository(app)

    // Expose dark mode as StateFlow (true = dark, false = light)
    val darkMode = repo.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch {
        repo.setDarkMode(enabled)
    }

    companion object {
        fun factory(app: Application) = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MainViewModel(app) as T
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(
    dark: Boolean,
    onToggleDark: (Boolean) -> Unit
) {
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.screenWidthDp > cfg.screenHeightDp
    val ctx = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BCS371 Emoji") },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            if (dark) "Dark" else "Light",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Switch(
                            checked = dark,
                            onCheckedChange = onToggleDark,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            )
        }
    ) { inner ->
        if (isLandscape) {
            // Landscape → Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .padding(inner)
                    .fillMaxSize()
            ) {
                items(EmojiCatalog) { e ->
                    EmojiTile(e) {
                        Toast.makeText(ctx, e.description, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            // Portrait → Column
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .padding(inner)
                    .fillMaxSize()
            ) {
                items(EmojiCatalog) { e ->
                    EmojiRow(e) {
                        Toast.makeText(ctx, e.description, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

/** Square-ish grid cell with big emoji; clickable to show Toast. */
@Composable
private fun EmojiTile(e: Emoji, onClick: () -> Unit) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = e.char,
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Full-width row for portrait list; clickable to show Toast. */
@Composable
private fun EmojiRow(e: Emoji, onClick: () -> Unit) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = e.char,
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}