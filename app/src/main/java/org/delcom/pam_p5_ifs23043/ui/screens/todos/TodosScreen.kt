package org.delcom.pam_p5_ifs23043.ui.screens.todos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p5_ifs23043.R
import org.delcom.pam_p5_ifs23043.helper.ConstHelper
import org.delcom.pam_p5_ifs23043.helper.RouteHelper
import org.delcom.pam_p5_ifs23043.helper.ToolsHelper
import org.delcom.pam_p5_ifs23043.network.todos.data.ResponseTodoData
import org.delcom.pam_p5_ifs23043.ui.components.BottomNavComponent
import org.delcom.pam_p5_ifs23043.ui.components.LoadingUI
import org.delcom.pam_p5_ifs23043.ui.components.TopAppBarComponent
import org.delcom.pam_p5_ifs23043.ui.components.TopAppBarMenuItem
import org.delcom.pam_p5_ifs23043.ui.viewmodels.AuthUIState
import org.delcom.pam_p5_ifs23043.ui.viewmodels.AuthViewModel
import org.delcom.pam_p5_ifs23043.ui.viewmodels.TodoViewModel
import org.delcom.pam_p5_ifs23043.ui.viewmodels.TodosUIState

@Composable
fun TodosScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    todoViewModel: TodoViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateTodo by todoViewModel.uiState.collectAsState()

    var isInitialLoading by remember { mutableStateOf(false) }
    var isPaginationLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var selectedStatus by remember { mutableStateOf("Semua") }
    var selectedUrgency by remember { mutableStateOf("Semua Urgensi") }

    var todos by remember { mutableStateOf<List<ResponseTodoData>>(emptyList()) }
    var authToken by remember { mutableStateOf<String?>(null) }
    var endOfPaginationReached by remember { mutableStateOf(false) }

    fun fetchTodosData(reset: Boolean = false) {
        if (reset) {
            isInitialLoading = true
            endOfPaginationReached = false
        } else {
            isPaginationLoading = true
        }

        val token = (uiStateAuth.auth as? AuthUIState.Success)?.data?.authToken
        if (token != null) {
            authToken = token
            val isDoneFilter = when (selectedStatus) {
                "Selesai" -> true
                "Belum Selesai" -> false
                else -> null
            }
            val urgencyFilter = if (selectedUrgency == "Semua Urgensi") null else selectedUrgency
            todoViewModel.getAllTodos(token, searchQuery.text, isDoneFilter, urgencyFilter, reset)
        }
    }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        fetchTodosData(reset = true)
    }

    LaunchedEffect(selectedStatus, selectedUrgency) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            fetchTodosData(reset = true)
        }
    }

    LaunchedEffect(uiStateTodo.todos) {
        when (val state = uiStateTodo.todos) {
            is TodosUIState.Success -> {
                isInitialLoading = false
                isPaginationLoading = false
                todos = state.data
                endOfPaginationReached = state.endOfPaginationReached
            }
            is TodosUIState.Error -> {
                isInitialLoading = false
                isPaginationLoading = false
            }
            else -> {}
        }
    }

    if (isInitialLoading) {
        LoadingUI()
        return
    }

    val menuItems = listOf(
        TopAppBarMenuItem(
            text = "Profile",
            icon = Icons.Filled.Person,
            route = ConstHelper.RouteNames.Profile.path
        ),
        TopAppBarMenuItem(
            text = "Logout",
            icon = Icons.AutoMirrored.Filled.Logout,
            route = null,
            onClick = { authViewModel.logout(authToken ?: "") }
        )
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.TodosAdd.path) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        },
        bottomBar = { BottomNavComponent(navController = navController) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            Column {
                TopAppBarComponent(
                    navController = navController,
                    title = "MISSIONS",
                    showBackButton = false,
                    customMenuItems = menuItems,
                    withSearch = true,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onSearchAction = { fetchTodosData(reset = true) }
                )

                // Filters
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatusDropdown(selectedStatus = selectedStatus, onSelect = { selectedStatus = it })
                        UrgencyDropdown(selectedUrgency = selectedUrgency, onSelect = { selectedUrgency = it })
                    }
                }

                TodosUI(
                    todos = todos,
                    onOpen = { todoId -> RouteHelper.to(navController, "todos/${todoId}") },
                    onLoadMore = {
                        if (!isPaginationLoading && !endOfPaginationReached) {
                            fetchTodosData(reset = false)
                        }
                    },
                    isPaginationLoading = isPaginationLoading
                )
            }
        }
    }
}

// ------------------------ DROPDOWNS ------------------------
@Composable
fun StatusDropdown(selectedStatus: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("Semua", "Selesai", "Belum Selesai")

    Column {
        Text(
            text = "STATUS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            letterSpacing = 1.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable { expanded = !expanded }
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = selectedStatus)
                Icon(
                    imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    contentDescription = null
                )
            }
        }

        AnimatedVisibility(expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            ) {
                options.forEach { option ->
                    Text(
                        text = option,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(option)
                                expanded = false
                            }
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun UrgencyDropdown(selectedUrgency: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("Semua Urgensi", "Low", "Medium", "High")

    Column {
        Text(
            text = "URGENCY",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            letterSpacing = 1.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable { expanded = !expanded }
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = selectedUrgency)
                Icon(
                    imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    contentDescription = null
                )
            }
        }

        AnimatedVisibility(expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            ) {
                options.forEach { option ->
                    Text(
                        text = option,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(option)
                                expanded = false
                            }
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}
// ------------------------ TODOS UI ------------------------
@Composable
fun TodosUI(
    todos: List<ResponseTodoData>,
    onOpen: (String) -> Unit,
    onLoadMore: () -> Unit,
    isPaginationLoading: Boolean
) {
    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItemIndex >= todos.size - 1 && todos.isNotEmpty()
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onLoadMore()
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        itemsIndexed(todos) { _, todo -> TodoItemUI(todo, onOpen) }
        if (isPaginationLoading) {
            item {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp).size(32.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (todos.isEmpty() && !isPaginationLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "NO MISSIONS FOUND",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                letterSpacing = 2.sp
            )
        }
    }
}

// ------------------------ TODO ITEM ------------------------
@Composable
fun TodoItemUI(todo: ResponseTodoData, onOpen: (String) -> Unit) {
    val urgency = todo.urgency ?: "Low"
    val urgencyColor = when (urgency) {
        "High" -> Color(0xFFFF5252)
        "Medium" -> Color(0xFFFFD600)
        else -> Color(0xFF00E676)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .clickable { onOpen(todo.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = ToolsHelper.getTodoImage(todo.id, todo.updatedAt),
                    contentDescription = null,
                    placeholder = painterResource(R.drawable.img_placeholder),
                    error = painterResource(R.drawable.img_placeholder),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = todo.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(urgencyColor.copy(alpha = 0.1f))
                            .border(1.dp, urgencyColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = urgency,
                            style = MaterialTheme.typography.labelSmall,
                            color = urgencyColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (todo.isDone) "SELESAI" else "BELUM SELESAI",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (todo.isDone) Color(0xFF00E676) else Color(0xFFFFD600),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}