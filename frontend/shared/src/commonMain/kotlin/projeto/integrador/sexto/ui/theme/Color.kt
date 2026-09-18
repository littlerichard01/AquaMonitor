package projeto.integrador.sexto.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// Brand Identity & System Tokens
// ============================================================================
val DeepAbyss = Color(0xFF04182E)          // Fundo oceânico principal
val OceanBlue = Color(0xFF0B3C68)          // Cor de cartões e superfícies escuras
val OceanBlueContainer = Color(0xFF24436E) // Fundo intermediário (campos de texto)
val BiolumeCyan = Color(0xFF00F0FF)        // Acento principal, botões e destaques
val CoralPink = Color(0xFFFF5E8C)          // Acento secundário / erros visuais suaves
val HealthyNeon = Color(0xFF00FF85)        // Métrica segura / status saudável
val LiquidSlate = Color(0xFF7BA8BC)        // Texto de apoio, bordas e labels
val PureWhite = Color(0xFFFFFFFF)

// ============================================================================
// CORES CLARAS (Tema Light)
// Cada cor tem o papel semantico;
//   primary -> cor principal de destaque (botoes, CTAs, chips ativos)
//   onPrimary -> texto/icones DESENHADOS SOBRE a cor primary
//   primaryContainer -> fundo para elementos menos destacados que usam primary
//   onPrimaryContainer -> texto sobre primaryContainer
// O mesmo padrao vale para secondary, tertiary, surface, background, error.
// ============================================================================
val LightPrimary = Color(0xFF007599)
val LightOnPrimary = PureWhite
val LightPrimaryContainer = Color(0xFFB8EAFF)
val LightOnPrimaryContainer = Color(0xFF001F2A)

val LightSecondary = OceanBlue
val LightOnSecondary = PureWhite
val LightSecondaryContainer = Color(0xFFD3E4FE)
val LightOnSecondaryContainer = Color(0xFF061B30)

val LightTertiary = CoralPink
val LightOnTertiary = PureWhite
val LightTertiaryContainer = Color(0xFFFFD9E2)
val LightOnTertiaryContainer = Color(0xFF3F001D)

val LightError = Color(0xFFBA1A1A)
val LightOnError = PureWhite
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)

val LightBackground = Color(0xFFF0F5FA)
val LightOnBackground = Color(0xFF0F1E28)

val LightSurface = Color(0xFFF0F5FA)
val LightOnSurface = Color(0xFF0F1E28)
val LightSurfaceVariant = Color(0xFFD6E3EC)
val LightOnSurfaceVariant = Color(0xFF3E4E59)

val LightOutline = LiquidSlate
val LightOutlineVariant = Color(0xFFB5CAD5)

// ============================================================================
// CORES ESCURAS (Tema Dark )
// Mantem os mesmos papeis semanticos
// ============================================================================
val DarkPrimary = BiolumeCyan
val DarkOnPrimary = Color(0xFF003644)
val DarkPrimaryContainer = OceanBlue
val DarkOnPrimaryContainer = BiolumeCyan

val DarkSecondary = LiquidSlate
val DarkOnSecondary = DeepAbyss
val DarkSecondaryContainer = OceanBlueContainer
val DarkOnSecondaryContainer = PureWhite

val DarkTertiary = CoralPink
val DarkOnTertiary = Color(0xFF5E002B)
val DarkTertiaryContainer = Color(0xFF830F41)
val DarkOnTertiaryContainer = Color(0xFFFFD9E2)

val DarkError = CoralPink
val DarkOnError = Color(0xFF4A0018)
val DarkErrorContainer = Color(0xFF7A1333)
val DarkOnErrorContainer = Color(0xFFFFD9E2)

val DarkBackground = DeepAbyss
val DarkOnBackground = PureWhite

val DarkSurface = DeepAbyss
val DarkOnSurface = PureWhite
val DarkSurfaceVariant = OceanBlueContainer
val DarkOnSurfaceVariant = LiquidSlate

val DarkOutline = LiquidSlate
val DarkOutlineVariant = Color(0xFF1B3556)