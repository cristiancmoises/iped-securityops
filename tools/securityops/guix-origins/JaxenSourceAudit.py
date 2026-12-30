import hashlib,json,re,sys,zipfile,tarfile,collections
from pathlib import PurePosixPath
def sha(x):return hashlib.sha256(x).hexdigest()
def canon(s):return s.replace(b"\r\n",b"\n")
def legal(s):
 text=canon(s).decode("latin1")
 prefix=text[:text.find("package ")]
 lines=[x.strip(" */\t") for x in prefix.splitlines()]
 normalized=" ".join(" ".join(lines).split());a=normalized.index("Redistribution and use");b=normalized.index("SUCH DAMAGE.",a)+len("SUCH DAMAGE.")
 return normalized[a:b]
with zipfile.ZipFile(sys.argv[1]) as z:
 src={n:z.read(n) for n in sorted(z.namelist()) if n.endswith(".java")}
 assert len(src)==169
 clauses=collections.Counter(sha(legal(v).encode()) for v in src.values())
 core=[n for n in src if not re.match(r"org/jaxen/(dom4j|exml|jdom)/",n)]
 deps=collections.Counter()
 for n in core:
  text=canon(src[n]).decode("latin1")
  code=re.sub(r"/\*.*?\*/|//[^\n]*","",text,flags=re.S)
  for prefix in ("org.jaxen.dom4j","org.jaxen.exml","org.jaxen.jdom","electric.xml","org.dom4j","org.jdom","org.saxpath"):
   if prefix in code:deps[prefix]+=1
 result=dict(maven_sha256=sha(open(sys.argv[1],"rb").read()),source_count=len(src),normalized_license_clauses=dict(clauses),core_dom_files=len(core),optional_adapters=len(src)-len(core),code_references=dict(deps))
 if len(sys.argv)>2:
  with tarfile.open(sys.argv[2]) as t:
   arc={}
   for f in t:
    if f.isfile() and "/src/java/main/" in f.name and f.name.endswith(".java"):
     n=f.name.split("/src/java/main/",1)[1]
     assert n not in arc
     arc[n]=t.extractfile(f).read()
   missing=set(src)-set(arc); extra=set(arc)-set(src)
   result.update(upstream_sha256=sha(open(sys.argv[2],"rb").read()),upstream_src_count=len(arc),missing=sorted(missing),extra=sorted(extra),byte_equal=sum(src[n]==arc[n] for n in set(src)&set(arc)),newline_normalized_equal=sum(canon(src[n])==canon(arc[n]) for n in set(src)&set(arc)),license_files=[x.name for x in t.getmembers() if re.search(r"(?i)(?:^|/)(?:license|notice|copying)(?:\.|$)",x.name) and x.isfile()])
 print(json.dumps(result,sort_keys=True,indent=2))
