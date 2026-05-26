package com.example.alphabetsound

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var isTtsReady by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AlphabetApp(tts, isTtsReady)
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            tts?.language = Locale.ENGLISH
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

data class Language(val name: String, val locale: Locale, val alphabet: List<String>)

val languages = listOf(
    Language("English", Locale.ENGLISH, ('A'..'Z').map { it.toString() }),
    Language("Spanish", Locale("es", "ES"), ('A'..'Z').map { it.toString() } + listOf("Ñ")),
    Language("French", Locale.FRENCH, ('A'..'Z').map { it.toString() }),
    Language("German", Locale.GERMAN, ('A'..'Z').map { it.toString() } + listOf("Ä", "Ö", "Ü", "ß"))
)

val cardColors = listOf(
    Color(0xFFFFADAD), Color(0xFFFFD6A5), Color(0xFFFDFFB6),
    Color(0xFFCAFFBF), Color(0xFF9BF6FF), Color(0xFFA0C4FF),
    Color(0xFFBDB2FF), Color(0xFFFFC6FF)
)

@Composable
fun AlphabetApp(tts: TextToSpeech?, isReady: Boolean) {
    var selectedLanguage by remember { mutableStateOf(languages[0]) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Alphabet Sounds",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 16.dp),
            color = MaterialTheme.colorScheme.primary
        )

        ScrollableTabRow(
            selectedTabIndex = languages.indexOf(selectedLanguage),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            languages.forEach { language ->
                Tab(
                    selected = selectedLanguage == language,
                    onClick = { 
                        selectedLanguage = language
                        tts?.language = language.locale
                    },
                    text = { 
                        Text(
                            text = language.name,
                            fontWeight = if (selectedLanguage == language) FontWeight.Bold else FontWeight.Normal
                        ) 
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 100.dp),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(selectedLanguage.alphabet) { index, letter ->
                AlphabetCard(
                    letter = letter,
                    backgroundColor = cardColors[index % cardColors.size]
                ) {
                    if (isReady) {
                        tts?.speak(letter, TextToSpeech.QUEUE_FLUSH, null, null)
                    }
                }
            }
        }
    }
}

@Composable
fun AlphabetCard(letter: String, backgroundColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = letter,
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                color = Color.DarkGray
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun AlphabetAppPreview() {
    MaterialTheme {
        AlphabetApp(null, false)
    }
}
