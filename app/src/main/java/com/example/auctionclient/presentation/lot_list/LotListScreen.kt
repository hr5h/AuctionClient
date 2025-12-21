package com.example.auctionclient.presentation.lot_list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.auctionclient.domain.Lot
import com.example.auctionclient.ui.theme.Purple40
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.SwipeRefreshIndicator
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotListScreen(
    viewModel: LotListViewModel = hiltViewModel(),
    navController: NavHostController,
) {
    val lots = viewModel.lots
    val lotListState = viewModel.lotListState.collectAsState().value
    val lotState = viewModel.lotState.collectAsState()

    val gradient = Brush.verticalGradient(
        0.0f to Purple40,
        1.0f to Color.White,
        startY = 0.0f,
        endY = 1600.0f
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
    ) { innerPadding ->
        var isRefreshing by remember { mutableStateOf(false) }
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing),
            onRefresh = {
                isRefreshing = true
                CoroutineScope(Dispatchers.Main).launch {
                    delay(500)
                    viewModel.getLots()
                    isRefreshing = false
                }
            },
            indicator = { state, trigger ->
                SwipeRefreshIndicator(
                    state = state,
                    refreshTriggerDistance = trigger,
                    scale = true,
                    backgroundColor = Color.White,
                    contentColor = Purple40
                )
            }
        ) {
            val focusManager = LocalFocusManager.current
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(gradient)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        focusManager.clearFocus()
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Аукцион",
                    modifier = Modifier.padding(15.dp),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                val lotList = listOf("Все лоты", "Выигранные лоты")
                ChipGroupCompose(
                    chipList = lotList,
                    selected = lotListState.selectedList,
                    changeSelected = viewModel::changeLotList
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (lotListState.showSearch) {
                    OutlinedTextField(
                        value = lotListState.query,
                        onValueChange = { viewModel.changeQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
                        textStyle = TextStyle(color = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White,
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.White
                        ),
                        label = {
                            Text(text = "Поиск")
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    viewModel.getSearchingLots()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Поиск",
                                    tint = Color.White
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(lots) { lot ->
                        LotView(lot, navController)
                    }
                }
                Button(
                    onClick = {
                        viewModel.showDialogLot(true)
                    },
                    modifier = Modifier.padding(15.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple40,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Создать лот",
                    )
                }
            }
            if (lotListState.showDialogLot) {
                DialogLot(
                    onDismiss = { viewModel.showDialogLot(false) },
                    submitLot = viewModel::submitLot,
                    submitGenerateLot = viewModel::submitGenerateLot,
                    generateLot = viewModel::generateLot,
                    changeGenerateLot = viewModel::changeGenerateLot,
                    lotState = lotState,
                    changeTitle = viewModel::changeTitle,
                    changeDescription = viewModel::changeDescription,
                    changeImageUrl = viewModel::changeImageUrl,
                    changeStartPrice = viewModel::changeStartPrice,
                    changeEndTime = viewModel::changeEndTime,
                    changeRequest = viewModel::changeRequest
                )
            }
        }
    }
}

@Composable
fun LotView(
    lot: Lot,
    navController: NavHostController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .clickable {
                navController.navigate("lot_detail/${lot.id}")
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
        ) {
            AsyncImage(
                model = lot.imageUrl
                    ?: "https://masterpiecer-images.s3.yandex.net/5fab5867404521d:upscaled",
                contentDescription = "imageLot",
                modifier = Modifier
                    .size(120.dp)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
            ) {
                Row {
                    Text(
                        modifier = Modifier.weight((1f)),
                        text = lot.title,
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(
                                RoundedCornerShape(20.dp)
                            )
                            .background(
                                when (lot.status) {
                                    "OPEN" -> Color.Green
                                    "CLOSING" -> Color.Yellow
                                    "SOLD" -> Color.Red
                                    else -> Color.White
                                }
                            )
                    )
                }
                Row(
                    Modifier
                        .align(Alignment.End)
                        .padding(top = 40.dp)
                ) {
                    Text(
                        text = "Текущая цена:",
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${lot.currentPrice}",
                        modifier = Modifier.wrapContentWidth(Alignment.End)
                    )
                }
                Row(
                    Modifier
                        .align(Alignment.End)
                ) {
                    Text(
                        text = "Время завершения:",
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${if (lot.endTime == "") "-" else lot.endTime}",
                        color = Purple40,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.wrapContentWidth(Alignment.End)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogLot(
    onDismiss: () -> Unit,
    submitLot: () -> Unit,
    submitGenerateLot: () -> Unit,
    generateLot: () -> Unit,
    changeGenerateLot: () -> Unit,
    lotState: State<LotState>,
    changeTitle: (String) -> Unit,
    changeDescription: (String) -> Unit,
    changeImageUrl: (String) -> Unit,
    changeStartPrice: (String) -> Unit,
    changeEndTime: (String) -> Unit,
    changeRequest: (String) -> Unit,
) {
    Dialog(
        onDismissRequest = {
            onDismiss()
        }
    ) {
        Card(
            modifier = Modifier
                .fillMaxHeight(0.6f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var manualCreate by remember { mutableStateOf(true) }
                var isChangeGenerateLot by remember { mutableStateOf(false) }
                val keyboardController = LocalSoftwareKeyboardController.current
                Button(
                    onClick = {
                        manualCreate = !manualCreate
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple40,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Generate with ${if (manualCreate) "AI" else "Manual"}")
                }
                if (manualCreate) {
                    LotDialogTextField(
                        "Название:",
                        lotState.value.title,
                        changeTitle,
                        false
                    )
                    LotDialogTextField(
                        "Описание:",
                        lotState.value.description,
                        changeDescription,
                        false
                    )
                    LotDialogTextField(
                        "Изображение:",
                        lotState.value.imageUrl,
                        changeImageUrl,
                        false
                    )
                    LotDialogTextField(
                        "Стартовая цена:",
                        lotState.value.startPrice.toString(),
                        changeStartPrice,
                        true
                    )
                    LotDialogTextField(
                        "Время лота:",
                        lotState.value.endTime.toString(),
                        changeEndTime,
                        true
                    )
                    Button(
                        onClick = {
                            submitLot()
                        },
                        modifier = Modifier.padding(15.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple40,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Создать лот",
                        )
                    }
                } else {
                    if (lotState.value.generatedLot == null) {
                        LotDialogTextField(
                            "Запрос:",
                            lotState.value.request,
                            changeRequest,
                            false
                        )
                        Button(
                            onClick = {
                                generateLot()
                                keyboardController?.hide()
                            },
                            modifier = Modifier.padding(15.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Purple40,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Отправить запрос",
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (isChangeGenerateLot) {
                                item {
                                    LotDialogTextField(
                                        "Что изменить:",
                                        lotState.value.request,
                                        changeRequest,
                                        false
                                    )
                                    Button(
                                        onClick = {
                                            changeGenerateLot()
                                            keyboardController?.hide()
                                            isChangeGenerateLot = false
                                        },
                                        modifier = Modifier.padding(15.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Purple40,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "Отправить запрос",
                                        )
                                    }
                                }
                            }
                            item {
                                LotDialogTextField(
                                    "Название:",
                                    lotState.value.generatedLot!!.title,
                                    {},
                                    false,
                                    true,
                                    false
                                )
                            }
                            item {
                                LotDialogTextField(
                                    "Описание:",
                                    lotState.value.generatedLot!!.description,
                                    changeDescription,
                                    false,
                                    true,
                                    false
                                )
                            }
                            item {
                                LotDialogTextField(
                                    "Изображение:",
                                    lotState.value.generatedLot!!.imageUrl,
                                    changeImageUrl,
                                    false,
                                    true,
                                    false
                                )
                            }
                            item {
                                LotDialogTextField(
                                    "Стартовая цена:",
                                    lotState.value.generatedLot!!.startPrice.toString(),
                                    changeStartPrice,
                                    true,
                                    true,
                                    false
                                )
                            }
                            if (!isChangeGenerateLot) {
                                item {
                                    Button(
                                        onClick = {
                                            submitGenerateLot()
                                        },
                                        modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 5.dp, bottom = 5.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Purple40,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "Создать лот",
                                        )
                                    }
                                }
                                item {
                                    Button(
                                        onClick = {
                                            isChangeGenerateLot = true
                                        },
                                        modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 5.dp, bottom = 5.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Purple40,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "Изменить лот",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotDialogTextField(
    label: String,
    value: String,
    onValueChanged: (String) -> Unit,
    isNumber: Boolean,
    readOnly: Boolean = false,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
        shape = RoundedCornerShape(10.dp),
        singleLine = singleLine,
        readOnly = readOnly,
        keyboardOptions = if (isNumber) KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ) else KeyboardOptions.Default,
        colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = Purple40,
            unfocusedBorderColor = Purple40,
            focusedTextColor = Purple40,
            unfocusedTextColor = Purple40,
            cursorColor = Purple40,
            focusedLabelColor = Purple40,
            unfocusedLabelColor = Purple40
        ),
        label = {
            Text(text = label)
        }
    )
}

@Composable
fun ChipGroupCompose(
    chipList: List<String>,
    selected: String,
    changeSelected: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .padding(start = 10.dp, top = 15.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        chipList.forEach { it ->
            Chip(
                title = it,
                selected = selected,
                onSelected = {
                    changeSelected(it)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun Chip(
    title: String,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier
) {
    val isSelected = selected == title
    val background = if (isSelected) Purple40 else Color.White
    val contentColor = if (isSelected) Color.White else Color.Black

    Box(
        modifier = modifier
            .padding(end = 10.dp)
            .height(35.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable {
                onSelected(title)
            }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 9.dp, vertical = 5.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                color = contentColor,
                fontSize = 16.sp
            )
        }
    }
}