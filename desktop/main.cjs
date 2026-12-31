const { app, BrowserWindow, shell } = require('electron');
const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const root = path.join(__dirname, 'web');
const mime = {'.js':'application/javascript','.css':'text/css','.html':'text/html','.json':'application/json','.png':'image/png','.jpg':'image/jpeg','.svg':'image/svg+xml','.woff':'font/woff','.woff2':'font/woff2','.ico':'image/x-icon','.gif':'image/gif'};
let server;
app.whenReady().then(() => {
  server = http.createServer((req,res) => {
    try {
      const u = new URL(req.url, 'http://localhost');
      if (!u.pathname.startsWith('/UGN-mapart/')) {res.writeHead(404).end();return;}
      const rel = decodeURIComponent(u.pathname.slice('/UGN-mapart/'.length)) || 'index.html';
      const file = path.resolve(root,rel);
      if (!file.startsWith(root + path.sep)) {res.writeHead(403).end();return;}
      const stream = fs.createReadStream(file);
      stream.on('open',()=>{res.writeHead(200,{'Content-Type':mime[path.extname(file)] || 'application/octet-stream','X-Content-Type-Options':'nosniff'});stream.pipe(res);});
      stream.on('error',()=>{if(!res.headersSent)res.writeHead(404);res.end();});
    } catch {res.writeHead(400).end();}
  });
  server.listen(0,'127.0.0.1',()=>{
    const origin = 'http://127.0.0.1:'+server.address().port;
    const win = new BrowserWindow({width:1400,height:950,backgroundColor:'#090e20',title:'UGN MapArt',webPreferences:{nodeIntegration:false,contextIsolation:true,sandbox:true}});
    const external = url => {try {if(new URL(url).protocol==='https:') shell.openExternal(url);}catch{}};
    win.webContents.setWindowOpenHandler(({url})=>{external(url);return {action:'deny'};});
    win.webContents.on('will-navigate',(event,url)=>{if(new URL(url).origin!==origin){event.preventDefault();external(url);}});
    win.loadURL(origin+'/UGN-mapart/');
  });
});
app.on('window-all-closed',()=>app.quit());
app.on('before-quit',()=>server?.close());
