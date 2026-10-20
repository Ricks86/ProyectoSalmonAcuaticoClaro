package com.example.aquacheck.view.screens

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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.AquaBackground
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOnDark
import com.example.aquacheck.ui.theme.AquaOnDarkSecondary
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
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
 */
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    val users by authViewModel.users.collectAsState()

    LoginContent(
        users = users,
        onUserSelect = { user ->
            authViewModel.login(user)
            onLoginSuccess()
        }
    )
}

/**
 * Componente visual puro (Stateless) de la pantalla de Login con estética industrial corporativa.
 *
 * Estructura de diseño:
 * - **Barra superior con margen de sistema (topBar)**: Evita superposiciones con la barra de estado de Android
 *   (reloj, batería y notch) mediante [statusBarsPadding]. Aloja el selector interactivo "Roles de Prueba".
 * - **Encabezado Corporativo**: Logo tipográfico "AquaCheck", subtítulo de seguridad y badge de servidor activo.
 * - **Panel de Formulario (Fachada)**: Tarjeta con títulos de bienvenida, campos estilizados para correo/identificador,
 *   contraseña enmascarada, opción de recordar sesión, botón principal CTA naranja y acceso directo a roles de prueba.
 * - **Pie de Página**: Referencia a la regulación de buceo marítimo de Directemar con [navigationBarsPadding].
 *
 * @param users Lista de usuarios simulados disponibles en el sistema.
 * @param onUserSelect Callback invocado para autenticar al usuario seleccionado.
 */
@Composable
fun LoginContent(
    users: List<User>,
    onUserSelect: (User) -> Unit
) {
    var identifier by rememberSaveable { mutableStateOf("jefe.centro@aquachile.cl") }
    var password by rememberSaveable { mutableStateOf("••••••••••••") }
    var rememberDevice by rememberSaveable { mutableStateOf(true) }
    var showTestMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AquaBackground,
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
                Box {
                    // Píldora interactiva para selector de roles de prueba
                    Surface(
                        onClick = { showTestMenu = true },
                        shape = RoundedCornerShape(20.dp),
                        color = AquaSurfaceVariant,
                        border = BorderStroke(1.dp, AquaNavy)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Menú de pruebas para roles simulados",
                                tint = AquaOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Roles de Prueba",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AquaOnDark
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = AquaOrange,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // DropdownMenu anclado a la píldora superior
                    DropdownMenu(
                        expanded = showTestMenu,
                        onDismissRequest = { showTestMenu = false },
                        modifier = Modifier
                            .background(AquaSurface)
                            .border(BorderStroke(1.dp, AquaNavy), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "Seleccionar Rol de Buceo (MVP)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = AquaOrange,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        HorizontalDivider(color = AquaNavy)

                        users.forEach { user ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = user.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AquaOnDark
                                        )
                                        Text(
                                            text = user.role.displayName(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AquaOrange
                                        )
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = AquaOrange,
                                        modifier = Modifier.size(20.dp)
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // 1. Encabezado Corporativo
                CorporateHeader()

                Spacer(modifier = Modifier.height(28.dp))

                // 2. Tarjeta Contenedora del Formulario de Acceso
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AquaNavy),
                    colors = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        // Textos de Bienvenida
                        Text(
                            text = "Control y Pre-Chequeo Cero Omisiones",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AquaOnDark
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Sistema Digital de Buceo Seguro Acuícola. Ingrese sus credenciales operativas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AquaOnDarkSecondary
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Campo 1: Identificador Operativo
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text("Correo Electrónico / Identificador Operativo") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = AquaOrange
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AquaOrange,
                                unfocusedBorderColor = AquaNavy,
                                focusedLabelColor = AquaOrange,
                                unfocusedLabelColor = AquaOnDarkSecondary,
                                focusedTextColor = AquaOnDark,
                                unfocusedTextColor = AquaOnDark,
                                cursorColor = AquaOrange,
                                focusedContainerColor = AquaSurfaceVariant.copy(alpha = 0.5f),
                                unfocusedContainerColor = AquaSurfaceVariant.copy(alpha = 0.3f)
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Campo 2: Contraseña de Acceso con ofuscación
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Contraseña de Acceso") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = AquaOrange
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AquaOrange,
                                unfocusedBorderColor = AquaNavy,
                                focusedLabelColor = AquaOrange,
                                unfocusedLabelColor = AquaOnDarkSecondary,
                                focusedTextColor = AquaOnDark,
                                unfocusedTextColor = AquaOnDark,
                                cursorColor = AquaOrange,
                                focusedContainerColor = AquaSurfaceVariant.copy(alpha = 0.5f),
                                unfocusedContainerColor = AquaSurfaceVariant.copy(alpha = 0.3f)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Checkbox: Recordar sesión en este dispositivo
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = rememberDevice,
                                onCheckedChange = { rememberDevice = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = AquaOrange,
                                    uncheckedColor = AquaNavy,
                                    checkmarkColor = Color.Black
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Recordar sesión en este dispositivo",
                                style = MaterialTheme.typography.bodySmall,
                                color = AquaOnDarkSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Botón Principal de Inicio de Sesión (CTA Grande Naranja)
                        Button(
                            onClick = {
                                // Selección por defecto del rol "Jefe de Centro" para agilizar el MVP
                                val defaultUser = users.find { it.role == UserRole.JEFE_DE_CENTRO }
                                    ?: users.firstOrNull()
                                if (defaultUser != null) {
                                    onUserSelect(defaultUser)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AquaOrange
                            )
                        ) {
                            Text(
                                text = "Iniciar Sesión en AquaCheck",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Acceso secundario directo dentro del formulario para cambiar de rol
                        TextButton(
                            onClick = { showTestMenu = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = AquaOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Cambiar a otro rol simulado (Buzo, Supervisor...)",
                                style = MaterialTheme.typography.bodySmall,
                                color = AquaOrange,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 3. Pie de Página (Footer con Compliance Legal)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "AquaCheck © 2026 - Cumplimiento Normativo Directemar",
                    style = MaterialTheme.typography.labelSmall,
                    color = AquaOnDarkSecondary.copy(alpha = 0.7f),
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
        modifier = Modifier.fillMaxWidth()
    ) {
        // Título de la marca en alta visibilidad
        Text(
            text = "AquaCheck",
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 38.sp),
            fontWeight = FontWeight.ExtraBold,
            color = AquaOrange,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Subtítulo técnico industrial
        Text(
            text = "BUCEO SEGURO ACUÍCOLA",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = AquaOnDark,
            letterSpacing = 2.5.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Indicador de estado de conexión segura simulado (Badge de estado operativo)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(AquaNavy.copy(alpha = 0.35f))
                .border(BorderStroke(1.dp, AquaNavy), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(AquaSuccess)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Servidor Seguro Operativo v1.2-MVP",
                style = MaterialTheme.typography.labelSmall,
                color = AquaOnDarkSecondary,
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
                User(1, "Carlos Mendoza", UserRole.BUZO),
                User(2, "María González", UserRole.SUPERVISOR),
                User(3, "Ana Castillo",   UserRole.PREVENCIONISTA),
                User(4, "Roberto Silva",  UserRole.JEFE_DE_CENTRO),
                User(5, "David Paredes",  UserRole.BUZO_DE_EMERGENCIA)
            ),
            onUserSelect = {}
        )
    }
}

