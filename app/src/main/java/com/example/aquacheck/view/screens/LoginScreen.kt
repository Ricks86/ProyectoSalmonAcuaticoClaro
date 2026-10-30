package com.example.aquacheck.view.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.viewmodel.AuthViewModel

/**
 * Pantalla de inicio de sesión de AquaCheck (Componente Stateful).
 *
 * Administra el estado de la sesión conectándose a [AuthViewModel].
 * Observa la lista de usuarios precargados en la base de datos local y
 * ofrece dos vías de acceso:
 * 1. Acceso directo por defecto con el rol de "Jefe de Centro".
 * 2. Acceso selectivo para demostraciones mediante un menú contextual sutil en la barra superior.
 *
 * @param authViewModel ViewModel compartido que gestiona la autenticación y el usuario activo.
 * @param onLoginSuccess Callback de navegación ejecutado cuando la sesión se inicia con éxito.
 * @param isDarkTheme Estado del tema actual (`true` para Modo Bodega / oscuro, `false` para Modo Sol / claro).
 * @param onToggleTheme Callback invocado al pulsar el botón conmutador de tema.
 */
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val users by authViewModel.users.collectAsState()

    LoginContent(
        users         = users,
        onUserSelect  = { user ->
            authViewModel.login(user)
            onLoginSuccess()
        },
        isDarkTheme   = isDarkTheme,
        onToggleTheme = onToggleTheme
    )
}

/**
 * Componente visual puro (Stateless) de la pantalla de Login con estética industrial corporativa.
 *
 * Estructura de diseño:
 * - **Barra superior con margen de sistema (topBar)**: Evita superposiciones con la barra de estado de Android
 *   (reloj, batería y notch) mediante [statusBarsPadding]. Aloja el selector interactivo "Roles de Prueba" y
 *   el conmutador de Modo Sol ☀️ / Modo Bodega 🌙.
 * - **Encabezado Corporativo**: Logo tipográfico "AquaCheck", subtítulo de seguridad y badge de servidor activo.
 * - **Panel de Formulario (Fachada)**: Tarjeta con títulos de bienvenida, campos estilizados para correo/identificador,
 *   contraseña enmascarada, opción de recordar sesión, botón principal CTA naranja y acceso directo a roles de prueba.
 * - **Pie de Página**: Referencia a la regulación de buceo marítimo de Directemar con [navigationBarsPadding].
 *
 * @param users Lista de usuarios simulados disponibles en el sistema.
 * @param onUserSelect Callback invocado para autenticar al usuario seleccionado.
 * @param isDarkTheme Estado del tema actual.
 * @param onToggleTheme Callback para alternar entre Modo Sol y Modo Bodega.
 */
