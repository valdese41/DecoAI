package com.example.decoai.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.decoai.R
import com.example.decoai.components.*
import com.example.decoai.model.DecorationResult
import com.example.decoai.ui.theme.*

@Composable
fun DashboardScreen(
    userName: String,
    onStartDecorating: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Hola, $userName",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NavyLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "DecoAI usa inteligencia artificial para rediseñar tus espacios. Toma una foto, elige un estilo y descubre nuevas formas de transformar tu hogar.",
                fontSize = 15.sp,
                color = TextGray,
                modifier = Modifier.padding(24.dp),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onStartDecorating,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DecoBlue)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Comienza a decorar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
        SectionTitle(title = "Cómo empezar", modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(16.dp))

        TutorialStep(
            number = "1",
            title = "Captura o sube una foto",
            description = "Toma una foto de tu habitación o selecciona una desde tu galería."
        )
        Spacer(modifier = Modifier.height(12.dp))
        TutorialStep(
            number = "2",
            title = "Elige un estilo decorativo",
            description = "Selecciona entre Minimalista, Moderno, Industrial y muchos más."
        )
        Spacer(modifier = Modifier.height(12.dp))
        TutorialStep(
            number = "3",
            title = "Genera tu rediseño",
            description = "Agrega un prompt opcional y deja que la IA transforme tu espacio."
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun TutorialStep(number: String, title: String, description: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(DecoBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = number, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = description, fontSize = 13.sp, color = TextGray)
            }
        }
    }
}

@Composable
fun HistoryScreen(
    results: List<DecorationResult>,
    onDeleteItem: (String) -> Unit,
    onNavigateToCreate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Historial", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.weight(1f))
            if (results.isNotEmpty()) {
                Icon(Icons.Default.FilterList, contentDescription = null, tint = Color.White)
            }
        }
        Text(text = "Tus rediseños recientes", fontSize = 14.sp, color = TextDarkGray)
        Spacer(modifier = Modifier.height(24.dp))

        if (results.isEmpty()) {
            EmptyState(
                title = "Aún no tienes rediseños",
                description = "Cuando generes tu primer rediseño, aparecerá aquí para que puedas revisarlo, compartirlo o eliminarlo.",
                buttonText = "Crear rediseño",
                onButtonClick = onNavigateToCreate
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { it.id }) { result ->
                    HistoryItemCard(
                        title = result.styleName,
                        date = result.date,
                        image = result.imageUri,
                        onDelete = { onDeleteItem(result.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    results: List<DecorationResult>,
    onToggleFavorite: (String) -> Unit,
    onNavigateToCreate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Favoritos", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = "Tus estilos y diseños guardados", fontSize = 14.sp, color = TextDarkGray)
        Spacer(modifier = Modifier.height(24.dp))

        if (results.isEmpty()) {
            EmptyState(
                title = "Aún no tienes favoritos",
                description = "Marca un rediseño como favorito para encontrarlo rápidamente en esta sección.",
                buttonText = "Crear rediseño",
                onButtonClick = onNavigateToCreate
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(results, key = { it.id }) { result ->
                    FavoriteStyleCard(
                        title = result.styleName,
                        image = result.imageUri,
                        isFavorite = result.isFavorite,
                        onToggleFavorite = { onToggleFavorite(result.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
fun EmptyState(title: String, description: String, buttonText: String, onButtonClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.CloudQueue,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = NavyLight
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            fontSize = 14.sp,
            color = TextDarkGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onButtonClick,
            colors = ButtonDefaults.buttonColors(containerColor = DecoBlue),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = buttonText, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileScreen(
    userName: String,
    redesignsCount: Int,
    favoritesCount: Int,
    stylesCount: Int,
    onLogout: () -> Unit
) {
    val scrollState = rememberScrollState()
    var notificationsEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(DecoBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.take(2).uppercase(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(NavyLight)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = userName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = "${userName.lowercase().replace(" ", "")}@email.com", fontSize = 14.sp, color = TextDarkGray)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NavyLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ProfileStat(count = redesignsCount.toString(), label = "Rediseños", icon = Icons.Default.AutoAwesome)
                ProfileStat(count = favoritesCount.toString(), label = "Favoritos", icon = Icons.Default.Favorite)
                ProfileStat(count = stylesCount.toString(), label = "Estilos probados", icon = Icons.Default.Dashboard)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            ProfileOptionItem(icon = Icons.Default.Edit, title = "Editar perfil") { }
            ProfileOptionItem(icon = Icons.Default.Settings, title = "Preferencias") { }
            ProfileOptionItem(icon = Icons.Default.Notifications, title = "Notificaciones", trailing = {
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = DecoBlue)
                )
            }) { }
            ProfileOptionItem(icon = Icons.Default.Lock, title = "Privacidad") { }
            ProfileOptionItem(icon = Icons.AutoMirrored.Filled.Help, title = "Ayuda y soporte") { }
            ProfileOptionItem(icon = Icons.Default.Info, title = "Acerca de DecoAI", trailing = {
                Text(text = "v1.2.0", color = TextDarkGray, fontSize = 14.sp)
            }) { }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)) // Red
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun ProfileStat(count: String, label: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = TextDarkGray, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = count, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = label, fontSize = 11.sp, color = TextDarkGray)
    }
}
