const http=require('http');const fs=require('fs');const path=require('path');
const port=process.env.PORT||3000;
// Lee los JSON en cada petición: editas el archivo y la app lo ve en su siguiente
// actualización automática (cada 60 s), sin reiniciar el servidor ni reinstalar.
function leer(nombre){try{return JSON.parse(fs.readFileSync(path.join(__dirname,nombre),'utf8'))}catch(e){return[]}}
http.createServer((req,res)=>{res.setHeader('Access-Control-Allow-Origin','*');res.setHeader('Content-Type','application/json; charset=utf-8');
 const noticias=leer('noticias.json');
 if(req.url==='/api/noticias')return res.end(JSON.stringify(noticias.noticias||noticias));
 if(req.url==='/api/trucos')return res.end(JSON.stringify(noticias.trucos||[]));
 if(req.url==='/api/modelos')return res.end(JSON.stringify(leer('modelos.json')));
 if(req.url==='/api/reparar')return res.end(JSON.stringify(leer('reparar.json')));
 if(req.url==='/api/historia')return res.end(JSON.stringify(leer('historia.json')));
 if(req.url==='/api/usar')return res.end(JSON.stringify(leer('comoseusa.json')));
 if(req.url==='/api/paginas')return res.end(JSON.stringify(leer('paginas.json')));
 if(req.url==='/api/todo')return res.end(JSON.stringify({noticias:noticias.noticias||[],trucos:noticias.trucos||[],modelos:leer('modelos.json'),reparar:leer('reparar.json'),historia:leer('historia.json'),usar:leer('comoseusa.json'),paginas:leer('paginas.json')}));
 if(req.url==='/')return res.end(JSON.stringify({app:'Android Developer',rutas:['/api/noticias','/api/trucos','/api/modelos','/api/reparar','/api/historia','/api/usar','/api/paginas','/api/todo']}));
 res.statusCode=404;res.end(JSON.stringify({error:'No encontrado'}));}).listen(port,()=>console.log('Android Developer server en http://localhost:'+port));
