"""Small UnrealScript compiler for the subset used here. Works on parsed packages from upk.P."""
import re,struct,sys
sys.path.insert(0,'/tmp')
from upk import P
PK={}
def ld():
    for f in('Core','Engine','NWindow','Interface'): PK[f]=P(f+'.u'); PK[f].pn=f
    for q in PK.values(): idx(q)
class F: pass
def idx(q):
    q.kids={}
    for i,e in enumerate(q.exp): q.kids.setdefault(e[2],{}).setdefault(e[3].lower(),[]).append(i+1)
def res(q,r):
    """object index -> (pkgname,export idx)"""
    if r==0: return None
    if r>0: return(q.pn,r)
    path=[];x=r
    while x<0:
        c,n,o=q.imp[-x-1]; path.insert(0,(c,n)); x=o
    t=PK.get(path[0][1])
    if not t: return None
    cur=0
    for c,n in path[1:]:
        c2=[k for k in t.kids.get(cur,{}).get(n.lower(),[]) if t.cls(t.exp[k-1])==c or c=='Class' and t.cls(t.exp[k-1])=='Class']
        if not c2: return None
        cur=c2[0]
    return(t.pn,cur)
_info={}
def info(o):
    if o in _info: return _info[o]
    q=PK[o[0]];e=q.exp[o[1]-1];d=q.d;p=e[6];r=F();r.o=o;r.name=e[3];r.cls=q.cls(e);r.outer=(o[0],e[2]) if e[2] else None
    _info[o]=r;c=r.cls
    if c=='Class': r.sup=res(q,e[1]);return r
    _,p=q.ci(p); sup,p=q.ci(p);nx,p=q.ci(p);r.next=res(q,nx);r.sup=res(q,sup)
    if c.endswith('Property'):
        r.dim,r.flags=struct.unpack_from('<II',d,p);p+=8;r.cat,p=q.ci(p)
        if r.flags&0x20:p+=2
        if c in('ObjectProperty','StructProperty','ArrayProperty','ByteProperty','ClassProperty'):
            a,p=q.ci(p);r.ref=res(q,a)
            if c=='ClassProperty': a,p=q.ci(p);r.meta=res(q,a)
        r.type=ptype(r)
    elif c in('Struct','Function'):
        a,p=q.ci(p);ch,p=q.ci(p);r.child=res(q,ch);fn,p=q.ci(p);r.fname=q.names[fn];a,p=q.ci(p)
        r.line,r.pos,r.size=struct.unpack_from('<III',d,p);p+=12;r.spos=p
        if c=='Function':
            end=e[6]+e[5]; r.flags,=struct.unpack_from('<I',d,end-4)
            if r.flags&0x40: r.flags,=struct.unpack_from('<I',d,end-6);end-=2
            r.nat,=struct.unpack_from('<H',d,end-7);r.code=d[p:end-7]
            k=r.child;r.params=[];r.ret=None;r.locals={}
            while k:
                x=info(k)
                if not hasattr(x,'type'): k=x.next;continue
                if x.flags&0x400: r.ret=x.type
                elif x.flags&0x80: r.params.append(x)
                r.locals[x.name.lower()]=x;k=x.next
    elif c=='Const':
        l,p=q.ci(p);r.val=(d[p:p+l-1].decode('latin1') if l>0 else d[p:p-2*l-2].decode('utf-16le')).strip()
    elif c=='Enum':
        n,p=q.ci(p);r.vals=[]
        for i in range(n): a,p=q.ci(p);r.vals.append(q.names[a].lower())
    return r
def ptype(r):
    c=r.cls
    if c=='StructProperty': return('struct',r.ref)
    if c=='ObjectProperty': return('object',r.ref)
    if c=='ClassProperty': return('class',r.meta)
    if c=='ArrayProperty': return('array',info(r.ref).type if r.ref else None)
    return(c[:-8].lower().replace('str','string') if c!='StrProperty' else 'string',)
def find(cls,name,kinds):
    n=name.lower()
    while cls:
        for k in PK[cls[0]].kids.get(cls[1],{}).get(n,[]):
            x=info((cls[0],k))
            if kinds(x.cls): return x
        cls=info(cls).sup
def isa(a,b):
    while a:
        if a==b:return True
        a=info(a).sup
    return False
CL={}
def classes():
    for pn,q in PK.items():
        for i,e in enumerate(q.exp):
            if q.cls(e)=='Class': CL[e[3].lower()]=(pn,i+1)
