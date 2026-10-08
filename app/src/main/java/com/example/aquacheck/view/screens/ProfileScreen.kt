package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.viewmodel.ProfileViewModel

// ─── Pantalla Perfil (Stateful) ───────────────────────────────────────────────

/**
 * Pantalla de Perfil del usuario activo.
 *
 * Crea el [ProfileViewModel] inyectando el usuario y el callback de logout
 * provenientes de [AppNavigation]. Observa [ProfileViewModel.saveSuccess]
 * para mostrar una Snackbar de confirmación sin necesidad de diálogos modales.
 *
 * @param loggedInUser El usuario cuya sesión está activa. Pasado desde [AppNavigation].
 * @param onLogout Callback que limpia la sesión y navega al Login con `popUpTo` inclusivo.
 */
@Composable
fun ProfileScreen(
    loggedInUser: User,
    onLogout    : () -> Unit
) {
    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(loggedInUser, onLogout)
    )

    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar Snackbar cuando el guardado simulado sea exitoso
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            snackbarHostState.showSnackbar("Perfil actualizado correctamente")
            viewModel.onSaveHandled()
        }
    }

    ProfileContent(
        user             = viewModel.loggedInUser,
        simulatedEmail   = viewModel.simulatedEmail,
        simulatedCenter  = viewModel.simulatedCenter,
        snackbarHostState = snackbarHostState,
        onSave           = { viewModel.saveProfile() },
        onLogout         = { viewModel.logout() }
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del Perfil. Stateless.
 *
 * Estructura:
 * 1. Avatar circular con inicial del nombre y tarjeta de identidad de rol.
 * 2. Sección "Datos de contacto" con TextFields en modo solo lectura.
 * 3. Sección "Actividad" con stats simulados.
 * 4. FAB naranja para "Guardar cambios" (simulado).
 * 5. Botón rojo prominente de "Cerrar sesión" al final del scroll.
 *
 * @param user El usuario activo cuyos datos se muestran.
 * @param simulatedEmail Email de contacto generado automáticamente.
 * @param simulatedCenter Centro de operaciones asignado (simulado).
 * @param snackbarHostState Estado del Snackbar para mostrar confirmación de guardado.
 * @param onSave Callback al presionar el FAB "Guardar cambios".
 * @param onLogout Callback al presionar "Cerrar sesión".
 */
@Composable
fun ProfileContent(
    user              : User,
    simulatedEmail    : String,
    simulatedCenter   : String,
    snackbarHostState : SnackbarHostState,
    onSave            : () -> Unit,
    onLogout          : () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick        = onSave,
                icon           = { Icon(Icons.Default.Check, contentDescription = null) },
                text           = { Text("Guardar cambios", fontWeight = FontWeight.Bold) },
                containerColor = AquaOrange,
                contentColor   = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier       = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // ── Cabecera: Avatar + Tarjeta de rol ─────────────────────────────
            item {
                ProfileHeader(user = user)
                Spacer(Modifier.height(24.dp))
            }

            // ── Sección: Datos de contacto ────────────────────────────────────
            item {
                SectionLabel(text = "Datos de contacto")
                Spacer(Modifier.height(12.dp))
            }
            item {
                ReadOnlyField(label = "Nombre completo", value = user.name)
                Spacer(Modifier.height(12.dp))
            }
            item {
                ReadOnlyField(label = "Correo electrónico", value = simulatedEmail)
                Spacer(Modifier.height(12.dp))
            }
            item {
                ReadOnlyField(label = "Centro asignado", value = simulatedCenter)
                Spacer(Modifier.height(24.dp))
            }

            // ── Sección: Actividad simulada ───────────────────────────────────
            item {
                SectionLabel(text = "Actividad en la app")
                Spacer(Modifier.height(12.dp))
            }
            item {
                ActivityStatsCard()
                Spacer(Modifier.height(32.dp))
            }

            // ── Separador visual ──────────────────────────────────────────────
            item {
                HorizontalDivider(color = AquaSurfaceVariant)
                Spacer(Modifier.height(24.dp))
            }

            // ── Botón de cierre de sesión ─────────────────────────────────────
            item {
                LogoutButton(onClick = onLogout)
                // Espacio para que el FAB no tape el botón al hacer scroll
                Spacer(Modifier.height(80.dp))
            }
        }
    }
}

// ─── Componentes de la pantalla ───────────────────────────────────────────────

/**
 * Cabecera del perfil: avatar circular con inicial + tarjeta de rol.
 *
 * El avatar usa las iniciales del nombre porque en el MVP no hay subida de
 * imágenes de perfil. El color de fondo del avatar es [AquaNavy] para mantener
 * la coherencia con la paleta de la marca.
 *
 * @param user El usuario activo.
 */
