package com.crg3creator.aviatorinsightspro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import java.util.Locale

private val bg = Color(0xFF090F1C)
private val panel = Color(0xFF142238)
private val cyan = Color(0xFF35D6D0)
private val muted = Color(0xFF91A4BC)
private val white = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val prefs = getSharedPreferences("rounds", MODE_PRIVATE)
  val initial = runCatching { val a=JSONArray(prefs.getString("values","[]")); List(a.length()){a.getDouble(it)}.reversed() }.getOrDefault(emptyList())
  setContent { MaterialTheme(colorScheme=darkColorScheme(background=bg,surface=panel,primary=cyan,onBackground=white,onSurface=white)) {
   var rounds by remember { mutableStateOf(initial) }
   var entry by remember { mutableStateOf("") }
   var error by remember { mutableStateOf("") }
   val sorted=rounds.sorted()
   val median=if(sorted.isEmpty()) 0.0 else if(sorted.size%2==1) sorted[sorted.size/2] else (sorted[sorted.size/2-1]+sorted[sorted.size/2])/2
   fun save(v:List<Double>) { val a=JSONArray(); v.reversed().forEach{a.put(it)}; prefs.edit().putString("values",a.toString()).apply() }
   Column(Modifier.fillMaxSize().background(bg).padding(18.dp)) {
    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(vertical=16.dp)) {
     Text("✈",fontSize=32.sp,color=cyan); Spacer(Modifier.width(12.dp))
     Column { Text("AVIATOR",fontSize=21.sp,fontWeight=FontWeight.Black,color=white,letterSpacing=2.sp); Text("INSIGHTS PRO",fontSize=10.sp,color=cyan,letterSpacing=3.sp) }
    }
    LazyColumn(verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(bottom=24.dp)) {
     item {
      Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(20.dp)).padding(18.dp)) {
       Text("SESSION ANALYTICS",color=muted,fontSize=11.sp,letterSpacing=2.sp)
       Spacer(Modifier.height(14.dp))
       Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        Metric("ROUNDS",rounds.size.toString(),Modifier.weight(1f))
        Metric("AVERAGE","×"+fmt(if(rounds.isEmpty())0.0 else rounds.average()),Modifier.weight(1f))
       }
       Spacer(Modifier.height(10.dp))
       Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        Metric("MEDIAN","×"+fmt(median),Modifier.weight(1f))
        Metric("HIGHEST","×"+fmt(rounds.maxOrNull()?:0.0),Modifier.weight(1f))
       }
      }
     }
     item {
      Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(20.dp)).padding(18.dp)) {
       Text("LOG A COMPLETED ROUND",color=muted,fontSize=11.sp,letterSpacing=1.sp)
       Spacer(Modifier.height(10.dp))
       Row(verticalAlignment=Alignment.CenterVertically) {
        OutlinedTextField(value=entry,onValueChange={entry=it;error=""},modifier=Modifier.weight(1f),singleLine=true,placeholder={Text("Multiplier e.g. 2.45")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
        Spacer(Modifier.width(8.dp))
        Button(onClick={
         val n=entry.trim().replace(',','.').toDoubleOrNull()
         if(n==null||n<1.0||n>100000.0) error="Enter a valid multiplier of 1.00 or higher."
         else { rounds=(listOf(n)+rounds).take(500); save(rounds); entry=""; error="" }
        },colors=ButtonDefaults.buttonColors(containerColor=cyan,contentColor=bg)) { Text("ADD",fontWeight=FontWeight.Bold) }
       }
       if(error.isNotBlank()) Text(error,color=Color.Red,fontSize=12.sp)
       Text("Only enter the multiplier after the round has ended.",color=muted,fontSize=11.sp)
      }
     }
     item { Text("ROUND HISTORY",fontWeight=FontWeight.Bold,color=white) }
     if(rounds.isEmpty()) item { Text("No rounds recorded yet.",color=muted) }
     itemsIndexed(rounds.take(50)) { i,v ->
      Row(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(12.dp)).padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
       Text("#"+(rounds.size-i),color=muted,modifier=Modifier.width(48.dp))
       Text("×"+fmt(v),fontSize=18.sp,fontWeight=FontWeight.Bold,color=cyan,modifier=Modifier.weight(1f))
       TextButton(onClick={rounds=rounds.toMutableList().also{it.removeAt(i)};save(rounds)}) { Text("REMOVE",color=muted) }
      }
     }
     item { Text("For record-keeping only. Crash outcomes are random; this app cannot predict the next result.",color=muted,fontSize=11.sp) }
    }
   }
  } }
 }
}
@Composable private fun Metric(label:String,value:String,modifier:Modifier) {
 Column(modifier.background(Color(0xFF1D304A),RoundedCornerShape(14.dp)).padding(12.dp)) {
  Text(label,color=muted,fontSize=10.sp); Spacer(Modifier.height(5.dp)); Text(value,color=white,fontSize=20.sp,fontWeight=FontWeight.Bold)
 }
}
private fun fmt(v:Double)=String.format(Locale.US,"%.2f",v)
