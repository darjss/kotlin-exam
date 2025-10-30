package com.example.midterm

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.midterm.ui.addedit.AddEditScreen
import com.example.midterm.ui.addedit.AddEditViewModel
import com.example.midterm.ui.main.MainScreen
import com.example.midterm.ui.main.MainViewModel
import com.example.midterm.ui.settings.DisplayMode
import com.example.midterm.ui.settings.SettingsScreen
import com.example.midterm.ui.settings.SettingsViewModel
import kotlinx.coroutines.launch

@Composable
fun VocabApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = VocabScreen.Main.name,
        modifier = modifier
    ) {
        composable(route = VocabScreen.Main.name) {
            val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)
            val uiState by viewModel.uiState.collectAsState()
            
            LaunchedEffect(Unit) {
                viewModel.resetReveal()
            }

            val currentWord = if (uiState.words.isNotEmpty()) {
                uiState.words[uiState.currentIndex]
            } else {
                null
            }

            val showForeign = when (uiState.displayMode) {
                0 -> true
                1 -> true
                2 -> uiState.isRevealed
                else -> true
            }

            val showMongolian = when (uiState.displayMode) {
                0 -> true
                1 -> uiState.isRevealed
                2 -> true
                else -> true
            }

            MainScreen(
                foreignWord = currentWord?.foreignWord ?: "",
                mongolianWord = currentWord?.mongolianWord ?: "",
                showForeign = showForeign,
                showMongolian = showMongolian,
                canNavigatePrevious = uiState.currentIndex > 0,
                canNavigateNext = uiState.currentIndex < uiState.words.size - 1,
                hasWords = uiState.words.isNotEmpty(),
                onPreviousClick = { viewModel.previousWord() },
                onNextClick = { viewModel.nextWord() },
                onAddClick = {
                    navController.navigate(VocabScreen.AddEdit.name)
                },
                onEditClick = {
                    currentWord?.let {
                        navController.navigate("${VocabScreen.AddEdit.name}?wordId=${it.id}")
                    }
                },
                onDeleteClick = {
                    viewModel.deleteCurrentWord()
                },
                onSettingsClick = {
                    navController.navigate(VocabScreen.Settings.name)
                },
                onForeignClick = {
                    viewModel.revealWord()
                },
                onMongolianClick = {
                    viewModel.revealWord()
                },
                onLongClick = {
                    currentWord?.let {
                        navController.navigate("${VocabScreen.AddEdit.name}?wordId=${it.id}")
                    }
                }
            )
        }

        composable(
            route = "${VocabScreen.AddEdit.name}?wordId={wordId}",
            arguments = listOf(navArgument("wordId") { 
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val viewModel: AddEditViewModel = viewModel(factory = AddEditViewModel.Factory)
            val uiState by viewModel.uiState.collectAsState()
            val coroutineScope = rememberCoroutineScope()
            
            val wordId = backStackEntry.arguments?.getInt("wordId")?.takeIf { it != -1 }
            
            LaunchedEffect(wordId) {
                viewModel.loadWord(wordId)
            }

            AddEditScreen(
                foreignWord = uiState.foreignWord,
                mongolianWord = uiState.mongolianWord,
                isEditMode = uiState.isEditMode,
                onForeignWordChange = { viewModel.updateForeignWord(it) },
                onMongolianWordChange = { viewModel.updateMongolianWord(it) },
                onSaveClick = {
                    coroutineScope.launch {
                        viewModel.saveWord()
                        navController.popBackStack()
                    }
                },
                onCancelClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = VocabScreen.Settings.name) {
            val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
            val displayModeValue by viewModel.displayMode.collectAsState()
            val displayMode = DisplayMode.values()[displayModeValue.coerceIn(0, 2)]

            SettingsScreen(
                selectedMode = displayMode,
                onModeChange = { viewModel.setDisplayMode(it) },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
