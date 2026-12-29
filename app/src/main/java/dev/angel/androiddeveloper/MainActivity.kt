package dev.angel.androiddeveloper
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

data class Item(val seccion:String,val titulo:String,val texto:String,val etiqueta:String,val foto:String="",val enlace:String="")
class MainActivity:Activity(){
 private var seccion="Noticias"; private var filtro=""
 private lateinit var lista:LinearLayout; private lateinit var estado:TextView; private lateinit var urlBox:EditText
 private val locales=listOf(
  Item("Noticias","Bienvenido a Android Developer","Noticias, trucos y todo lo relacionado con Android en un solo lugar. Conecta el servidor para actualizar las noticias sin reinstalar la app.","Inicio"),
  Item("Noticias","Android sigue creciendo","Sigue aquí novedades de versiones, seguridad, apps y dispositivos Android.","Android"),
  Item("Trucos","Ahorra batería","Revisa Ajustes > Batería, limita apps en segundo plano y baja el brillo cuando no lo necesites.","Batería"),
  Item("Trucos","Libera espacio","Borra caché de apps pesadas, revisa Descargas y guarda fotos en la nube o en una memoria.","Espacio"),
  Item("Trucos","Atajos útiles","Mantén presionado el icono de una app para ver acciones rápidas y usa la pantalla dividida para dos apps.","Atajos"),
  Item("Todo Android","Qué es Android","Android es el sistema operativo de Google para celulares, tablets, relojes, teles y más.","Guía"),
  Item("Todo Android","Apps y seguridad","Instala apps de fuentes confiables, revisa permisos y mantén el sistema actualizado.","Seguridad"),
  Item("Todo Android","Para desarrolladores","Kotlin es el lenguaje recomendado para crear apps Android modernas.","Kotlin")
 )
 private var remotas=listOf<Item>()
 private val chatMensajes=mutableListOf<Pair<Boolean,String>>(false to "¡Hola! Soy el asistente de Android Developer. Pregúntame todo lo que trae Android: ajustes, funciones, versiones, cómo se usa y fallas de software. No es de marcas, es del sistema Android."); private var chatTexto=""; private var chatEsperando=false
 private var fotoBmp:android.graphics.Bitmap?=null; private var fotoPregunta=""; private var fotoRespuesta="Toma o elige una foto de un ajuste de Android o de una falla y toca Analizar. Te digo paso a paso cómo repararlo."
 override fun onCreate(b:Bundle?){super.onCreate(b);try{arranque()}catch(e:Throwable){setContentView(TextView(this).apply{text="Error al abrir: "+e.message+"\nCierra y abre la app otra vez.";textSize=18f;setPadding(48,48,48,48)})}}
 private fun arranque(){
  val splash=LinearLayout(this); splash.orientation=LinearLayout.VERTICAL; splash.gravity=android.view.Gravity.CENTER; splash.setBackgroundColor(Color.BLACK); splash.setPadding(48,48,48,48)
  val logo=ImageView(this).apply{try{val bytes=android.util.Base64.decode(LogoData.base64,android.util.Base64.DEFAULT);setImageBitmap(android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size))}catch(e:Throwable){};layoutParams=LinearLayout.LayoutParams(520,520).apply{gravity=android.view.Gravity.CENTER}}
  splash.addView(logo)
  android.animation.ObjectAnimator.ofFloat(logo,"translationY",0f,-36f,0f).apply{duration=700;repeatCount=android.animation.ValueAnimator.INFINITE;start()}
  android.animation.ObjectAnimator.ofFloat(logo,"rotation",-4f,4f,-4f).apply{duration=700;repeatCount=android.animation.ValueAnimator.INFINITE;start()}
  splash.addView(TextView(this).apply{text="Android Developer";textSize=32f;setTextColor(Color.WHITE);gravity=android.view.Gravity.CENTER})
  splash.addView(TextView(this).apply{text="Noticias, trucos y todo sobre Android";textSize=16f;setTextColor(Color.WHITE);gravity=android.view.Gravity.CENTER})
  splash.addView(ProgressBar(this))
  splash.addView(TextView(this).apply{text="Cargando...";setTextColor(Color.WHITE);gravity=android.view.Gravity.CENTER})
  setContentView(splash)
  android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({try{mostrarApp()}catch(e:Throwable){setContentView(TextView(this).apply{text="Error al abrir: "+e.message;textSize=18f;setPadding(48,48,48,48)})}},1200)
 }
 private fun mostrarApp(){
  val root=ScrollView(this); root.setBackgroundColor(Color.rgb(238,242,240)); val col=LinearLayout(this); col.orientation=LinearLayout.VERTICAL; col.setPadding(36,36,36,36); root.addView(col)
  col.addView(TextView(this).apply{text="Android Developer";textSize=30f;setTextColor(Color.WHITE);setBackgroundColor(Color.rgb(13,71,52));setPadding(28,24,28,8)})
  col.addView(TextView(this).apply{text="Servicio y guías Android";textSize=14f;setTextColor(Color.WHITE);setBackgroundColor(Color.rgb(13,71,52));setPadding(28,0,28,24)})
  col.addView(TextView(this).apply{text="Noticias, trucos, modelos y reparaciones de Android";textSize=16f})
  listOf(listOf("Noticias","Trucos","Modelos","Reparar"),listOf("Cómo se usa","Historia","Páginas","Todo Android","Foto","Chat")).forEach{fila->
   val tabs=LinearLayout(this); tabs.orientation=LinearLayout.HORIZONTAL
   fila.forEach{s->tabs.addView(Button(this).apply{text=s;textSize=12f;setOnClickListener{seccion=s;pintar()}},LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))}
   col.addView(tabs)}
  val buscar=EditText(this).apply{hint="Buscar..."}
  buscar.addTextChangedListener(object:TextWatcher{override fun afterTextChanged(e:Editable?){filtro=e.toString().lowercase();pintar()} override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){} override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}})
  col.addView(buscar)
  col.addView(Button(this).apply{text="Buscar en developer.android.com";setOnClickListener{val q=java.net.URLEncoder.encode(buscar.text.toString(),"UTF-8");startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://developer.android.com/s/results?q=$q")))}})
  urlBox=EditText(this).apply{hint="URL del servidor";setText(getSharedPreferences("cfg",MODE_PRIVATE).getString("url2","https://android-developer.cruzangelsaid34.workers.dev/api/noticias"))}
  col.addView(urlBox)
  col.addView(Button(this).apply{text="Actualizar ahora (también se actualiza sola cada 60 s)";setOnClickListener{cargar()}})
  estado=TextView(this); col.addView(estado)
  lista=LinearLayout(this); lista.orientation=LinearLayout.VERTICAL; col.addView(lista)
  setContentView(root); try{pintar()}catch(e:Throwable){estado.text="Error: "+e.message}; try{cargar()}catch(e:Throwable){}
  android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({try{if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),9)}catch(e:Throwable){};try{RevisionService.programar(this)}catch(e:Throwable){}},800)
  val auto=android.os.Handler(android.os.Looper.getMainLooper())
  auto.postDelayed(object:Runnable{override fun run(){cargar();auto.postDelayed(this,60000)}},60000)
 }
 private fun pintar(){lista.removeAllViews(); if(seccion=="Foto"){pintarFoto();return}; if(seccion=="Chat"){pintarChat();return}; val localesTodo=locales+modelosLocales+repararLocales+historiaLocales+usoLocales+paginasLocales; val seccionesRemotas=remotas.map{it.seccion}.toSet(); val datos=(remotas+localesTodo.filter{it.seccion !in seccionesRemotas}).filter{it.seccion==seccion&&(filtro.isEmpty()||(it.titulo+" "+it.texto+" "+it.etiqueta).lowercase().contains(filtro))}
  if(datos.isEmpty())lista.addView(TextView(this).apply{text="Sin resultados."})
  datos.forEach{val card=LinearLayout(this);card.orientation=LinearLayout.VERTICAL;card.setPadding(28,22,28,22);card.setBackgroundColor(Color.WHITE);card.elevation=6f
   card.addView(TextView(this).apply{text=it.titulo;textSize=20f;setTextColor(Color.BLACK)})
   card.addView(TextView(this).apply{text=it.etiqueta+" · "+it.seccion;textSize=13f})
   if(it.foto.isNotEmpty()){val img=ImageView(this);img.layoutParams=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,520);img.scaleType=ImageView.ScaleType.CENTER_CROP;card.addView(img)
    thread{try{val bmp=android.graphics.BitmapFactory.decodeStream(URL(it.foto).openStream());runOnUiThread{img.setImageBitmap(bmp)}}catch(e:Exception){}}}
   card.addView(TextView(this).apply{text=it.texto;textSize=16f})
   val enlaceItem=it.enlace; if(enlaceItem.isNotEmpty())card.addView(Button(this).apply{text="Abrir página";setOnClickListener{startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(enlaceItem)))}})
   val lp=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);lp.setMargins(0,0,0,22);lista.addView(card,lp)}}


 private fun pintarChat(){
  lista.addView(TextView(this).apply{text="💬 Chat de Android";textSize=22f;setTextColor(Color.BLACK)})
  lista.addView(TextView(this).apply{text="Todo lo que trae Android, el sistema. Pregunta lo que quieras: ajustes, funciones, versiones y cómo se usa.";textSize=15f})
  chatMensajes.forEach{(esUsuario,msg)->
   val burbuja=TextView(this).apply{text=(if(esUsuario)"Tú: " else "Android Developer: ")+msg;textSize=16f;setTextColor(Color.BLACK);setPadding(24,18,24,18);setBackgroundColor(if(esUsuario)Color.rgb(200,230,201) else Color.WHITE)}
   val lp=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);lp.setMargins(if(esUsuario)90 else 0,10,if(esUsuario)0 else 90,10)
   lista.addView(burbuja,lp)}
  if(chatEsperando)lista.addView(TextView(this).apply{text="Pensando... 🤔";textSize=15f;setPadding(8,10,8,10)})
  val entrada=EditText(this).apply{hint="Escribe tu pregunta de Android...";setText(chatTexto);setSelection(chatTexto.length)}
  entrada.addTextChangedListener(object:TextWatcher{override fun afterTextChanged(e:Editable?){chatTexto=e.toString()} override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){} override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}})
  lista.addView(entrada)
  lista.addView(Button(this).apply{text="Enviar";isEnabled=!chatEsperando;setOnClickListener{enviarChat()}})
 }
 private fun enviarChat(){
  val pregunta=chatTexto.trim()
  if(pregunta.isEmpty()){chatMensajes.add(false to "Escribe una pregunta sobre Android primero.");pintar();return}
  if(chatEsperando)return
  chatMensajes.add(true to pregunta); chatTexto=""; chatEsperando=true; pintar()
  val base=urlBox.text.toString().trim().removeSuffix("/api/noticias").trimEnd('/')
  val historial=JSONArray(); chatMensajes.takeLast(8).forEach{(esUsuario,msg)->historial.put(JSONObject().put("rol",if(esUsuario)"usuario" else "ia").put("texto",msg))}
  thread{var respuesta="";try{
   val cuerpo=JSONObject().put("mensajes",historial).toString()
   val con=URL("$base/api/chat").openConnection() as java.net.HttpURLConnection
   con.requestMethod="POST"; con.connectTimeout=15000; con.readTimeout=90000; con.doOutput=true
   con.setRequestProperty("Content-Type","application/json"); con.setRequestProperty("User-Agent","AndroidDeveloper/1.0")
   con.outputStream.use{it.write(cuerpo.toByteArray())}
   val flujo=if(con.responseCode in 200..299)con.inputStream else con.errorStream
   val o=JSONObject(flujo.bufferedReader().readText())
   respuesta=o.optString("respuesta",o.optString("error","La IA no respondió. Inténtalo otra vez."))
  }catch(e:Exception){respuesta="No se pudo enviar: revisa tu internet e inténtalo otra vez."}
  runOnUiThread{chatEsperando=false;chatMensajes.add(false to respuesta);if(seccion=="Chat")pintar()}}
 }
 private fun pintarFoto(){
  lista.addView(TextView(this).apply{text="📷 Diagnóstico por foto";textSize=22f;setTextColor(Color.BLACK)})
  lista.addView(TextView(this).apply{text="Toma o elige una foto de un ajuste de Android o de una falla. La IA la revisa y te dice paso a paso cómo repararlo.";textSize=15f})
  val img=ImageView(this); img.layoutParams=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,700); img.scaleType=ImageView.ScaleType.CENTER_CROP
  fotoBmp?.let{img.setImageBitmap(it)}; lista.addView(img)
  val fila=LinearLayout(this); fila.orientation=LinearLayout.HORIZONTAL
  fila.addView(Button(this).apply{text="Elegir foto";setOnClickListener{startActivityForResult(android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply{type="image/*"},101)}},LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
  fila.addView(Button(this).apply{text="Tomar foto";setOnClickListener{try{startActivityForResult(android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE),102)}catch(e:Exception){fotoRespuesta="No se pudo abrir la cámara. Elige una foto de la galería.";pintar()}}},LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
  lista.addView(fila)
  val preg=EditText(this).apply{hint="¿Qué quieres arreglar? (opcional)";setText(fotoPregunta)}
  preg.addTextChangedListener(object:TextWatcher{override fun afterTextChanged(e:Editable?){fotoPregunta=e.toString()} override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){} override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}})
  lista.addView(preg)
  lista.addView(Button(this).apply{text="Analizar foto";setOnClickListener{analizarFoto()}})
  lista.addView(TextView(this).apply{text=fotoRespuesta;textSize=16f;setPadding(8,20,8,20)})
 }
 override fun onActivityResult(req:Int,res:Int,data:android.content.Intent?){super.onActivityResult(req,res,data)
  if(res!=RESULT_OK)return
  try{
   if(req==101){val uri=data?.data?:return; fotoBmp=android.graphics.BitmapFactory.decodeStream(contentResolver.openInputStream(uri))}
   if(req==102){fotoBmp=data?.extras?.get("data") as? android.graphics.Bitmap}
   if(fotoBmp!=null){fotoRespuesta="Foto lista. Toca Analizar foto.";seccion="Foto";pintar()}
  }catch(e:Exception){fotoRespuesta="No se pudo cargar esa foto. Prueba con otra.";pintar()}
 }
 private fun analizarFoto(){
  val bmp=fotoBmp; if(bmp==null){fotoRespuesta="Primero toma o elige una foto.";pintar();return}
  fotoRespuesta="Analizando tu foto... espera tantito 🔍"; pintar()
  val base=urlBox.text.toString().trim().removeSuffix("/api/noticias").trimEnd('/')
  thread{try{
   val escala=minOf(1f,1024f/maxOf(bmp.width,bmp.height))
   val chica=if(escala<1f)android.graphics.Bitmap.createScaledBitmap(bmp,(bmp.width*escala).toInt(),(bmp.height*escala).toInt(),true) else bmp
   val out=java.io.ByteArrayOutputStream(); chica.compress(android.graphics.Bitmap.CompressFormat.JPEG,80,out)
   val b64=android.util.Base64.encodeToString(out.toByteArray(),android.util.Base64.NO_WRAP)
   val cuerpo=JSONObject().put("foto",b64).put("pregunta",fotoPregunta).toString()
   val con=URL("$base/api/foto").openConnection() as java.net.HttpURLConnection
   con.requestMethod="POST"; con.connectTimeout=15000; con.readTimeout=90000; con.doOutput=true
   con.setRequestProperty("Content-Type","application/json"); con.setRequestProperty("User-Agent","AndroidDeveloper/1.0")
   con.outputStream.use{it.write(cuerpo.toByteArray())}
   val flujo=if(con.responseCode in 200..299)con.inputStream else con.errorStream
   val txt=flujo.bufferedReader().readText(); val o=JSONObject(txt)
   fotoRespuesta=o.optString("respuesta",o.optString("error","La IA no respondió. Inténtalo otra vez."))
  }catch(e:Exception){fotoRespuesta="No se pudo analizar: revisa tu internet e inténtalo otra vez."}
  runOnUiThread{if(seccion=="Foto")pintar()}}
 }
 private fun bajar(url:String,seccionDef:String):List<Item>{val txt=URL(url).openConnection().apply{connectTimeout=4000;readTimeout=4000}.getInputStream().bufferedReader().readText()
  val arr=try{JSONArray(txt)}catch(e:Exception){JSONObject(txt).getJSONArray("noticias")}
  val out=mutableListOf<Item>();for(i in 0 until arr.length()){val o=arr.getJSONObject(i);out.add(Item(o.optString("seccion",seccionDef),o.optString("titulo","Sin título"),o.optString("texto",""),o.optString("etiqueta","Servidor"),o.optString("foto",""),o.optString("enlace","")))};return out}
 private fun cargar(){val url=urlBox.text.toString().trim();getSharedPreferences("cfg",MODE_PRIVATE).edit().putString("url2",url).apply()
  val base=url.removeSuffix("/api/noticias").removeSuffix("/api/modelos").removeSuffix("/api/reparar").removeSuffix("/api/historia").trimEnd('/')
  thread{try{val out=bajar("$base/api/noticias","Noticias")+bajar("$base/api/modelos","Modelos")+bajar("$base/api/reparar","Reparar")+bajar("$base/api/historia","Historia")+bajar("$base/api/usar","Cómo se usa")+bajar("$base/api/paginas","Páginas")
    val hora=java.text.SimpleDateFormat("HH:mm:ss",java.util.Locale.getDefault()).format(java.util.Date())
    runOnUiThread{remotas=out;estado.text="🔴 En vivo · Actualizado $hora · se actualiza solo cada 60 s";pintar()}
   }catch(e:Exception){runOnUiThread{estado.text="Sin servidor: contenido guardado en la app (reintenta solo cada 60 s).";pintar()}}}}
}