OPS={}
def ops():
    for pn,q in PK.items():
        for i,e in enumerate(q.exp):
            if q.cls(e)=='Function':
                x=info((pn,i+1))
                if x.flags&0x1000: OPS.setdefault((x.fname.lower(),'pre' if x.flags&0x10 else len(x.params)),[]).append(x)
ENUM={}
def enums():
    for pn,q in PK.items():
        for i,e in enumerate(q.exp):
            if q.cls(e)=='Enum':
                for j,v in enumerate(info((pn,i+1)).vals): ENUM.setdefault(v,j)
TOK=re.compile(r'''\s+|//[^\n]*|/\*.*?\*/|(?P<s>"(?:\\.|[^"\\])*")|(?P<n>'[^']*')|(?P<h>0[xX][0-9a-fA-F]+)|(?P<f>\d+\.\d*f?)|(?P<i>\d+)|(?P<w>[A-Za-z_]\w*)|(?P<o>\+\+|--|==|!=|<=|>=|~=|&&|\|\||\+=|-=|\$=|@=|\*=|/=|[-+*/%$@<>!=(){}\[\];:,.&|^~#?])''',re.S)
def lex(s):
    p=0;o=[]
    while p<len(s):
        m=TOK.match(s,p)
        if not m: raise SyntaxError(s[p:p+30])
        if m.lastgroup:o.append((m.lastgroup,m[0]))
        p=m.end()
    return o+[('e','')]
INT64=None
def tn(t): # type name
    if t[0]=='struct' and t[1] and info(t[1]).name.lower()=='int64': return'int64'
    return t[0]
CAST={('int','string'):0x53,('int64','string'):0x63,('bool','string'):0x54,('byte','string'):0x52,('float','string'):0x55,('object','string'):0x56,('name','string'):0x57,
('int','int64'):0x5b,('string','int'):0x4a,('int','float'):0x3f,('float','int'):0x44,('byte','int'):0x3a,('int','byte'):0x3d,('int64','int'):0x5f,('string','float'):0x4c,('byte','float'):0x3c,('bool','int'):0x41,('int','bool'):0x3e,('string','int64'):0x62}
SZ={'int':4,'float':4,'bool':4,'object':4,'class':4,'name':4,'byte':1,'string':0}
PRI={'**':12,'*':16,'/':16,'%':18,'+':20,'-':20,'<':24,'>':24,'<=':24,'>=':24,'==':24,'~=':24,'!=':26,'&':28,'^':28,'|':28,'&&':30,'^^':30,'||':32,'$':40,'@':40,'*=':34,'/=':34,'+=':34,'-=':34,'$=':44,'@=':44}
class Cx(Exception): pass
# IR: code = list of items: int bytes | ('obj',ref) | ('name',s) | ('lab',id)
class B(list):
    def size(s):
        n=0
        for x in s: n+= 1 if isinstance(x,int) else 4 if x[0] in('obj','name') else 2 if x[0] in('lab','rel') else 0
        return n
