package com.example.aquacheck.view.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOnDark
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSurface

/**
 * Componente atómico reutilizable del Design System que consolida la identidad visual del usuario
 * (avatar circular corporativo, badge de rol, nombre completo, correo institucional,
 * centro de cultivo asignado y botón de cierre de sesión).
 *
 * Aplica el principio DRY al unificar la presentación entre perfiles operativos y administrativos.
 *
 * @param user Usuario autenticado en el sistema.
 * @param simulatedEmail Correo electrónico corporativo simulado.
 * @param simulatedCenter Centro de cultivo asignado.
 * @param onLogout Callback para cerrar la sesión y regresar a la pantalla de Login.
 * @param modifier Modificador opcional de Compose.
 */
@Composable
fun ProfileHeaderCard(
    user           : User,
    simulatedEmail : String,
    simulatedCenter: String,
    onLogout       : () -> Unit,
    modifier       : Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = AquaSurface),
        border   = BorderStroke(1.dp, AquaNavy)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar circular con placeholder e icono corporativo
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(AquaNavy)
                        .border(BorderStroke(2.dp, AquaOrange), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = Icons.Default.Person,
                        contentDescription = null,
                        tint               = AquaOrange,
                        modifier           = Modifier.size(34.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Badge superior de rol
                    Surface(
                        shape  = RoundedCornerShape(4.dp),
                        color  = AquaNavy,
                        border = BorderStroke(1.dp, AquaOrange)
                    ) {
                        Text(
                            text       = user.role.displayName().uppercase(),
                            color      = AquaOrange,
                            style      = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier   = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text       = user.name,
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOnDark
                    )

                    Text(
                        text  = simulatedEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text  = simulatedCenter,
                        style = MaterialTheme.typography.bodySmall,
                        color = AquaOrange
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Botón Outlined rojo para cerrar sesión
            OutlinedButton(
                onClick  = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape    = RoundedCornerShape(8.dp),
                border   = BorderStroke(1.dp, AquaDanger),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = AquaDanger)
            ) {
                Icon(
                    imageVector        = Icons.Default.Settings,
                    contentDescription = null,
                    modifier           = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = "Cerrar Sesión",
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