@Composable
fun LoginContent(
    users: List<User>,
    onUserSelect: (User) -> Unit,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    var identifier by rememberSaveable { mutableStateOf("jefe.centro@aquachile.cl") }
    var password by rememberSaveable { mutableStateOf("••••••••••••") }
    var rememberDevice by rememberSaveable { mutableStateOf(true) }
    var showTestMenu by remember { mutableStateOf(false) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            // En LoginScreen con fondo claro (#EDF4FC), los íconos de la barra de estado
            // deben ser oscuros para contrastar nítidamente (isAppearanceLightStatusBars = true).
            // En modo oscuro (#050B15), deben ser claros (isAppearanceLightStatusBars = false).
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDarkTheme
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // ─── Barra superior con protección de insets de sistema ───────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Conmutador interactivo Modo Sol / Modo Bodega
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector        = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkTheme) "Cambiar a Modo Sol" else "Cambiar a Modo Bodega",
                        tint               = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    // Píldora interactiva para selector de roles de prueba
                    Surface(
                        onClick = { showTestMenu = true },
                        shape   = RoundedCornerShape(20.dp),
                        color   = MaterialTheme.colorScheme.surfaceVariant,
                        border  = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector        = Icons.Default.Settings,
                                contentDescription = "Menú de pruebas para roles simulados",
                                tint               = MaterialTheme.colorScheme.primary,
                                modifier           = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text       = "Roles de Prueba",
                                style      = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color      = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector        = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint               = MaterialTheme.colorScheme.primary,
                                modifier           = Modifier.size(16.dp)
                            )
                        }
                    }

                    // DropdownMenu anclado a la píldora superior
                    DropdownMenu(
                        expanded         = showTestMenu,
                        onDismissRequest = { showTestMenu = false },
                        modifier         = Modifier
                            .background(MaterialTheme.colorScheme.surface)
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text       = "Seleccionar Rol de Buceo (MVP)",
                            style      = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.primary,
                            modifier   = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                        users.forEach { user ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text       = user.name,
                                            style      = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color      = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text  = user.role.displayName(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector        = Icons.Default.Person,
                                        contentDescription = null,
                                        tint               = MaterialTheme.colorScheme.primary,
                                        modifier           = Modifier.size(20.dp)
                                    )
                                },
                                onClick = {
                                    showTestMenu = false
                                    onUserSelect(user)
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // 1. Encabezado Corporativo
                CorporateHeader()

                Spacer(modifier = Modifier.height(28.dp))

                // 2. Tarjeta Contenedora del Formulario de Acceso
                OutlinedCard(
                    modifier  = Modifier.fillMaxWidth(),
                    shape     = RoundedCornerShape(16.dp),
                    border    = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.outlinedCardElevation(defaultElevation = 2.dp),
                    colors    = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        // Textos de Bienvenida
                        Text(
                            text       = "Control y Pre-Chequeo Cero Omisiones",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text  = "Sistema Digital de Buceo Seguro Acuícola. Ingrese sus credenciales operativas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        val inputColors = aquaTextFieldColors()

                        // Campo 1: Identificador Operativo
                        OutlinedTextField(
                            value         = identifier,
                            onValueChange = { identifier = it },
                            label         = { Text("Correo Electrónico / Identificador Operativo") },
                            singleLine    = true,
                            leadingIcon   = {
                                Icon(
                                    imageVector        = Icons.Default.Email,
                                    contentDescription = null,
                                    tint               = MaterialTheme.colorScheme.primary
                                )
                            },
                            modifier      = Modifier.fillMaxWidth(),
                            colors        = inputColors
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Campo 2: Contraseña de Acceso con ofuscación
                        OutlinedTextField(
                            value                = password,
                            onValueChange        = { password = it },
                            label                = { Text("Contraseña de Acceso") },
                            singleLine           = true,
                            visualTransformation = PasswordVisualTransformation(),
                            leadingIcon          = {
                                Icon(
                                    imageVector        = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint               = MaterialTheme.colorScheme.primary
                                )
                            },
                            modifier             = Modifier.fillMaxWidth(),
                            colors               = inputColors
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Checkbox: Recordar sesión en este dispositivo
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier          = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked         = rememberDevice,
                                onCheckedChange = { rememberDevice = it },
                                colors          = CheckboxDefaults.colors(
                                    checkedColor   = MaterialTheme.colorScheme.primary,
                                    uncheckedColor = MaterialTheme.colorScheme.outline,
                                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text  = "Recordar sesión en este dispositivo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Botón Principal de Inicio de Sesión (CTA Grande Naranja)
                        Button(
                            onClick = {
                                val defaultUser = users.find { it.role == UserRole.JEFE_DE_CENTRO }
                                    ?: users.firstOrNull()
                                if (defaultUser != null) {
                                    onUserSelect(defaultUser)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape    = RoundedCornerShape(10.dp),
                            colors   = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor   = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(
                                text       = "Iniciar Sesión en AquaCheck",
                                style      = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color      = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Acceso secundario directo dentro del formulario para cambiar de rol
                        TextButton(
                            onClick  = { showTestMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector        = Icons.Default.Person,
                                contentDescription = null,
                                tint               = MaterialTheme.colorScheme.primary,
                                modifier           = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text       = "Cambiar a otro rol simulado (Buzo, Supervisor...)",
                                style      = MaterialTheme.typography.bodySmall,
                                color      = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 3. Pie de Página (Footer con Compliance Legal)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp, bottom = 8.dp)
            ) {
                Text(
                    text      = "AquaCheck © 2026 - Cumplimiento Normativo Directemar",
                    style     = MaterialTheme.typography.labelSmall,
                    color     = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Encabezado corporativo e industrial con isotipo textual, subtítulo y estado operativo.
 *
 * Proporciona identidad visual inmediata al operador antes de ingresar al módulo de buceo.
 */
@Composable
fun CorporateHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = Modifier.fillMaxWidth()
    ) {
        // Título de la marca en alta visibilidad
        Text(
            text          = "AquaCheck",
            style         = MaterialTheme.typography.headlineLarge.copy(fontSize = 38.sp),
            fontWeight    = FontWeight.ExtraBold,
            color         = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Subtítulo técnico industrial
        Text(
            text          = "BUCEO SEGURO ACUÍCOLA",
            style         = MaterialTheme.typography.labelLarge,
            fontWeight    = FontWeight.Bold,
            color         = MaterialTheme.colorScheme.onSurface,
            letterSpacing = 2.5.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Indicador de estado de conexión segura simulado (Badge de estado operativo)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.aquaColors.successContainer)
                .border(BorderStroke(1.dp, MaterialTheme.aquaColors.success), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.aquaColors.success)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text       = "Servidor Seguro Operativo v1.2-MVP",
                style      = MaterialTheme.typography.labelSmall,
                color      = MaterialTheme.aquaColors.onSuccessContainer,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun LoginContentPreview() {
    AquaCheckTheme {
        LoginContent(
            users = listOf(
                User(1, "Pedro Pablo Gómez", UserRole.BUZO),
                User(2, "Carlos Mendoza", UserRole.SUPERVISOR),
                User(4, "Ignacio Silva", UserRole.JEFE_DE_CENTRO)
            ),
            onUserSelect = {}
        )
    }
}