class C:
    def __init__(s,cls,src,locs,ret):
        s.cls=cls;s.t=lex(src);s.p=0;s.loc=locs;s.ret=ret;s.nl=0;s.brk=[]
    def pk(s,k=0): return s.t[s.p+k][1]
    def nx(s): s.p+=1;return s.t[s.p-1]
    def ex(s,v):
        t=s.nx()
        if t[1].lower()!=v: raise Cx(f'expected {v} got {t}')
    def ac(s,v):
        if s.pk().lower()==v and s.t[s.p][0]!='s': s.p+=1;return True
    def lab(s): s.nl+=1;return s.nl
    # expressions -> (code,type,lvalue)
    def cast(s,c,t,to,impl=True):
        a,b=tn(t),tn(to)
        if a==b:
            return c
        if a=='none' and b in('object','class'): return c
        if b=='float' and a=='int' and c[0] in(0x1d,0x2c,0x25,0x26):
            v={0x25:0,0x26:1}.get(c[0]); v=v if v is not None else c[1] if c[0]==0x2c else struct.unpack('<i',bytes(c[1:5]))[0]
            return B([0x1e,*struct.pack('<f',v)])
        if b=='byte' and a=='int' and c[0] in(0x1d,0x2c,0x25,0x26):
            v={0x25:0,0x26:1}.get(c[0]); v=v if v is not None else c[1]
            if v<255: return B([0x24,v])
        if (a,b) not in CAST: raise Cx(f'cast {a}->{b}')
        return B([0x39,CAST[a,b],*c])
    def lit(s,v):
        if v==0:return B([0x25])
        if v==1:return B([0x26])
        if 0<=v<256:return B([0x2c,v])
        return B([0x1d,*struct.pack('<i',v if v<2**31 else v-2**32)])
    def var(s,op,x):
        c=B([op,('obj',x.o)])
        if x.type[0]=='bool' : c=B([0x2d,*c])
        return c
    def constval(s,v):
        t=lex(v);neg=False
        if t[0][1]=='-': neg=True;t=t[1:]
        k,w=t[0]
        if k in'ih': n=int(w,0);n=-n if neg else n;return s.lit(n) if n>=0 else B([0x1d,*struct.pack('<i',n)]),('int',)
        if k=='s': return s.string(w),('string',)
        if k=='f': return B([0x1e,*struct.pack('<f',(-1 if neg else 1)*float(w.rstrip('f')))]),('float',)
        raise Cx('const '+v)
    def string(s,w):
        b=re.sub(r'\\(.)',r'\1',w[1:-1])
        try: return B([0x1f,*b.encode('ascii'),0])
        except UnicodeError: return B([0x34,*b.encode('utf-16le'),0,0])
    def prim(s):
        k,w=s.nx();l=w.lower()
        if k in'ih': return s.lit(int(w,0)),('int',)
        if k=='f': return B([0x1e,*struct.pack('<f',float(w.rstrip('f')))]),('float',)
        if k=='s': return s.string(w),('string',)
        if k=='n': return B([0x21,('name',w[1:-1])]),('name',)
        if w=='(':
            e=s.expr();s.ex(')');return e
        if w=='-':
            if s.t[s.p][0] in'ih': v=-int(s.nx()[1],0);return B([0x1d,*struct.pack('<i',v)]),('int',)
            if s.t[s.p][0]=='f': return B([0x1e,*struct.pack('<f',-float(s.nx()[1].rstrip('f')))]),('float',)
            return s.pre('-')
        if w in('!','++','--'): return s.pre(w)
        if k!='w': raise Cx(f'tok {w}')
        if l=='true':return B([0x27]),('bool',)
        if l=='false':return B([0x28]),('bool',)
        if l=='none':return B([0x2a]),('none',)
        if l=='self':return B([0x17]),('object',s.cls)
        if l in('int','string','float','bool','byte','int64') and s.pk()=='(':
            s.nx();c,t=s.expr();s.ex(')');to={'int64':INT64}.get(l,(l,));return s.cast(c,t,to),to
        if l=='class' and s.t[s.p][0]=='n':
            n=s.nx()[1][1:-1].lower();return B([0x20,('obj',CL[n])]),('class',CL[n])
        if s.pk()=='(' :
            f=find(s.cls,w,lambda c:c=='Function')
            if f: return s.call(f)
            if l in CL:
                s.nx();c,t=s.expr();s.ex(')');return B([0x2e,('obj',CL[l]),*c]),('object',CL[l])
            raise Cx('func '+w)
        if l in s.loc: x=s.loc[l];return s.elem(s.var(0,x),x)
        x=find(s.cls,w,lambda c:c.endswith('Property'))
        if x: return s.elem(s.var(1,x),x)
        x=find(s.cls,w,lambda c:c=='Const')
        if x: return s.constval(x.val)
        if l in ENUM: return B([0x24,ENUM[l]]),('byte',)
        raise Cx('ident '+w)
    def elem(s,c,x):
        if x.dim>1:
            s.ex('[');i,t=s.expr();s.ex(']');i=s.cast(i,t,('int',))
            return B([0x1a,*i,*c]),x.type
        return c,x.type
    def pre(s,w):
        c,t=s.post()
        for f in OPS.get((w,'pre'),[]):
            if tn(f.params[0].type)==tn(t): return s.opcall(f,[(c,t)]),f.ret
        raise Cx('preop '+w+str(t))
    def nat(s,n): return [n] if n<256 else [0x60+(n>>8),n&255]
    def opcall(s,f,a):
        c=B(s.nat(f.nat))
        for i,((x,t),p) in enumerate(zip(a,f.params)):
            x=s.cast(x,t,p.type)
            if p.flags&0x20000 or False: pass
            if f.fname in('&&','||') and i==1: c+=[0x18,*struct.pack('<H',x.size()+1)]
            c+=x
        return B([*c,0x16])
    def call(s,f):
        s.ex('(');a=[]
        for i,p in enumerate(f.params):
            if s.pk() in(')',',') :
                if s.pk()==',' : a.append([0x0b]);s.nx();continue
                break
            c,t=s.expr();a.append(s.cast(c,t,p.type) if not p.flags&0x100 else c)
            if s.pk()==')':break
            s.ex(',')
        s.ex(')')
        c=B(s.nat(f.nat) if f.nat else [0x1c,('obj',f.o)] if f.flags&1 else [0x1b,('name',f.name)])
        for x in a: c+=x
        return B([*c,0x16]),f.ret or ('void',)
    def post(s):
        c,t=s.prim()
        while 1:
            if s.ac('.'):
                if s.pk().lower()=='static': s.nx();s.ex('.');st=True
                else: st=False
                n=s.nx()[1]
                if t[0]=='array' and n.lower()=='length': c,t=B([0x37,*c]),('int',);continue
                if t[0] in('object','class'):
                    q=C.__new__(C);sv=s.cls
                    if s.pk()=='(':
                        f=find(t[1],n,lambda c:c=='Function')
                        if not f: raise Cx('method '+n)
                        r,t2=s.call(f)
                        sz=SZ.get(tn(t2),None) if t2[0]!='void' else 0
                        if sz is None: sz=structsize(t2)
                    else:
                        x=find(t[1],n,lambda c:c.endswith('Property'))
                        if not x: raise Cx('member '+n)
                        r=s.var(1,x);r,t2=s.elem(r,x);sz=SZ.get(tn(t2)); 
                        if sz is None: sz=structsize(t2)
                    c=B([0x12 if t[0]=='class' else 0x19,*c,*struct.pack('<H',r.size()),sz,*r]);t=t2;continue
                if t[0]=='struct':
                    x=find(t[1],n,lambda c:c.endswith('Property'))
                    if not x: raise Cx('field '+n)
                    c=B([0x36,('obj',x.o),*c]);t=x.type
                    if t[0]=='bool': c=B([0x2d,*c])
                    c,t=s.elem(c,x);continue
                raise Cx('dot on '+str(t))
            if t[0]=='array' and s.pk()=='[':
                s.nx();i,it=s.expr();s.ex(']');c,t=B([0x10,*s.cast(i,it,('int',)),*c]),t[1];continue
            if s.pk() in('++','--') :
                w=s.nx()[1]
                for f in OPS[(w,1)]:
                    if tn(f.params[0].type)==tn(t): c,t=s.opcall(f,[(c,t)]),f.ret;break
                else: raise Cx(w)
                continue
            return c,t
    def expr(s,mx=99):
        l=s.post()
        while 1:
            w=s.pk()
            if s.t[s.p][0]!='o' or w not in PRI or PRI[w]>=mx: return l
            s.nx();r=s.expr(PRI[w]);l=s.bin(w,l,r)
    def bin(s,w,l,r):
        a,b=l[1],r[1];best=None
        if w in('==','!=') and a[0] in('object','class','none') and b[0] in('object','class','none'): a=b=('object',None)
        for f in OPS.get((w,2),[]):
            co=0
            for t,p in((a,f.params[0]),(b,f.params[1])):
                x,y=tn(t),tn(p.type)
                if x==y or x=='none' and y=='object':continue
                if p.flags&0x100 and w not in PRI: co=999
                if (x,y) in CAST and (x,y)!=('int64','int') and (y!='string' or w in('$','@','$=','@=')) and x!='string' and y!='bool' and y!='byte': co+=1 if y!='float' else 2
                else: co=999
            if co<999 and(best is None or co<best[0]):best=(co,f)
        if not best: raise Cx(f'op {w} {a} {b}')
        return s.opcall(best[1],[l,r]),best[1].ret
    # statements
    def block(s,o):
        if s.ac('{'):
            while not s.ac('}'): s.stmt(o)
        else: s.stmt(o)
    def stmt(s,o):
        w=s.pk().lower()
        if w=='{': return s.block(o)
        if s.ac(';'):return
        if w=='local':
            while s.nx()[1]!=';':pass
            return
        if w=='if':
            s.nx();s.ex('(');c=s.cond();s.ex(')');L=s.lab();o+=[7,('lab',L),*c];s.block(o)
            if s.pk().lower()=='else':
                s.nx();M=s.lab();o+=[6,('lab',M),('def',L)];s.block(o);o.append(('def',M))
            else:o.append(('def',L))
            return
        if w=='for':
            s.nx();s.ex('(');s.simple(o);s.ex(';');A,E,K=s.lab(),s.lab(),s.lab();c=s.cond();s.ex(';')
            inc=B();s.simple(inc);s.ex(')');o+=[('def',A),7,('lab',E),*c];s.brk.append((E,K));s.block(o);s.brk.pop();o+=[('def',K),*inc,6,('lab',A),('def',E)];return
        if w=='while':
            s.nx();s.ex('(');A,E=s.lab(),s.lab();c=s.cond();s.ex(')');o+=[('def',A),7,('lab',E),*c];s.brk.append((E,A));s.block(o);s.brk.pop();o+=[6,('lab',A),('def',E)];return
        if w=='break': s.nx();s.ex(';');o+=[6,('lab',s.brk[-1][0])];return
        if w=='continue':
            s.nx();s.ex(';');o+=[6,('lab',[b[1] for b in s.brk if b[1]][-1])];return
        if w=='return':
            s.nx();o.append(4)
            if s.ac(';'): o.append(0x0b);return
            c,t=s.expr();o+=s.cast(c,t,s.ret);s.ex(';');return
        if w=='switch':
            s.nx();s.ex('(');c,t=s.expr();s.ex(')');o+=[5,SZ[tn(t)],*c];s.ex('{');E=s.lab();s.brk.append((E,None));nxt=None;df=False
            while not s.ac('}'):
                k=s.pk().lower()
                if k=='case':
                    s.nx();v,vt=s.expr();s.ex(':')
                    if nxt:o.append(('def',nxt))
                    nxt=s.lab();o+=[0x0a,('lab',nxt),*s.cast(v,vt,t)]
                elif k=='default':
                    s.nx();s.ex(':');df=True
                    if nxt:o.append(('def',nxt));nxt=None
                    o+=[0x0a,0xff,0xff]
                else:s.stmt(o)
            if nxt:o.append(('def',nxt))
            if not df:o+=[0x0a,0xff,0xff]
            s.brk.pop();o.append(('def',E));return
        s.simple(o);s.ex(';')
    def cond(s):
        c,t=s.expr();return s.cast(c,t,('bool',))
    def simple(s,o):
        if s.pk() in(';',')'):return
        c,t=s.post()
        if s.ac('='):
            r,rt=s.expr();r=s.cast(r,rt,t);o+=[0x14 if t[0]=='bool' else 0x0f,*c,*r];return
        if s.pk() in('+=','-=','$=','@=','*=','/='):
            w=s.nx()[1];r=s.expr();c,t=s.bin(w,(c,t),r)
        o+=c
