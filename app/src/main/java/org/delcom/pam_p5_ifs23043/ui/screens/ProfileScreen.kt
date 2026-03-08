package org.delcom.pam_p5_ifs23043.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p5_ifs23043.R
import org.delcom.pam_p5_ifs23043.helper.ConstHelper
import org.delcom.pam_p5_ifs23043.helper.RouteHelper
import org.delcom.pam_p5_ifs23043.helper.ToolsHelper
import org.delcom.pam_p5_ifs23043.network.todos.data.ResponseUserData
import org.delcom.pam_p5_ifs23043.ui.components.BottomNavComponent
import org.delcom.pam_p5_ifs23043.ui.components.LoadingUI
import org.delcom.pam_p5_ifs23043.ui.components.TopAppBarComponent
import org.delcom.pam_p5_ifs23043.ui.components.TopAppBarMenuItem
import org.delcom.pam_p5_ifs23043.ui.viewmodels.*

@Composable
fun ProfileScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    todoViewModel: TodoViewModel
) {

    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateTodo by todoViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf<ResponseUserData?>(null) }
    var authToken by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true

        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }

        authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        todoViewModel.getProfile(authToken ?: "")
    }

    LaunchedEffect(uiStateTodo.profile) {
        if (uiStateTodo.profile !is ProfileUIState.Loading) {
            isLoading = false
            if (uiStateTodo.profile is ProfileUIState.Success) {
                profile = (uiStateTodo.profile as ProfileUIState.Success).data
            }
        }
    }

    if (isLoading || profile == null) {
        LoadingUI()
        return
    }

    val menuItems = listOf(
        TopAppBarMenuItem(
            text = "Edit Profile",
            icon = Icons.Default.Edit,
            route = ConstHelper.RouteNames.ProfileEdit.path
        ),
        TopAppBarMenuItem(
            text = "Logout",
            icon = Icons.AutoMirrored.Filled.Logout,
            route = null,
            onClick = { authViewModel.logout(authToken ?: "") }
        )
    )

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout is AuthLogoutUIState.Success ||
            uiStateAuth.authLogout is AuthLogoutUIState.Error
        ) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    Scaffold(
        bottomBar = { BottomNavComponent(navController = navController) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            TopAppBarComponent(
                navController = navController,
                title = "PROFIL PENGGUNA",
                showBackButton = false,
                customMenuItems = menuItems
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {

                ProfileHeader(profile!!)

                Spacer(modifier = Modifier.height(70.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {

                    InfoCard(
                        icon = Icons.Default.Person,
                        title = "Username",
                        value = profile!!.username
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoCard(
                        icon = Icons.Default.Person,
                        title = "Bio",
                        value = profile!!.bio ?: "User belum menambahkan bio"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoCard(
                        icon = Icons.Default.Fingerprint,
                        title = "User ID",
                        value = profile!!.id
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoCard(
                        icon = Icons.Default.Fingerprint,
                        title = "Status Akun",
                        value = "Pengguna Aktif"
                    )

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun ProfileHeader(profile: ResponseUserData) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AsyncImage(
                model = ToolsHelper.getUserImage(profile.id),
                contentDescription = "Foto Profil",
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = profile.name,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Text(
                text = "@${profile.username}",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun InfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {

    Card(
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {

                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}