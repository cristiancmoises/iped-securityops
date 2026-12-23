"""Private synthetic tile for offline integration, not geographic data."""
from http.server import BaseHTTPRequestHandler, HTTPServer
import struct,zlib
def chunk(t,d):return struct.pack('!I',len(d))+t+d+struct.pack('!I',zlib.crc32(t+d)&0xffffffff)
rows=[]
for y in range(256):
 row=bytearray()
 for x in range(256):
  row.extend((188,200,205) if x%64==0 or y%64==0 else (229,235,237))
 rows.append(b'\0'+row)
tile=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('!2I5B',256,256,8,2,0,0,0))+chunk(b'IDAT',zlib.compress(b''.join(rows)))+chunk(b'IEND',b'')
class Handler(BaseHTTPRequestHandler):
 def do_GET(self):
  if self.path.split('?')[0].endswith('.png'):
   self.send_response(200); self.send_header('Content-Type','image/png'); self.send_header('Content-Length',str(len(tile))); self.end_headers();self.wfile.write(tile)
  else:self.send_error(404)
HTTPServer(('127.0.0.1',18767),Handler).serve_forever()
