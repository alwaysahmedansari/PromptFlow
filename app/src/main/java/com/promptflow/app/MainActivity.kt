package com.promptflow.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
 private lateinit var store: Store
 private var permitted by mutableStateOf(false)
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState); enableEdgeToEdge(); store = Store(this)
  setContent { App() }
 }
 override fun onResume() { super.onResume(); permitted = Settings.canDrawOverlays(this) }
 private fun askPermission() { runCatching { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }.onFailure { Toast.makeText(this,"Enable display over other apps in Settings",Toast.LENGTH_LONG).show() } }
 private fun launchPrompt(script: Script, camera: Boolean) {
  if (!Settings.canDrawOverlays(this)) { askPermission(); return }
  try {
   startForegroundService(Intent(this, OverlayService::class.java).putExtra("scriptId",script.id))
   if(camera) try { startActivity(Intent(MediaStore.INTENT_ACTION_VIDEO_CAMERA)) } catch(e: Exception) { Toast.makeText(this,"Open your camera manually. The prompt is running.",Toast.LENGTH_LONG).show() }
  } catch(e: Exception) { Toast.makeText(this,"Could not start the prompt. Check overlay permission.",Toast.LENGTH_LONG).show() }
 }
 @OptIn(ExperimentalMaterial3Api::class)
 @Composable private fun App() {
  var scripts by remember { mutableStateOf(store.scripts()) }
  var settings by remember { mutableStateOf(store.settings()) }
  var page by remember { mutableStateOf("home") }
  var draft by remember { mutableStateOf(Script()) }
  var selected by remember { mutableStateOf<Script?>(null) }
  var deleting by remember { mutableStateOf<Script?>(null) }
  var discard by remember { mutableStateOf(false) }
  var original by remember { mutableStateOf(Script()) }
  fun edit(s: Script) { original=s; draft=s; page="editor" }
  fun save() { val s=draft.copy(title=draft.title.trim().ifBlank { "Untitled script" },updated=System.currentTimeMillis()); scripts=(scripts.filterNot{it.id==s.id}+s).sortedByDescending{it.updated}; store.save(scripts); selected=s; page="controls" }
  fun back() { if(page=="editor" && draft!=original) discard=true else page="home" }
  fun update(s: PromptSettings) { settings=s; store.saveSettings(s) }
  BackHandler(page!="home") { back() }
  PromptTheme(settings.theme) {
   Scaffold(topBar={ CenterAlignedTopAppBar(title={ Text(when(page){"editor"->"Script editor";"controls"->"Set up prompt";"settings"->"Settings";else->"PromptFlow"},fontWeight=FontWeight.SemiBold) },navigationIcon={if(page!="home") TextButton(onClick={back()}){Text("Back")}},actions={if(page=="home") TextButton(onClick={page="settings"}){Text("Settings")}}) }) { padding ->
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=20.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(16.dp)) {
     Spacer(Modifier.height(4.dp))
     when(page) {
      "home" -> {
       Text("Your words.\nYour camera.",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.SemiBold)
       Text("Read naturally while recording with your camera app.",color=MaterialTheme.colorScheme.onSurfaceVariant)
       Button(onClick={edit(Script())},modifier=Modifier.fillMaxWidth().height(56.dp)){Text("+  Create new script",style=MaterialTheme.typography.titleMedium)}
       Text("Your scripts",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
       if(scripts.isEmpty()) ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("A fresh start",style=MaterialTheme.typography.titleMedium);Text("Create a script or paste your text to begin.",color=MaterialTheme.colorScheme.onSurfaceVariant)} }
       scripts.forEach { s ->
        Card(onClick={selected=s;page="controls"},modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
         Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
          Text(s.title,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
          Text(s.body,maxLines=2,overflow=TextOverflow.Ellipsis,color=MaterialTheme.colorScheme.onSurfaceVariant)
          Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){TextButton(onClick={edit(s)}){Text("Edit")};TextButton(onClick={deleting=s}){Text("Delete")}}
         }
        }
       }
      }
      "editor" -> {
       Text("Write or paste your script",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.SemiBold)
       OutlinedTextField(value=draft.title,onValueChange={draft=draft.copy(title=it.take(120))},label={Text("Title")},singleLine=true,modifier=Modifier.fillMaxWidth())
       OutlinedTextField(value=draft.body,onValueChange={draft=draft.copy(body=it.take(100000))},label={Text("Script · Urdu or English")},modifier=Modifier.fillMaxWidth().heightIn(min=280.dp),minLines=10)
       Text("${draft.body.length} characters",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
       Button(onClick={save()},enabled=draft.body.isNotBlank(),modifier=Modifier.fillMaxWidth().height(54.dp)){Text("Save & continue")}
      }
      "controls" -> {
       val s=selected
       if(s!=null) {
        Text(s.title,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.SemiBold)
        Card(colors=CardDefaults.cardColors(containerColor=androidx.compose.ui.graphics.Color(0xFF202124).copy(alpha=settings.opacity)),modifier=Modifier.fillMaxWidth()) { Text(s.body,modifier=Modifier.padding(18.dp).heightIn(max=settings.height.dp),color=androidx.compose.ui.graphics.Color.White,fontSize=settings.font.sp,overflow=TextOverflow.Ellipsis) }
        SettingSliders(settings,{update(it)})
        if(!permitted) { Text("Allow display over other apps to show your script above the camera.",color=MaterialTheme.colorScheme.onSurfaceVariant);OutlinedButton(onClick={askPermission()},modifier=Modifier.fillMaxWidth()){Text("Allow floating window")} }
        Button(onClick={launchPrompt(s,true)},enabled=permitted,modifier=Modifier.fillMaxWidth().height(56.dp)){Text("Start prompt & open camera")}
        OutlinedButton(onClick={launchPrompt(s,false)},enabled=permitted,modifier=Modifier.fillMaxWidth()){Text("Start floating prompt only")}
        TextButton(onClick={stopService(Intent(this@MainActivity,OverlayService::class.java))}){Text("Stop floating prompt")}
        Text("Recording stays in your camera app. Some phones may hide floating windows.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
       }
      }
      "settings" -> {
       Text("Appearance",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
       listOf("System default","Light","Dark").forEachIndexed { i,label -> Row(verticalAlignment=Alignment.CenterVertically){RadioButton(selected=settings.theme==i,onClick={update(settings.copy(theme=i))});Text(label)} }
       HorizontalDivider(); Text("Default prompt",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
       SettingSliders(settings,{update(it)})
       OutlinedButton(onClick={update(PromptSettings(theme=settings.theme))},modifier=Modifier.fillMaxWidth()){Text("Reset prompt settings")}
       Text("Private by design",style=MaterialTheme.typography.titleMedium);Text("Scripts are stored on this device. No account, network access or camera permission is required.",color=MaterialTheme.colorScheme.onSurfaceVariant)
      }
     }
     Spacer(Modifier.height(24.dp))
    }
   }
   deleting?.let { s -> AlertDialog(onDismissRequest={deleting=null},title={Text("Delete script?")},text={Text(s.title)},confirmButton={TextButton(onClick={scripts=scripts.filterNot{it.id==s.id};store.save(scripts);deleting=null}){Text("Delete")}},dismissButton={TextButton(onClick={deleting=null}){Text("Cancel")}}) }
   if(discard) AlertDialog(onDismissRequest={discard=false},title={Text("Discard changes?")},confirmButton={TextButton(onClick={discard=false;page="home"}){Text("Discard")}},dismissButton={TextButton(onClick={discard=false}){Text("Keep editing")}})
  }
 }
}
