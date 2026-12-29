const http=require('http');const fs=require('fs');const path=require('path');
const port=process.env.PORT||3000;
function datos(){return JSON.parse(fs.readFileSync(path.join(__dirname,'noticias.json'),'utf8'))}
http.createServer((req,res)=>{res.setHeader('Access-Control-Allow-Origin','*');res.setHeader('Content-Type','application/json; charset=utf-8');
 const d=datos();
 if(req.url==='/api/noticias')return res.end(JSON.stringify(d.noticias));
 if(req.url==='/api/trucos')return res.end(JSON.stringify(d.trucos));
 if(req.url==='/api/todo')return res.end(JSON.stringify(d));
 if(req.url==='/')return res.end(JSON.stringify({app:'Android Developer',rutas:['/api/noticias','/api/trucos','/api/todo']}));
 res.statusCode=404;res.end(JSON.stringify({error:'No encontrado'}));}).listen(port,()=>console.log('Android Developer server en http://localhost:'+port));
