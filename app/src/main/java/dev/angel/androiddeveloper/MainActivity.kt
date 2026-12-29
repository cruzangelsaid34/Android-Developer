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
 override fun onCreate(b:Bundle?){super.onCreate(b)
  val splash=LinearLayout(this); splash.orientation=LinearLayout.VERTICAL; splash.gravity=android.view.Gravity.CENTER; splash.setBackgroundColor(Color.BLACK); splash.setPadding(48,48,48,48)
  val bytes=android.util.Base64.decode(LogoData.base64,android.util.Base64.DEFAULT)
  val logo=ImageView(this).apply{setImageBitmap(android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size));layoutParams=LinearLayout.LayoutParams(520,520).apply{gravity=android.view.Gravity.CENTER}}
  splash.addView(logo)
  android.animation.ObjectAnimator.ofFloat(logo,"translationY",0f,-36f,0f).apply{duration=700;repeatCount=android.animation.ValueAnimator.INFINITE;start()}
  android.animation.ObjectAnimator.ofFloat(logo,"rotation",-4f,4f,-4f).apply{duration=700;repeatCount=android.animation.ValueAnimator.INFINITE;start()}
  splash.addView(TextView(this).apply{text="Android Developer";textSize=32f;setTextColor(Color.WHITE);gravity=android.view.Gravity.CENTER})
  splash.addView(TextView(this).apply{text="Noticias, trucos y todo sobre Android";textSize=16f;setTextColor(Color.WHITE);gravity=android.view.Gravity.CENTER})
  splash.addView(ProgressBar(this))
  splash.addView(TextView(this).apply{text="Cargando...";setTextColor(Color.WHITE);gravity=android.view.Gravity.CENTER})
  setContentView(splash)
  android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({mostrarApp()},1800)
 }
 private fun mostrarApp(){
  val root=ScrollView(this); root.setBackgroundColor(Color.rgb(238,242,240)); val col=LinearLayout(this); col.orientation=LinearLayout.VERTICAL; col.setPadding(36,36,36,36); root.addView(col)
  col.addView(TextView(this).apply{text="Android Developer";textSize=30f;setTextColor(Color.WHITE);setBackgroundColor(Color.rgb(13,71,52));setPadding(28,24,28,8)})
  col.addView(TextView(this).apply{text="Servicio y guías Android";textSize=14f;setTextColor(Color.WHITE);setBackgroundColor(Color.rgb(13,71,52));setPadding(28,0,28,24)})
  col.addView(TextView(this).apply{text="Noticias, trucos, modelos y reparaciones de Android";textSize=16f})
  listOf(listOf("Noticias","Trucos","Modelos","Reparar"),listOf("Cómo se usa","Historia","Páginas","Todo Android")).forEach{fila->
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
  setContentView(root); pintar(); cargar()
  val auto=android.os.Handler(android.os.Looper.getMainLooper())
  auto.postDelayed(object:Runnable{override fun run(){cargar();auto.postDelayed(this,60000)}},60000)
 }
 private fun pintar(){lista.removeAllViews(); val localesTodo=locales+modelosLocales+repararLocales+historiaLocales+usoLocales+paginasLocales; val seccionesRemotas=remotas.map{it.seccion}.toSet(); val datos=(remotas+localesTodo.filter{it.seccion !in seccionesRemotas}).filter{it.seccion==seccion&&(filtro.isEmpty()||(it.titulo+" "+it.texto+" "+it.etiqueta).lowercase().contains(filtro))}
  if(datos.isEmpty())lista.addView(TextView(this).apply{text="Sin resultados."})
  datos.forEach{val card=LinearLayout(this);card.orientation=LinearLayout.VERTICAL;card.setPadding(28,22,28,22);card.setBackgroundColor(Color.WHITE);card.elevation=6f
   card.addView(TextView(this).apply{text=it.titulo;textSize=20f;setTextColor(Color.BLACK)})
   card.addView(TextView(this).apply{text=it.etiqueta+" · "+it.seccion;textSize=13f})
   if(it.foto.isNotEmpty()){val img=ImageView(this);img.layoutParams=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,520);img.scaleType=ImageView.ScaleType.CENTER_CROP;card.addView(img)
    thread{try{val bmp=android.graphics.BitmapFactory.decodeStream(URL(it.foto).openStream());runOnUiThread{img.setImageBitmap(bmp)}}catch(e:Exception){}}}
   card.addView(TextView(this).apply{text=it.texto;textSize=16f})
   if(it.enlace.isNotEmpty())card.addView(Button(this).apply{text="Abrir página";setOnClickListener{startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(it.enlace)))}})
   val lp=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);lp.setMargins(0,0,0,22);lista.addView(card,lp)}}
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
