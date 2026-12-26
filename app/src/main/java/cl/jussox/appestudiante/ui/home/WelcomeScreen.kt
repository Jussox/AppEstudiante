package cl.jussox.appestudiante.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.jussox.appestudiante.ui.theme.AppBackground
import cl.jussox.appestudiante.ui.theme.AppLilac
import cl.jussox.appestudiante.ui.theme.AppMuted
import cl.jussox.appestudiante.ui.theme.AppSurface
import cl.jussox.appestudiante.ui.theme.AppText

@Composable
fun WelcomeScreen(onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(AppBackground)) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF10091F), Color(0xFF21103D), Color(0xFF5A2A83), Color(0xFF160D2B))))
            val w = size.width
            val h = size.height
            // estrellas
            listOf(
                Offset(w*.12f,h*.10f), Offset(w*.78f,h*.09f), Offset(w*.88f,h*.22f),
                Offset(w*.22f,h*.29f), Offset(w*.68f,h*.34f), Offset(w*.42f,h*.18f),
                Offset(w*.91f,h*.43f), Offset(w*.08f,h*.48f), Offset(w*.57f,h*.42f)
            ).forEach { drawCircle(Color(0xFFE8D8FF), radius=2.2f, center=it) }
            // montañas lejanas
            val far = Path().apply {
                moveTo(0f,h*.70f); lineTo(w*.18f,h*.57f); lineTo(w*.34f,h*.68f)
                lineTo(w*.56f,h*.52f); lineTo(w*.76f,h*.68f); lineTo(w*.91f,h*.58f)
                lineTo(w,h*.65f); lineTo(w,h); lineTo(0f,h); close()
            }
            drawPath(far, Color(0xFF50306F))
            val near = Path().apply {
                moveTo(0f,h*.80f); lineTo(w*.22f,h*.68f); lineTo(w*.42f,h*.78f)
                lineTo(w*.67f,h*.65f); lineTo(w*.84f,h*.75f); lineTo(w,h*.69f)
                lineTo(w,h); lineTo(0f,h); close()
            }
            drawPath(near, Color(0xFF28163F))
            // brillo de horizonte
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0x665F2A91), Color.Transparent), startY=h*.60f, endY=h*.87f),
                topLeft=Offset(0f,h*.60f), size=Size(w,h*.27f))
            // roca
            drawOval(Color(0xFF160D28), topLeft=Offset(w*.17f,h*.82f), size=Size(w*.66f,h*.12f))
            // gatito sentado de espaldas
            val cat = Color(0xFF080711)
            val body = Path().apply {
                moveTo(w*.42f,h*.88f); cubicTo(w*.39f,h*.82f,w*.40f,h*.77f,w*.45f,h*.75f)
                lineTo(w*.55f,h*.75f); cubicTo(w*.61f,h*.78f,w*.62f,h*.84f,w*.59f,h*.90f)
                lineTo(w*.42f,h*.90f); close()
            }
            drawPath(body, cat)
            val head = Path().apply {
                moveTo(w*.405f,h*.76f); lineTo(w*.405f,h*.70f); lineTo(w*.45f,h*.73f)
                cubicTo(w*.48f,h*.70f,w*.52f,h*.70f,w*.55f,h*.73f)
                lineTo(w*.595f,h*.70f); lineTo(w*.595f,h*.76f)
                cubicTo(w*.58f,h*.81f,w*.42f,h*.81f,w*.405f,h*.76f); close()
            }
            drawPath(head, cat)
            // mochila lila visible sobre la espalda
            drawRoundRect(Color(0xFF9A65D1), topLeft=Offset(w*.405f,h*.795f), size=Size(w*.19f,h*.105f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(18f))
            drawRoundRect(Color(0xFFC59AEF), topLeft=Offset(w*.425f,h*.81f), size=Size(w*.15f,h*.075f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(14f), style=Stroke(width=3f))
            drawLine(Color(0xFFE1C8FF), Offset(w*.46f,h*.82f), Offset(w*.46f,h*.87f), strokeWidth=3f)
            drawLine(Color(0xFFE1C8FF), Offset(w*.54f,h*.82f), Offset(w*.54f,h*.87f), strokeWidth=3f)
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(34.dp))
            Box(
                Modifier.clip(RoundedCornerShape(22.dp)).background(Color(0xFF45216C)).padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.height(48.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("AppEstudiante", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Organiza tus estudios,\nnotas y tareas en un solo lugar",
                color = Color(0xFFE8DDF4), textAlign = TextAlign.Center, fontSize = 15.sp, lineHeight = 22.sp
            )
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC17BFA))
            ) { Text("Comenzar", color = Color(0xFF21102F), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            Spacer(Modifier.height(18.dp))
            Text("Usar sin cuenta", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onContinue).padding(8.dp))
            Spacer(Modifier.height(10.dp))
            Text("Tus datos se guardan en este dispositivo.", color = Color(0xFFBBAACD), fontSize = 11.sp)
        }
    }
}