_ss={}
def structsize(t):
    if t[0]=='array':return 0
    if tn(t)=='int64':return 8
    if t[0]!='struct':return 0
    n=0;bits=False;k=info(t[1])
    if k.sup:n=structsize(('struct',k.sup))
    c=k.child
    while c:
        x=info(c)
        if hasattr(x,'type'):
            z={'string':12,'array':12}.get(tn(x.type)) or SZ.get(tn(x.type))
            if z is None:z=structsize(x.type)
            if x.type[0]=='bool':
                if bits:c=x.next;continue
                bits=True
            else:bits=False
            if z>=4:n=(n+3)&~3
            n+=z*x.dim
        c=x.next
    return n&255
def final(o,objidx,nameidx):
    """returns bytes, memory size"""
    from upk_w import wci
    pos=0;L={}
    for x in o:
        if isinstance(x,int):pos+=1
        elif x[0]=='def':L[x[1]]=pos
        elif x[0]=='lab':pos+=2
        else:pos+=4
    r=bytearray()
    for x in o:
        if isinstance(x,int):r.append(x)
        elif x[0]=='lab':r+=struct.pack('<H',L[x[1]])
        elif x[0]=='obj':r+=wci(objidx(x[1]))
        elif x[0]=='name':r+=wci(nameidx(x[1]))
    return bytes(r),pos
def body(cls,src,locs,ret):
    c=C(cls,src,locs,ret);o=B();s=c
    c.ex('{')
    while not c.ac('}'):c.stmt(o)
    o+=[4,0x0b];return o
def init():
    global INT64
    ld();classes();ops();enums()
    q=PK['Interface']
    for i,x in enumerate(q.imp):
        if x[0]=='Struct' and x[1].lower()=='int64':INT64=('struct',res(q,-i-1))
