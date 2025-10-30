package com.example.midterm.ui.addedit

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.midterm.ui.theme.MidtermTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    foreignWord: String,
    mongolianWord: String,
    isEditMode: Boolean,
    onForeignWordChange: (String) -> Unit,
    onMongolianWordChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Үг засах" else "Үг нэмэх") },
                navigationIcon = {
                    IconButton(onClick = onCancelClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Буцах"
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = foreignWord,
                    onValueChange = onForeignWordChange,
                    label = { Text("Гадаад Үг") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = mongolianWord,
                    onValueChange = onMongolianWordChange,
                    label = { Text("Монгол Үг") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(
                    text = "Үгийн карт үүсгэхийн тулд хоёр үгийг оруулна уу",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Болих")
                }

                Button(
                    onClick = onSaveClick,
                    enabled = foreignWord.isNotBlank() && mongolianWord.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Хадгалах")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddEditScreenAddPreview() {
    MidtermTheme {
        AddEditScreen(
            foreignWord = "",
            mongolianWord = "",
            isEditMode = false,
            onForeignWordChange = {},
            onMongolianWordChange = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddEditScreenEditPreview() {
    MidtermTheme {
        AddEditScreen(
            foreignWord = "Hello",
            mongolianWord = "Сайн байна уу",
            isEditMode = true,
            onForeignWordChange = {},
            onMongolianWordChange = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
