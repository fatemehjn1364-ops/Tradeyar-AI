package ir.tradeyar.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

private val Navy = Color(0xFF101827)
private val Panel = Color(0xFF1A2638)
private val Green = Color(0xFF26C281)
private val Red = Color(0xFFFF647C)
private val Muted = Color(0xFF9AA9BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TradeYarApp() }
    }
}

@Composable
fun TradeYarApp() {
    var symbol by remember { mutableStateOf("BTC/IRT") }
    var timeframe by remember { mutableStateOf("15m") }
    var simulatedTrades by remember { mutableIntStateOf(0) }
    var showInfo by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Green, background = Navy, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Navy) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("تریدیار هوشمند", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("TradeYar AI  •  نسخه آزمایشی ۰٫۱", color = Muted, fontSize = 12.sp)
                    }
                    Box(Modifier.background(Color(0xFF174B3B), RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 7.dp)) {
                        Text("● شبیه‌ساز", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("BTC/IRT", "ETH/IRT", "USDT/IRT").forEach { item ->
                        FilterChip(selected = symbol == item, onClick = { symbol = item }, label = { Text(item) })
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$symbol", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("قیمت نمایشی", color = Muted, fontSize = 12.sp)
                        }
                        Text(if (symbol.startsWith("BTC")) "۳٬۴۵۰٬۰۰۰٬۰۰۰ تومان" else if (symbol.startsWith("ETH")) "۱۸۲٬۰۰۰٬۰۰۰ تومان" else "۹۲٬۰۰۰ تومان", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("این قیمت‌ها نمونه‌اند و به بازار زنده متصل نیستند", color = Muted, fontSize = 11.sp)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("1m", "5m", "15m", "30m", "1h", "4h", "1d", "1w").forEach { tf ->
                                FilterChip(selected = timeframe == tf, onClick = { timeframe = tf }, label = { Text(tf) })
                            }
                        }
                        CandleChart(Modifier.fillMaxWidth().height(170.dp))
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("خروجی موتور تحلیل", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("نمونه آموزشی", color = Muted, fontSize = 11.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("وضعیت سیگنال", color = Muted)
                            Text("انتظار (WAIT)", color = Color(0xFFFFC857), fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("قدرت سیگنال", color = Muted); Text("—", color = Color.White)
                        }
                        HorizontalDivider(color = Color(0xFF34445A))
                        Text("تا اتصال داده واقعی، هیچ نقطه ورود یا قیمت هدفی محاسبه نمی‌شود.", color = Muted, fontSize = 12.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricCard("ریسک هر معامله", "۱٪", Modifier.weight(1f))
                    MetricCard("معاملات فرضی", simulatedTrades.toString(), Modifier.weight(1f))
                    MetricCard("حالت اجرا", "آزمایشی", Modifier.weight(1f))
                }
                Button(onClick = { simulatedTrades++ }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Green), shape = RoundedCornerShape(14.dp)) {
                    Text("ثبت معامله فرضی", color = Navy, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = { showInfo = true }, modifier = Modifier.fillMaxWidth()) { Text("وضعیت اتصال و ایمنی") }
                Text("معاملات واقعی و API هنوز فعال نیستند. این نسخه فقط رابط و شبیه‌ساز اولیه است.", color = Muted, fontSize = 11.sp)
            }
        }
    }
    if (showInfo) AlertDialog(onDismissRequest = { showInfo = false }, confirmButton = { TextButton(onClick = { showInfo = false }) { Text("متوجه شدم") } }, title = { Text("وضعیت پروژه") }, text = { Text("اتصال زنده بیت‌پین هنوز پیاده‌سازی نشده است. بیت‌پین محیط آزمایشی رسمی ندارد؛ بنابراین معامله فرضی باید داخل برنامه شبیه‌سازی شود. کلید API را داخل اپ یا چت وارد نکنید.") })
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = Muted, fontSize = 10.sp); Spacer(Modifier.height(5.dp)); Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun CandleChart(modifier: Modifier = Modifier) {
    val candles = remember { List(32) { i ->
        val base = 0.48f + 0.16f * kotlin.math.sin(i * 0.42f) + (i * 0.003f)
        val open = base + if (i % 2 == 0) 0.025f else -0.02f
        val close = base + if (i % 3 == 0) -0.035f else 0.03f
        floatArrayOf(open, close, min(open, close) - 0.035f, max(open, close) + 0.04f)
    } }
    Canvas(modifier) {
        val w = size.width; val h = size.height
        for (i in 1..3) drawLine(Color(0xFF304056), Offset(0f, h * i / 4), Offset(w, h * i / 4), 1f)
        val slot = w / candles.size
        candles.forEachIndexed { i, c ->
            val x = slot * (i + 0.5f)
            val up = c[1] >= c[0]
            val color = if (up) Green else Red
            val y = { v: Float -> h * (1f - v.coerceIn(0.08f, 0.92f)) }
            drawLine(color, Offset(x, y(c[3])), Offset(x, y(c[2])), 2f)
            val top = min(y(c[0]), y(c[1])); val bottom = max(y(c[0]), y(c[1]))
            drawRect(color, topLeft = Offset(x - slot * 0.28f, top), size = androidx.compose.ui.geometry.Size(slot * 0.56f, max(4f, bottom - top)))
        }
    }
}
