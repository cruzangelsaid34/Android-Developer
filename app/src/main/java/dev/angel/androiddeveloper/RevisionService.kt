package dev.angel.androiddeveloper
import android.app.*
import android.app.job.*
import android.content.*
import android.media.RingtoneManager
import android.os.Build
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

// Revisa el servidor cada 15 min (mínimo de JobScheduler) y avisa con
// sonido si hay contenido nuevo desde la última revisión.
class RevisionService:JobService(){
 override fun onStartJob(p:JobParameters?):Boolean{
  thread{
   try{
    val txt=URL("https://android-developer.cruzangelsaid34.workers.dev/api/todo").openConnection().apply{connectTimeout=8000;readTimeout=8000;setRequestProperty("User-Agent","AndroidDeveloper/1.0")}.getInputStream().bufferedReader().readText()
    val o=JSONObject(txt); var total=0; var ultimo=""
    listOf("noticias","trucos","modelos","reparar","historia","usar","paginas").forEach{k->
     val a=o.optJSONArray(k); if(a!=null){total+=a.length(); if(a.length()>0)ultimo=a.optJSONObject(a.length()-1)?.optString("titulo","")?:""}}
    val huella="$total|$ultimo|${txt.hashCode()}"
    val prefs=getSharedPreferences("avisos",MODE_PRIVATE); val anterior=prefs.getString("huella","")
    if(anterior.isNullOrEmpty()){prefs.edit().putString("huella",huella).apply()}
    else if(anterior!=huella){prefs.edit().putString("huella",huella).apply();avisar(ultimo)}
   }catch(e:Exception){}
   jobFinished(p,false)
  }
  return true
 }
 override fun onStopJob(p:JobParameters?):Boolean=false
 private fun avisar(ultimo:String){
  val canal="novedades"
  if(Build.VERSION.SDK_INT>=26){
   val nm=getSystemService(NotificationManager::class.java)
   if(nm.getNotificationChannel(canal)==null){
    val c=NotificationChannel(canal,"Novedades de Android Developer",NotificationManager.IMPORTANCE_HIGH)
    c.description="Avisa cuando haya algo nuevo en la app"
    c.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),null)
    c.enableVibration(true); nm.createNotificationChannel(c)}}
  val abrir=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val n=(if(Build.VERSION.SDK_INT>=26)Notification.Builder(this,canal) else Notification.Builder(this))
   .setSmallIcon(android.R.drawable.ic_dialog_info)
   .setContentTitle("¡Algo nuevo en Android Developer!")
   .setContentText(if(ultimo.isNotEmpty())ultimo else "Hay contenido nuevo, entra a verlo")
   .setStyle(Notification.BigTextStyle().bigText(if(ultimo.isNotEmpty())ultimo else "Hay contenido nuevo, entra a verlo"))
   .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
   .setAutoCancel(true).setContentIntent(abrir).build()
  (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(1,n)
 }
 companion object{
  fun programar(ctx:Context){try{
   val job=JobInfo.Builder(7,ComponentName(ctx,RevisionService::class.java))
    .setPeriodic(15*60*1000L).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).build()
   (ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler).schedule(job)
  }catch(e:Throwable){}}
 }
}
class ArranqueReceiver:BroadcastReceiver(){
 override fun onReceive(ctx:Context,intent:Intent?){RevisionService.programar(ctx)}
}
