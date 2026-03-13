package com.example.myfirsthw

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirsthw.ui.theme.MyFirstHWTheme
import java.time.temporal.TemporalQuery

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirstHWTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MangaApp()
                }
            }
        }
    }
}

enum class Status {
    PLANNED,
    DONE
}
data class Manga (
    val id: Int,
    val title: String,
    val year: Int,
    val genre: String,
    val chapters: Int,
){
    var status by mutableStateOf(Status.PLANNED)
}

val sampleMangaList = listOf(
    Manga(1, "Attack on Titan", 2009, "Action", 139),
    Manga(2, "Yona of the Dawn", 2009, "Adventure", 276),
    Manga(3, "Sakamoto Days", 2020, "Comedy", 250),
    Manga(4, "The Disastrous Life of Saiki K.", 2012, "Comedy", 282),
    Manga(5, "SPY and FAMILY", 2019, "Comedy", 129),
    Manga(6, "Frieren: Beyond Journeys End", 2020, "Fantasy", 147),
    Manga(7, "One Piece", 1997, "Adventure", 1171),
    Manga(8, "Sorcery Fight", 2017, "Adventure", 271),
    Manga(9, "The Apothecary Diaries", 2017, "Detective", 85),
    Manga(10, "Fruits Basket", 2006, "Romantic", 136),
)

class MangaStateHolder(
    private val allManga: List<Manga>
) {
    var searchQuery by mutableStateOf( "")
    var showDoneOnly by mutableStateOf(false)

    val filteredManga: List<Manga>
        get() = allManga.filter { manga ->

            val matchesSearch =
                searchQuery.isBlank() ||
                        manga.title.contains(searchQuery, ignoreCase = true)

            val matchesFilter =
                !showDoneOnly || manga.status == Status.DONE

            matchesSearch && matchesFilter
        }

    fun onSearchChange(newValue: String){
        searchQuery = newValue
    }

    fun toggleFilter() {
        showDoneOnly = !showDoneOnly
    }

    fun changeStatus(manga: Manga) {
        manga.status =
            if (manga.status == Status.PLANNED) {
                Status.DONE
            } else {
                Status.PLANNED
            }
    }
}
@Composable
fun MangaApp() {
    val stateHolder = remember{
        MangaStateHolder(sampleMangaList)
    }

    MangaListScreen(
        mangaList = stateHolder.filteredManga,
        searchQuery = stateHolder.searchQuery,
        onSearchChange = stateHolder::onSearchChange,
        onToggleFilter = stateHolder::toggleFilter,
        onChangeStatus = stateHolder::changeStatus
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaListScreen(mangaList: List<Manga>, searchQuery: String, onSearchChange:(String) -> Unit, onToggleFilter: () -> Unit, onChangeStatus: (Manga) -> Unit ) {
    Scaffold(topBar = { TopAppBar(title = { Text( text = "Manga Viewer")}) }) { innerPadding ->
        Column(modifier = Modifier.padding(paddingValues = innerPadding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                label = {Text(text = "Search by title")},
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onToggleFilter
            ){
                Text("Filter Done")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (mangaList.isEmpty()) {
                Text("Ничего не найдено")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = mangaList, key = { it.id }) { item ->
                        MangaCard(item, onChangeStatus)
                    }
                }
            }
        }
    }
}

@Composable
fun MangaCard(manga: Manga, onChangeStatus: (Manga) -> Unit){
    Row(modifier = Modifier
        .fillMaxWidth()
        .clickable{onChangeStatus(manga)}
        .padding(all = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = manga.title, fontWeight = FontWeight.Bold)
            Text(text = "${manga.year} - ${manga.genre}")
            Text(text = "Chapters ${manga.chapters}")
            Text(text = "Status: ${manga.status}")
        }
    }

}