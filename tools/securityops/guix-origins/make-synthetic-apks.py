import struct,zipfile,pathlib
P=lambda fmt,*vals:struct.pack('<'+fmt,*vals)
strings=['manifest','package','org.securityops.synthetic','versionName','1.0-test','application','label','Teste & Segurança','uses-permission','name','android.permission.INTERNET']
data=b'';offsets=[]
for s in strings:
 b=s.encode('utf-8');offsets.append(len(data));data+=P('BB',len(s),len(b))+b+b'\0'
data+=b'\0'*(-len(data)%4)
pool=P('HHIIIIII',1,28,28+4*len(strings)+len(data),len(strings),0,0x100,28+4*len(strings),0)+P('I'*len(offsets),*offsets)+data
def node(kind,tag,attrs=()):
 idx=strings.index(tag);body=P('ii',-1,idx)
 if kind==0x102:
  body+=P('HHHHHH',20,20,len(attrs),0,0,0)
  for k,v in attrs:body+=P('iiiHBBI',-1,strings.index(k),strings.index(v),8,0,3,strings.index(v))
 return P('HHIii',kind,16,16+len(body),1,-1)+body
xml=pool+node(0x102,'manifest',[('package',strings[2]),('versionName',strings[4])])+node(0x102,'uses-permission',[('name',strings[10])])+node(0x103,'uses-permission')+node(0x102,'application',[('label',strings[7])])+node(0x103,'application')+node(0x103,'manifest')
xml=P('HHI',3,8,8+len(xml))+xml
for name,content in [('synthetic.apk',xml),('missing-manifest.apk',None)]:
 with zipfile.ZipFile(name,'x') as z:
  z.writestr('assets/marker.txt',b'SECOPS-SYNTHETIC')
  if content is not None:z.writestr('AndroidManifest.xml',content)