@Composable
fun ProfileHeader(user: User) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = Modifier.fillMaxWidth()
    ) {
        // Avatar circular con inicial
        Card(
            shape    = CircleShape,
            colors   = CardDefaults.cardColors(containerColor = AquaNavy),
            modifier = Modifier.size(88.dp)
        ) {
            Column(
                modifier            = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text(
                    text       = user.name.first().uppercaseChar().toString(),
                    style      = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color      = AquaOrange
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text       = user.name,
            style      = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(4.dp))

        // Tarjeta destacada con el rol oficial
        OutlinedCard(
            border = BorderStroke(1.dp, AquaOrange),
            colors = CardDefaults.outlinedCardColors(
                containerColor = AquaOrange.copy(alpha = 0.08f)
            ),
            shape  = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector        = Icons.Default.Person,
                    contentDescription = null,
                    tint               = AquaOrange,
                    modifier           = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text       = user.role.displayName(),
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color      = AquaOrange
                )
            }
        }
    }
}

/**
 * Etiqueta de sección para separar visualmente los grupos de campos del perfil.
 * @param text Título de la sección.
 */
@Composable
fun SectionLabel(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector        = Icons.Default.Settings,
            contentDescription = null,
            tint               = AquaOrange,
            modifier           = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text       = text,
            style      = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color      = AquaOrange
        )
    }
}

/**
 * Campo de texto en modo solo lectura para mostrar datos del perfil.
 *
 * Se usa `OutlinedTextField` con `readOnly = true` en lugar de un simple `Text`
 * para mantener consistencia visual con el formulario de edición del Sprint 2
 * y para que la experiencia de usuario sea coherente en toda la app.
 *
 * @param label Etiqueta descriptiva del campo (ej. "Nombre completo").
 * @param value Valor a mostrar (proviene de [ProfileViewModel]).
 */
@Composable
fun ReadOnlyField(label: String, value: String) {
    OutlinedTextField(
        value         = value,
        onValueChange = {},
        label         = { Text(label) },
        readOnly      = true,
        modifier      = Modifier.fillMaxWidth(),
        colors        = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor  = AquaSurfaceVariant,
            unfocusedLabelColor   = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledBorderColor   = AquaSurfaceVariant,
            disabledTextColor     = MaterialTheme.colorScheme.onSurface,
            disabledLabelColor    = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

/**
 * Tarjeta con estadísticas de actividad del usuario en la app.
 *
 * Los valores son simulados: en una versión con backend, se consultarían
 * agregaciones reales sobre los registros del usuario logueado.
 */
@Composable
fun ActivityStatsCard() {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = AquaSurface),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            StatItem(
                value    = "12",
                label    = "Chequeos\nrealizados",
                modifier = Modifier.weight(1f)
            )
            StatItem(
                value    = "3",
                label    = "Planes\nactivos",
                modifier = Modifier.weight(1f)
            )
            StatItem(
                value    = "98%",
                label    = "Tasa de\naprobación",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Elemento individual de estadística: valor grande + etiqueta descriptiva.
 *
 * @param value El número o porcentaje a mostrar (ej. "12", "98%").
 * @param label Descripción de la métrica en dos líneas.
 * @param modifier Modificador externo para distribución en la grilla.
 */
@Composable
fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = modifier
    ) {
        Text(
            text       = value,
            style      = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color      = AquaOrange
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text  = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Botón prominente de "Cerrar sesión" en la parte inferior del perfil.
 *
 * El color rojo ([AquaDanger]) comunica semánticamente que la acción es
 * destructiva (fin de sesión). Se usa un botón de ancho completo para que
 * sea fácil de presionar en pantallas táctiles.
 *
 * @param onClick Callback que invoca [ProfileViewModel.logout].
 */
@Composable
fun LogoutButton(onClick: () -> Unit) {
    Button(
        onClick  = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        colors   = ButtonDefaults.buttonColors(
            containerColor = AquaDanger,
            contentColor   = MaterialTheme.colorScheme.onPrimary
        ),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text       = "Cerrar sesión",
            style      = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun ProfileContentPreview() {
    AquaCheckTheme {
        ProfileContent(
            user              = User(3, "María González", UserRole.SUPERVISOR),
            simulatedEmail    = "maria.gonzalez@aquachile.cl",
            simulatedCenter   = "Centro Puerto Montt — Región de Los Lagos",
            snackbarHostState = remember { SnackbarHostState() },
            onSave            = {},
            onLogout          = {}
        )
    }
}
